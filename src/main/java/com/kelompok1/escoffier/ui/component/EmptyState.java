package com.kelompok1.escoffier.ui.component;

import com.kelompok1.escoffier.ui.UiAssets;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.control.Label;

/** Empty-state illustrations and labels used by the recipe and ingredient lists. */
public final class EmptyState extends Pane {
    public enum Type {
        RECIPE("/images/fx/no_recipe.png", "Belum ada resep", 98, 7, 57, 0.80),
        INGREDIENT("/images/fx/no_ingredient.png", "Belum ada bahan", 100, 11, 53, 0.88),
        EXPIRING("/images/fx/no_expiring_ingredients.png",
                "Tidak ada bahan yang hampir kedaluarsa", 99, 3, 54, 0.70, 10, 58);

        private final String image;
        private final String message;
        private final double imageX;
        private final double imageY;
        private final double imageSize;
        private final double opacity;
        private final double fontSize;
        private final double messageY;

        Type(String image, String message, double imageX, double imageY,
             double imageSize, double opacity) {
            this(image, message, imageX, imageY, imageSize, opacity, 12, 68);
        }

        Type(String image, String message, double imageX, double imageY,
             double imageSize, double opacity, double fontSize, double messageY) {
            this.image = image;
            this.message = message;
            this.imageX = imageX;
            this.imageY = imageY;
            this.imageSize = imageSize;
            this.opacity = opacity;
            this.fontSize = fontSize;
            this.messageY = messageY;
        }
    }

    public EmptyState(Type type) {
        setPrefSize(252, 86);
        setMinSize(252, 86);
        setMaxSize(252, 86);

        ImageView illustration = UiAssets.imageView(type.image, type.imageSize, type.imageSize);
        illustration.setLayoutX(type.imageX);
        illustration.setLayoutY(type.imageY);
        illustration.setOpacity(type.opacity);

        Label message = UiAssets.label(type.message, type.fontSize, FontWeight.LIGHT, Color.web("#978D8D"));
        message.setAlignment(javafx.geometry.Pos.CENTER);
        message.setLayoutX(0);
        message.setLayoutY(type.messageY);
        message.setPrefSize(252, 18);
        message.setMinSize(252, 18);
        message.setMaxSize(252, 18);
        getChildren().addAll(illustration, message);
    }
}
