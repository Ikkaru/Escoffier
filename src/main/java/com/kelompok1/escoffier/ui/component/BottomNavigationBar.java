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
import java.util.function.Consumer;

/** Fixed home navigation bar. */
public class BottomNavigationBar extends Pane {
    public BottomNavigationBar() {
        this("Home", destination -> { });
    }

    public BottomNavigationBar(String selectedDestination, Consumer<String> onNavigate) {
        setPrefSize(337, 62);

        Rectangle glass = new Rectangle(337, 62, Color.color(1, 1, 1, 0.94));
        glass.setArcWidth(42);
        glass.setArcHeight(42);
        glass.setStroke(Color.web("#F6F6F6", 0.9));
        glass.setStrokeWidth(1);
        glass.setEffect(new DropShadow(20, 0, 5, Color.color(0, 0, 0, 0.13)));
        getChildren().add(glass);

        Rectangle selected = new Rectangle(79, 56, Color.web("#FFFFFF", 0.92));
        selected.setArcWidth(38);
        selected.setArcHeight(38);
        selected.setLayoutX(switch (selectedDestination) {
            case "Recipe" -> 89;
            case "Ingredient" -> 168;
            case "Grocery" -> 250;
            default -> 7;
        });
        selected.setLayoutY(3);
        selected.setEffect(new DropShadow(9, 0, 2, Color.color(0, 0, 0, 0.08)));
        getChildren().add(selected);

        addItem(32, "/images/fx/home_icon.png", 21, 21, "Home", onNavigate);
        addItem(114, "/images/fx/recipe_book_icon.png", 21, 21, "Recipe", onNavigate);
        addItem(182, "/images/fx/ingredient_icon.png", 21, 21, "Ingredient", onNavigate);
        addItem(264, "/images/fx/grocery_icon.png", 28, 28, "Grocery", onNavigate);
    }

    private void addItem(double x, String iconPath, double iconWidth, double iconHeight,
                         String title, Consumer<String> onNavigate) {
        ImageView icon = UiAssets.imageView(iconPath, iconWidth, iconHeight);
        double iconOffsetX = switch (title) {
            case "Ingredient" -> 15;
            case "Grocery" -> 6;
            default -> 4;
        };
        icon.setLayoutX(x + iconOffsetX);
        icon.setLayoutY(title.equals("Grocery") ? 14 : 17);
        icon.setOnMouseClicked(event -> onNavigate.accept(title));
        icon.setStyle("-fx-cursor: hand;");
        getChildren().add(icon);

        double labelWidth = switch (title) {
            case "Home" -> 34;
            case "Recipe" -> 44;
            case "Ingredient" -> 68;
            default -> 46;
        };
        double labelCenter = switch (title) {
            case "Home" -> x + 15;
            case "Recipe" -> x + 14.5;
            case "Ingredient" -> x + 26;
            default -> x + 20;
        };
        Label label = UiAssets.label(title, 10, FontWeight.MEDIUM, Color.BLACK);
        label.setAlignment(Pos.CENTER);
        label.setLayoutX(labelCenter - labelWidth / 2);
        label.setLayoutY(38);
        label.setPrefSize(labelWidth, 16);
        label.setOnMouseClicked(event -> onNavigate.accept(title));
        label.setStyle("-fx-cursor: hand;");
        getChildren().add(label);
    }
}
