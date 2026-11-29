package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.Bahan;
import com.kelompok1.escoffier.DaftarBelanja;
import com.kelompok1.escoffier.FileManager;
import com.kelompok1.escoffier.KomposisiResep;
import com.kelompok1.escoffier.LangkahResep;
import com.kelompok1.escoffier.PengelolaPersediaan;
import com.kelompok1.escoffier.PengelolaResep;
import com.kelompok1.escoffier.Resep;
import com.kelompok1.escoffier.ui.data.HomeData;
import com.kelompok1.escoffier.ui.data.RecipeItem;
import com.kelompok1.escoffier.ui.data.RecipeIngredient;
import com.kelompok1.escoffier.ui.data.RecipeProcedure;
import com.kelompok1.escoffier.ui.data.ExpiringIngredient;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.io.IOException;
import java.util.Objects;

import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

/** Switches between the implemented home and recipe screens. */
public class AppShell extends StackPane {
    private static final int EXPIRING_SOON_DAYS = 7;
    private static final DateTimeFormatter LEGACY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd / MM / yyyy");
    private final HomeData data;
    private final PengelolaPersediaan inventory;
    private final PengelolaResep recipeBook;
    private final DaftarBelanja shoppingList;
    private final FileManager fileManager;
    public AppShell(HomeData data) {
        this(data, new PengelolaPersediaan(), new PengelolaResep(), new DaftarBelanja(), new FileManager());
    }

