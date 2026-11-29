package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.Bahan;
import com.kelompok1.escoffier.DaftarBelanja;
import com.kelompok1.escoffier.PengelolaPersediaan;
import com.kelompok1.escoffier.ui.component.BottomNavigationBar;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.DropShadow;

import java.util.function.Consumer;
import java.util.function.BiConsumer;

/** Grocery screen rendered from the application's shopping-list and inventory managers. */
public final class GroceryView extends Pane {
    private final PengelolaPersediaan inventory;
    private final DaftarBelanja shoppingList;
    private final Pane content = new Pane();
    private final Pane rows = new Pane();

    public GroceryView(PengelolaPersediaan inventory, DaftarBelanja shoppingList,
                       Consumer<String> onNavigate, BiConsumer<Bahan, Integer> onAdd,
                       Consumer<Bahan> onRemove, BiConsumer<Bahan, Integer> onBought) {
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
        ingredientPicker.setPrefHeight(48);
        ingredientPicker.setStyle("-fx-background-color: white; -fx-background-radius: 8; "
                + "-fx-border-color: #C2C2C2; -fx-border-radius: 8; -fx-padding: 0 38px 0 13px; "
                + "-fx-font-family: 'Poppins'; -fx-font-size: 13px;");
        ingredientPicker.setCellFactory(list -> ingredientCell());
        ingredientPicker.setButtonCell(ingredientCell());
        Pane addButton = actionButton("Tambah", 82, 48,
                Color.web("#CC3775"), Color.web("#CC3775"), Color.WHITE);
        addButton.setLayoutX(288);
        addButton.setLayoutY(174);
        addButton.setOnMouseClicked(event -> {
            Bahan selected = ingredientPicker.getValue();
            if (selected == null) {
                ingredientPicker.requestFocus();
                ingredientPicker.show();
                return;
            }
            showQuantityPopup(selected, onAdd, onRemove, onBought,
                    ingredientPicker.getSelectionModel()::clearSelection);
        });

        Label listTitle = UiAssets.label("Daftar Belanja", 17, FontWeight.SEMI_BOLD, Color.BLACK);
        listTitle.setLayoutX(36);
        listTitle.setLayoutY(240);
        rows.setLayoutX(32);
        rows.setLayoutY(276);
        content.getChildren().addAll(hero, icon, title, ingredientPicker, addButton, listTitle, rows);
        renderRows(onRemove, onBought);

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
                setFont(UiAssets.font(13, FontWeight.NORMAL));
                setTextFill(Color.web("#202020"));
            }
        };
    }

    private void showQuantityPopup(Bahan ingredient, BiConsumer<Bahan, Integer> onAdd,
                                   Consumer<Bahan> onRemove, BiConsumer<Bahan, Integer> onBought,
                                   Runnable onClose) {
        Pane overlay = new Pane();
        overlay.setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        Rectangle backdrop = new Rectangle(HomeView.WIDTH, HomeView.HEIGHT,
                Color.color(0, 0, 0, 0.42));
        backdrop.setOnMouseClicked(event -> getChildren().remove(overlay));

        Pane dialog = new Pane();
        dialog.setLayoutX(26);
        dialog.setLayoutY((HomeView.HEIGHT - 370) / 2);
        dialog.setPrefSize(350, 370);
        dialog.setStyle("-fx-background-color: white; -fx-background-radius: 22;");
        DropShadow shadow = new DropShadow(24, Color.color(0, 0, 0, 0.18));
        dialog.setEffect(shadow);

        Label heading = UiAssets.label("Tambah ke daftar belanja", 19,
                FontWeight.BOLD, Color.BLACK);
        heading.setLayoutX(22);
        heading.setLayoutY(24);
        heading.setPrefWidth(306);
        Label name = UiAssets.label(ingredient.getNamaBahan(), 15,
                FontWeight.MEDIUM, Color.web("#656565"));
        name.setLayoutX(22);
        name.setLayoutY(61);
        name.setPrefWidth(306);
        name.setWrapText(true);

        Label amountTitle = UiAssets.label("Jumlah satuan per produk", 13,
                FontWeight.MEDIUM, Color.BLACK);
        amountTitle.setLayoutX(22);
        amountTitle.setLayoutY(105);
        TextField amountPerProduct = quantityField("Jumlah");
        amountPerProduct.setLayoutX(22);
        amountPerProduct.setLayoutY(132);
        amountPerProduct.setPrefSize(190, 48);

        Label unit = UiAssets.label(ingredient.getSatuan(), 14, FontWeight.SEMI_BOLD,
                Color.web("#343434"));
        unit.setAlignment(javafx.geometry.Pos.CENTER);
        unit.setLayoutX(222);
        unit.setLayoutY(132);
        unit.setPrefSize(106, 48);
        unit.setStyle("-fx-background-color: #FFF5E9; -fx-background-radius: 9; "
                + "-fx-border-color: #E9D6C1; -fx-border-radius: 9;");

        Label quantityTitle = UiAssets.label("Quantity produk", 13,
                FontWeight.MEDIUM, Color.BLACK);
        quantityTitle.setLayoutX(22);
        quantityTitle.setLayoutY(193);
        TextField productQuantity = quantityField("Jumlah produk");
        productQuantity.setLayoutX(22);
        productQuantity.setLayoutY(220);
        productQuantity.setPrefSize(306, 48);

        Label total = UiAssets.label("Total: 0 " + ingredient.getSatuan(),
                14, FontWeight.SEMI_BOLD, Color.web("#CC3775"));
        total.setLayoutX(22);
        total.setLayoutY(282);
        amountPerProduct.textProperty().addListener((observable, oldValue, newValue) ->
                updateTotal(total, amountPerProduct, productQuantity, ingredient));
        productQuantity.textProperty().addListener((observable, oldValue, newValue) ->
                updateTotal(total, amountPerProduct, productQuantity, ingredient));

        Pane cancel = actionButton("Batal", 142, 44,
                Color.web("#F1F1F1"), Color.web("#DADADA"), Color.web("#202020"));
        cancel.setLayoutX(22);
        cancel.setLayoutY(318);
        cancel.setOnMouseClicked(event -> getChildren().remove(overlay));
        Pane save = actionButton("Tambah", 148, 44,
                Color.web("#CC3775"), Color.web("#CC3775"), Color.WHITE);
        save.setLayoutX(180);
        save.setLayoutY(318);
        save.setOnMouseClicked(event -> {
            boolean added = runAction(() -> {
                int amount = parsePositive(amountPerProduct, "jumlah satuan per produk");
                int quantity = parsePositive(productQuantity, "quantity produk");
                int totalAmount = Math.multiplyExact(amount, quantity);
                onAdd.accept(ingredient, totalAmount);
            });
            if (added) {
                getChildren().remove(overlay);
                onClose.run();
                renderRows(onRemove, onBought);
            }
        });

        dialog.getChildren().addAll(heading, name, amountTitle, amountPerProduct, unit,
                quantityTitle, productQuantity, total, cancel, save);
        overlay.getChildren().addAll(backdrop, dialog);
        getChildren().add(overlay);
        amountPerProduct.requestFocus();
    }

    private TextField quantityField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d*") ? change : null));
        field.setStyle("-fx-background-color: white; -fx-background-radius: 9; "
                + "-fx-border-color: #C2C2C2; -fx-border-radius: 9; -fx-padding: 0 13; "
                + "-fx-font-family: 'Poppins'; -fx-font-size: 14px;");
        return field;
    }

    private int parsePositive(TextField field, String fieldName) {
        String value = field.getText().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Masukkan " + fieldName + ".");
        int amount = Integer.parseInt(value);
        if (amount <= 0) throw new IllegalArgumentException("" + fieldName + " harus lebih dari nol.");
        return amount;
    }

    private void updateTotal(Label total, TextField amount, TextField quantity, Bahan ingredient) {
        try {
            if (amount.getText().isBlank() || quantity.getText().isBlank()) {
                total.setText("Total: 0 " + ingredient.getSatuan());
                return;
            }
            int value = Math.multiplyExact(Integer.parseInt(amount.getText()),
                    Integer.parseInt(quantity.getText()));
            total.setText("Total: " + value + " " + ingredient.getSatuan());
        } catch (ArithmeticException | NumberFormatException e) {
            total.setText("Total: — " + ingredient.getSatuan());
        }
    }

    private void renderRows(Consumer<Bahan> onRemove, BiConsumer<Bahan, Integer> onBought) {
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
            int requested = shoppingList.getJumlahBelanja(item);
            Label amount = UiAssets.label(requested + " " + item.getSatuan(), 10,
                    FontWeight.NORMAL, Color.web("#656565"));
            amount.setLayoutX(12);
            amount.setLayoutY(27);
            Pane remove = actionButton("Hapus", 72, 34,
                    Color.WHITE, Color.web("#DADADA"), Color.web("#202020"));
            Pane bought = actionButton("Dibeli", 70, 34,
                    Color.web("#CC3775"), Color.web("#CC3775"), Color.WHITE);
            bought.setLayoutX(176);
            bought.setLayoutY(8);
            bought.setOnMouseClicked(event -> {
                if (runAction(() -> onBought.accept(item, requested))) renderRows(onRemove, onBought);
            });
            remove.setLayoutX(254);
            remove.setLayoutY(8);
            remove.setOnMouseClicked(event -> {
                if (runAction(() -> onRemove.accept(item))) renderRows(onRemove, onBought);
            });
            row.getChildren().addAll(name, amount, bought, remove);
            rows.getChildren().add(row);
        }
        rows.setPrefHeight(items.size() * 58.0);
        content.setPrefHeight(Math.max(HomeView.HEIGHT, 276 + rows.getPrefHeight() + 100));
        content.setMinHeight(content.getPrefHeight());
    }

    private boolean runAction(Runnable action) {
        try {
            action.run();
            return true;
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal memperbarui daftar belanja");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return false;
        }
    }

    private Pane actionButton(String text, double width, double height,
                              Color fill, Color borderColor, Color textColor) {
        Pane button = new Pane();
        button.setPrefSize(width, height);
        button.setMinSize(width, height);
        button.setMaxSize(width, height);
        button.setBackground(new Background(new BackgroundFill(
                fill, new CornerRadii(12), Insets.EMPTY)));
        button.setBorder(new Border(new BorderStroke(borderColor, BorderStrokeStyle.SOLID,
                new CornerRadii(12), new BorderWidths(1))));
        Label label = UiAssets.label(text, 13, FontWeight.SEMI_BOLD, textColor);
        label.setAlignment(Pos.CENTER);
        label.setPrefSize(width, height);
        label.setMouseTransparent(true);
        button.getChildren().add(label);
        button.setStyle("-fx-cursor: hand;");
        return button;
    }
}
