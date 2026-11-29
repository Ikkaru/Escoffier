package com.kelompok1.escoffier.ui.component;

import com.kelompok1.escoffier.ui.UiAssets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

/** Floating Add new Ingredient control from the Ingredient frame. */
public final class AddIngredientButton extends Pane {
    public AddIngredientButton(Runnable onClick) {
        setPrefSize(202, 53);
        setStyle("-fx-cursor: hand;");
        setPickOnBounds(true);

        Rectangle background = new Rectangle(232, 53, Color.color(1, 1, 1, 0.94));
        background.setLayoutX(-15);
        background.setArcWidth(46);
        background.setArcHeight(46);
        background.setStroke(Color.color(1, 1, 1, 0.9));
        background.setEffect(new DropShadow(16, 0, 5, Color.color(0, 0, 0, 0.13)));
        Rectangle backing = new Rectangle(42, 42, Color.WHITE);
        backing.setLayoutX(-5);
        backing.setLayoutY(6);
        backing.setArcWidth(42);
        backing.setArcHeight(42);
        backing.setEffect(new DropShadow(9, 0, 2, Color.color(0, 0, 0, 0.08)));
        ImageView plus = UiAssets.imageView("/images/fx/add_recipe_icon.png", 24, 24);
        plus.setLayoutX(4);
        plus.setLayoutY(15);
        Label text = UiAssets.label("Add new Ingredient", 15, FontWeight.SEMI_BOLD, Color.BLACK);
        text.setLayoutX(50);
        text.setLayoutY(16);
        text.setPrefSize(149, 23);
        text.setAlignment(Pos.CENTER_LEFT);
        text.setMouseTransparent(true);
        getChildren().addAll(background, backing, plus, text);
        setOnMouseClicked(event -> onClick.run());
    }
}
