package com.kelompok1.escoffier.ui.component;

import com.kelompok1.escoffier.ui.UiAssets;
import com.kelompok1.escoffier.ui.data.IngredientItem;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

/** Compact inventory card matching an Ingredient List item in Figma. */
public final class IngredientCard extends Pane {
    public static final double WIDTH = 166.378;
    public static final double HEIGHT = 64.906;

    public IngredientCard(IngredientItem item) {
        setPrefSize(WIDTH, HEIGHT);

        Rectangle background = new Rectangle(WIDTH, 70.391, Color.WHITE);
        background.setLayoutY(-5.49);
        background.setArcWidth(24.682);
        background.setArcHeight(24.682);
        background.setEffect(new DropShadow(1.828, 1.828, 1.828, Color.color(0, 0, 0, 0.1)));
        getChildren().add(background);

        Label name = UiAssets.label(item.name(), 12.798, FontWeight.SEMI_BOLD, Color.web("#111827"));
        name.setLayoutX(14.17);
        name.setLayoutY(4.57);
        name.setPrefWidth(100.558);
        Label category = UiAssets.label(item.category(), 8.228, FontWeight.NORMAL, Color.web("#334155"));
        category.setLayoutX(14.17);
        category.setLayoutY(21.03);
        category.setPrefWidth(100.558);

        Label expirationLabel = UiAssets.label("Expiration Date:", 7.313, FontWeight.NORMAL, Color.web("#334155"));
        expirationLabel.setLayoutX(14.17);
        expirationLabel.setLayoutY(42.05);
        expirationLabel.setPrefWidth(64);
        Label expiration = UiAssets.label(item.expirationDate(), 7.313, FontWeight.NORMAL, Color.web("#334155"));
        expiration.setLayoutX(78.16);
        expiration.setLayoutY(42.05);

        Label stockLabel = UiAssets.label("Sisa", 7.313, FontWeight.SEMI_BOLD, Color.web("#334155"));
        stockLabel.setAlignment(Pos.CENTER);
        stockLabel.setLayoutX(122.04);
        stockLabel.setLayoutY(7.31);
        stockLabel.setPrefSize(36.567, 11);
        Label stock = UiAssets.label(Integer.toString(item.stock()), 20.112, FontWeight.BOLD, Color.web("#111827"));
        stock.setAlignment(Pos.CENTER);
        stock.setLayoutX(122.04);
        stock.setLayoutY(17.37);
        stock.setPrefSize(36.567, 23.768);
        Label unit = UiAssets.label(item.unit(), 7.313, FontWeight.NORMAL, Color.web("#334155"));
        unit.setAlignment(Pos.CENTER);
        unit.setLayoutX(122.04);
        unit.setLayoutY(41.13);
        unit.setPrefSize(36.567, 11);

        getChildren().addAll(name, category, expirationLabel, expiration, stockLabel, stock, unit);
    }
}