    public AppShell(HomeData data, PengelolaPersediaan inventory, PengelolaResep recipeBook,
                    DaftarBelanja shoppingList, FileManager fileManager) {
        this.data = data;
        this.inventory = inventory;
        this.recipeBook = recipeBook;
        this.shoppingList = shoppingList;
        this.fileManager = fileManager;
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);
        show("Home");
    }

    private void show(String destination) {
        switch (destination) {
            case "Home" -> getChildren().setAll(new HomeView(currentData(), this::show,
                    this::editRecipeFromDetail, this::deleteRecipe, this::showCooking));
            case "Recipe" -> getChildren().setAll(new RecipeView(currentData(), this::show,
                    () -> getChildren().setAll(new AddRecipeView(this::show, this::addRecipe)),
                    this::editRecipeFromDetail, this::deleteRecipe, this::showCooking));
            case "Ingredient" -> getChildren().setAll(new IngredientView(currentData(),
                    inventory,
                    this::show, this::addIngredient, this::editIngredient, this::deleteIngredient));
            case "Grocery" -> getChildren().setAll(new GroceryView(inventory, shoppingList,
                    this::show, this::addToGroceryList, this::removeFromGroceryList, this::markGroceryBought));
            default -> { }
        }
    }

    private HomeData currentData() {
        List<RecipeItem> recipes = recipeBook.tampilkanSemuaResep().stream()
                .map(AppShell::toRecipeItem).toList();
        return new HomeData(data.userName(), expiringIngredients(), recipes);
    }

    private List<ExpiringIngredient> expiringIngredients() {
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(EXPIRING_SOON_DAYS);
        List<ExpiringIngredient> result = new ArrayList<>();
        for (Bahan bahan : inventory.tampilkanSemuaBahan()) {
            String expirationText = bahan.getTanggalKedaluwarsa();
            if (expirationText == null || expirationText.isBlank()) continue;
            LocalDate expiration;
            try {
                expiration = LocalDate.parse(expirationText);
            } catch (DateTimeParseException ignored) {
                try {
                    expiration = LocalDate.parse(expirationText, LEGACY_DATE_FORMAT);
                } catch (DateTimeParseException invalidDate) {
                    continue;
                }
            }
            if (!expiration.isBefore(today) && !expiration.isAfter(warningDate)) {
                int daysRemaining = (int) ChronoUnit.DAYS.between(today, expiration);
                result.add(new ExpiringIngredient(bahan.getNamaBahan(), daysRemaining));
            }
        }
        result.sort(Comparator.comparingInt(ExpiringIngredient::daysRemaining));
        return List.copyOf(result);
    }

    private void addRecipe(RecipeItem item) {
        RecipeItem itemTersimpan = denganSalinanGambar(item);
        Resep recipe = toResep(itemTersimpan);
        if (!recipeBook.tambahResep(recipe)) {
            hapusSalinanBaruJikaAda(item.imageResource(), itemTersimpan.imageResource());
            throw new IllegalArgumentException("Resep dengan nama tersebut sudah terdaftar.");
        }
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            recipeBook.hapusResep(recipe);
            hapusSalinanBaruJikaAda(item.imageResource(), itemTersimpan.imageResource());
            throw new IllegalStateException("Gagal menyimpan resep.", e);
        }
        show("Recipe");
    }

    private void cookRecipe(RecipeItem item) {
        Resep recipe = recipeBook.cariResep(item.title());
        if (recipe == null) throw new IllegalArgumentException("Resep tidak ditemukan.");
        var previousStock = inventory.kurangiStokUntukResep(recipe);
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            inventory.pulihkanStok(previousStock);
            throw new IllegalStateException("Gagal menyimpan stok setelah memasak.", e);
        }
        getChildren().setAll(new FinishedCookingView(() -> show("Recipe")));
    }

    private void showCooking(RecipeItem item) {
        Resep recipe = recipeBook.cariResep(item.title());
        if (recipe == null) {
            tampilkanKesalahanMemasak("Resep tidak ditemukan.");
            return;
        }
        try {
            inventory.validasiKetersediaanBahanUntukResep(recipe);
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanKesalahanMemasak(e.getMessage());
            return;
        }
        getChildren().setAll(new CookingView(item, data.userName(),
                () -> show("Recipe"), () -> cookRecipe(item)));
    }

    private void tampilkanKesalahanMemasak(String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Bahan belum tersedia");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    private Resep toResep(RecipeItem item) {
        return new Resep(item.title(), item.category(), item.imageResource(), item.description(),
                item.ingredients().stream()
                        .map(ingredient -> new KomposisiResep(ingredient.name(), ingredient.amount(), ingredient.unit()))
                        .toList(),
                item.procedures().stream()
                        .map(procedure -> new LangkahResep(procedure.title(), procedure.steps()))
                        .toList());
    }

    private void editRecipeFromDetail(RecipeItem recipeLama) {
        getChildren().setAll(new AddRecipeView(this::show, recipeLama,
                recipeBaru -> editRecipe(recipeLama, recipeBaru)));
    }

    private void editRecipe(RecipeItem recipeLama, RecipeItem recipeBaru) {
        Resep oldModel = recipeBook.cariResep(recipeLama.title());
        if (oldModel == null) throw new IllegalArgumentException("Resep tidak ditemukan.");
        RecipeItem itemTersimpan = denganSalinanGambar(recipeBaru);
        Resep newModel = toResep(itemTersimpan);
        if (!recipeBook.perbaruiResep(oldModel, newModel)) {
            hapusSalinanBaruJikaAda(recipeBaru.imageResource(), itemTersimpan.imageResource());
            throw new IllegalArgumentException("Nama resep sudah digunakan resep lain.");
        }
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            recipeBook.perbaruiResep(newModel, oldModel);
            hapusSalinanBaruJikaAda(recipeBaru.imageResource(), itemTersimpan.imageResource());
            throw new IllegalStateException("Gagal menyimpan perubahan resep.", e);
        }
        if (!Objects.equals(oldModel.getImagePath(), newModel.getImagePath())) {
            hapusGambarJikaTidakDipakai(oldModel.getImagePath());
        }
        show("Recipe");
    }

    private void deleteRecipe(RecipeItem item) {
        Resep recipe = recipeBook.cariResep(item.title());
        if (recipe == null || !recipeBook.hapusResep(recipe)) {
            throw new IllegalArgumentException("Resep tidak ditemukan.");
        }
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            recipeBook.tambahResep(recipe);
            throw new IllegalStateException("Gagal menyimpan penghapusan resep.", e);
        }
        hapusGambarJikaTidakDipakai(recipe.getImagePath());
        show("Recipe");
    }

    private RecipeItem denganSalinanGambar(RecipeItem item) {
        try {
            String imagePath = fileManager.salinGambarResep(item.imageResource());
            return new RecipeItem(item.title(), item.description(), imagePath, item.status(), item.category(),
                    item.ingredients(), item.procedures());
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyalin gambar ke folder data/images.", e);
        }
    }

    private void hapusGambarJikaTidakDipakai(String imagePath) {
        if (imagePath == null || recipeBook.tampilkanSemuaResep().stream()
                .anyMatch(recipe -> Objects.equals(recipe.getImagePath(), imagePath))) return;
        try {
            fileManager.hapusSalinanGambarResep(imagePath);
        } catch (IOException ignored) {
            // Gambar yang tidak terpakai tidak mengganggu penyimpanan data resep.
        }
    }

    private void hapusSalinanBaruJikaAda(String pathAsal, String pathTersimpan) {
        if (Objects.equals(pathAsal, pathTersimpan)) return;
        try {
            fileManager.hapusSalinanGambarResep(pathTersimpan);
        } catch (IOException ignored) {
            // Cleanup failure must not hide the original save error.
        }
    }

    private static RecipeItem toRecipeItem(Resep recipe) {
        List<RecipeIngredient> ingredients = recipe.getKomposisi().stream()
                .map(item -> new RecipeIngredient(item.namaBahan(), item.jumlah(), item.satuan()))
                .toList();
        List<RecipeProcedure> procedures = recipe.getLangkah().stream()
                .map(step -> new RecipeProcedure(step.judul(), step.instruksi()))
                .toList();
        return new RecipeItem(recipe.getNamaResep(), recipe.getDeskripsi(), recipe.getImagePath(),
                "", recipe.getKategori(), ingredients, procedures);
    }

    private void addToGroceryList(Bahan bahan, int jumlah) {
        shoppingList.tambahBahan(bahan, jumlah);
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            shoppingList.hapusBahan(bahan);
            throw new IllegalStateException("Gagal menyimpan daftar belanja.", e);
        }
    }

    private void markGroceryBought(Bahan bahan, int jumlah) {
        int stokSebelumnya = bahan.getJumlahStok();
        int jumlahSebelumnya = shoppingList.getJumlahBelanja(bahan);
        shoppingList.tandaiDibeli(bahan, jumlah);
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            bahan.setJumlahStok(stokSebelumnya);
            shoppingList.tambahBahan(bahan, jumlahSebelumnya);
            throw new IllegalStateException("Gagal menyimpan stok bahan.", e);
        }
    }

    private void removeFromGroceryList(Bahan bahan) {
        int jumlahSebelumnya = shoppingList.getJumlahBelanja(bahan);
        shoppingList.hapusBahan(bahan);
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            shoppingList.tambahBahan(bahan, jumlahSebelumnya);
            throw new IllegalStateException("Gagal menyimpan perubahan daftar belanja.", e);
        }
    }

    private void addIngredient(Bahan bahan) {
        if (!inventory.tambahBahan(bahan)) {
            throw new IllegalArgumentException("Bahan dengan nama tersebut sudah terdaftar.");
        }
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            inventory.hapusBahan(bahan.getNamaBahan());
            throw new IllegalStateException("Gagal menyimpan data bahan.", e);
        }
    }

    private void editIngredient(Bahan bahanLama, Bahan bahanBaru) {
        if (!inventory.perbaruiBahan(bahanLama, bahanBaru)) {
            throw new IllegalArgumentException("Nama bahan sudah digunakan bahan lain.");
        }
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            inventory.perbaruiBahan(bahanBaru, bahanLama);
            throw new IllegalStateException("Gagal menyimpan perubahan bahan.", e);
        }
    }

    private void deleteIngredient(Bahan bahan) {
        if (!inventory.hapusBahan(bahan.getNamaBahan())) {
            throw new IllegalArgumentException("Bahan tidak ditemukan.");
        }
        try {
            fileManager.simpanData(inventory, recipeBook, shoppingList);
        } catch (IOException e) {
            inventory.tambahBahan(bahan);
            throw new IllegalStateException("Gagal menyimpan penghapusan bahan.", e);
        }
    }
}
