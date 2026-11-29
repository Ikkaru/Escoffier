package com.kelompok1.escoffier.ui.component;

import com.kelompok1.escoffier.ui.UiAssets;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Floating action used to start adding a recipe. */
public class AddRecipeButton extends Pane {
    public AddRecipeButton() {
        this(event -> { });
    }

    public AddRecipeButton(EventHandler<MouseEvent> onClick) {
        setPrefSize(202, 53);
        setStyle("-fx-cursor: hand;");
        setOnMouseClicked(onClick);

        Rectangle background = new Rectangle(202, 53, Color.color(1, 1, 1, 0.96));
        background.setArcWidth(40);
        background.setArcHeight(40);
        background.setStroke(Color.web("#F5F5F5", 0.8));
        background.setEffect(new DropShadow(16, 0, 5, Color.color(0, 0, 0, 0.15)));
        getChildren().add(background);

        Circle iconBacking = new Circle(21, 21, 21, Color.WHITE);
        iconBacking.setLayoutX(10);
        iconBacking.setLayoutY(6);
        iconBacking.setEffect(new DropShadow(8, 0, 1, Color.color(0, 0, 0, 0.08)));
        getChildren().add(iconBacking);

        ImageView icon = UiAssets.imageView("/images/fx/add_recipe_icon.png", 24, 24);
        icon.setLayoutX(19);
        icon.setLayoutY(15);
        getChildren().add(icon);

        Label label = UiAssets.label("Add new recipe", 15, FontWeight.SEMI_BOLD, Color.BLACK);
        label.setAlignment(Pos.CENTER);
        label.setLayoutX(60);
        label.setLayoutY(15);
        label.setPrefSize(118, 23);
        getChildren().add(label);
    }
}
