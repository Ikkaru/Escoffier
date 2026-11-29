package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.Bahan;
import com.kelompok1.escoffier.DaftarBelanja;
import com.kelompok1.escoffier.PengelolaPersediaan;
import com.kelompok1.escoffier.ui.component.BottomNavigationBar;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

/** Grocery screen rendered from the application's shopping-list and inventory managers. */
public final class GroceryView extends Pane {
    private final PengelolaPersediaan inventory;
    private final DaftarBelanja shoppingList;
    private final Pane content = new Pane();
    private final Pane rows = new Pane();

    public GroceryView(PengelolaPersediaan inventory, DaftarBelanja shoppingList,
                       Consumer<String> onNavigate, Consumer<Bahan> onAdd,
                       Consumer<Bahan> onRemove) {
        this.inventory = inventory;
        this.shoppingList = shoppingList;
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);

        content.setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        ImageView hero = new ImageView(UiAssets.maskedColor(
                UiAssets.image("/images/fx/hero_mask.png"), 598, 290, 0xFFFBBE6B));
        hero.setLayoutX(-98);
        hero.setLayoutY(-30);
        ImageView icon = UiAssets.imageView("/images/fx/grocery_icon.png", 42, 42);
        icon.setLayoutX(40);
        icon.setLayoutY(53);
        Label title = UiAssets.label("Grocery List", 30, FontWeight.EXTRA_BOLD, Color.BLACK);
        title.setLayoutX(36);
        title.setLayoutY(106);

        ComboBox<Bahan> ingredientPicker = new ComboBox<>();
        ingredientPicker.getItems().setAll(inventory.tampilkanSemuaBahan());
        ingredientPicker.setPromptText("Pilih bahan dari persediaan");
        ingredientPicker.setLayoutX(32);
        ingredientPicker.setLayoutY(174);
        ingredientPicker.setPrefWidth(246);
        ingredientPicker.setCellFactory(list -> ingredientCell());
        ingredientPicker.setButtonCell(ingredientCell());
        Button addButton = new Button("Tambah");
        addButton.setLayoutX(288);
        addButton.setLayoutY(174);
        addButton.setOnAction(event -> {
            Bahan selected = ingredientPicker.getValue();
            if (selected == null) {
                ingredientPicker.requestFocus();
                ingredientPicker.show();
                return;
            }
            runAction(() -> onAdd.accept(selected));
            renderRows(onRemove);
            ingredientPicker.getSelectionModel().clearSelection();
        });

        Label listTitle = UiAssets.label("Daftar Belanja", 17, FontWeight.SEMI_BOLD, Color.BLACK);
        listTitle.setLayoutX(36);
        listTitle.setLayoutY(240);
        rows.setLayoutX(32);
        rows.setLayoutY(276);
        content.getChildren().addAll(hero, icon, title, ingredientPicker, addButton, listTitle, rows);
        renderRows(onRemove);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        scroll.setFitToWidth(false);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPannable(true);
        scroll.setStyle("-fx-background-color: white; -fx-background: white; -fx-padding: 0;");
        BottomNavigationBar navigation = new BottomNavigationBar("Grocery", onNavigate);
        navigation.setLayoutX(32);
        navigation.setLayoutY(774);
        getChildren().addAll(scroll, navigation);
    }

    private ListCell<Bahan> ingredientCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Bahan item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNamaBahan());
            }
        };
    }

    private void renderRows(Consumer<Bahan> onRemove) {
        rows.getChildren().clear();
        var items = shoppingList.getDaftarBelanja();
        if (items.isEmpty()) {
            Label empty = UiAssets.label("Belum ada bahan di daftar belanja.", 13,
                    FontWeight.NORMAL, Color.web("#656565"));
            empty.setLayoutX(4);
            rows.getChildren().add(empty);
            return;
        }
        for (int index = 0; index < items.size(); index++) {
            Bahan item = items.get(index);
            Pane row = new Pane();
            row.setLayoutY(index * 58.0);
            row.setPrefSize(338, 50);
            row.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                    + "-fx-border-color: #E5E5E5; -fx-border-radius: 10;");
            Label name = UiAssets.label(item.getNamaBahan(), 13, FontWeight.MEDIUM, Color.BLACK);
            name.setLayoutX(12);
            name.setLayoutY(7);
            Label amount = UiAssets.label(item.getJumlahStok() + " " + item.getSatuan(), 10,
                    FontWeight.NORMAL, Color.web("#656565"));
            amount.setLayoutX(12);
            amount.setLayoutY(27);
            Button remove = new Button("Hapus");
            remove.setLayoutX(256);
            remove.setLayoutY(8);
            remove.setOnAction(event -> {
                runAction(() -> onRemove.accept(item));
                renderRows(onRemove);
            });
            row.getChildren().addAll(name, amount, remove);
            rows.getChildren().add(row);
        }
        rows.setPrefHeight(items.size() * 58.0);
        content.setPrefHeight(Math.max(HomeView.HEIGHT, 276 + rows.getPrefHeight() + 100));
        content.setMinHeight(content.getPrefHeight());
    }

    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal memperbarui daftar belanja");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}
