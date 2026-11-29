package com.kelompok1.escoffier.ui.component;

import com.kelompok1.escoffier.ui.UiAssets;
import com.kelompok1.escoffier.ui.data.RecipeItem;

import javafx.scene.control.Label;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.layout.Pane;
import java.util.function.Consumer;

/** A single recipe tile. Pass a classpath image path to display a photo. */
public class RecipeCard extends Pane {
    public static final double WIDTH = 161.423;
    public static final double HEIGHT = 199.308;

    public RecipeCard(RecipeItem recipe) {
        this(recipe, ignored -> { });
    }

    public RecipeCard(RecipeItem recipe, Consumer<RecipeItem> onSelect) {
        setPrefSize(WIDTH, HEIGHT);
        setStyle("-fx-cursor: hand;");
        setOnMouseClicked(event -> onSelect.accept(recipe));

        Rectangle imagePlaceholder = new Rectangle(WIDTH, 121.067, Color.web("#D9D9D9"));
        imagePlaceholder.setArcWidth(19.766);
        imagePlaceholder.setArcHeight(19.766);
        getChildren().add(imagePlaceholder);

        if (recipe.imageResource() != null && !recipe.imageResource().isBlank()) {
            ImageView photo = UiAssets.imageView(recipe.imageResource(), WIDTH, 121.067);
            Rectangle roundedClip = new Rectangle(WIDTH, 121.067);
            roundedClip.setArcWidth(19.766);
            roundedClip.setArcHeight(19.766);
            photo.setClip(roundedClip);
            getChildren().add(photo);
        }

        Label title = UiAssets.label(recipe.title(), 13.177, FontWeight.EXTRA_BOLD, Color.BLACK);
        title.setLayoutX(4.12);
        title.setLayoutY(127.66);
        title.setPrefSize(139.186, 35.414);
        title.setAlignment(Pos.TOP_LEFT);
        getChildren().add(title);

        Label description = UiAssets.label(recipe.description(), 9.883, FontWeight.NORMAL, Color.BLACK);
        description.setWrapText(true);
        description.setLayoutX(4.12);
        description.setLayoutY(151.54);
        description.setPrefSize(153.187, 32.12);
        description.setAlignment(Pos.TOP_LEFT);
        getChildren().add(description);

        ImageView statusIcon = UiAssets.imageView("/images/fx/cook_status_icon.png", 13.177, 13.177);
        statusIcon.setLayoutX(4.12);
        statusIcon.setLayoutY(186.13);
        getChildren().add(statusIcon);

        Label status = UiAssets.label(recipe.status(), 8.236, FontWeight.LIGHT, Color.BLACK);
        status.setLayoutX(23.89);
        status.setLayoutY(186.95);
        status.setPrefSize(130, 13.177);
        status.setAlignment(Pos.TOP_LEFT);
        getChildren().add(status);
    }
}
