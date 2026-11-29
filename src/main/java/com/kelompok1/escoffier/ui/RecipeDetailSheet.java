package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.data.RecipeItem;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;

/** Scrollable recipe detail sheet shown on top of the recipe list. */
final class RecipeDetailSheet extends Pane {
    RecipeDetailSheet(RecipeItem recipe, Runnable onDismiss) {
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setPickOnBounds(false);

        Rectangle outsideArea = new Rectangle(0, 0, HomeView.WIDTH, 166);
        outsideArea.setFill(Color.TRANSPARENT);
        outsideArea.setOnMouseClicked(event -> onDismiss.run());

        Pane sheet = new Pane();
        sheet.setLayoutY(166);
        sheet.setPrefSize(402, HomeView.HEIGHT - 166);
        DropShadow sheetShadow = new DropShadow();
        sheetShadow.setRadius(18.4);
        sheetShadow.setOffsetY(-4);
        sheetShadow.setSpread(0.04);
        sheetShadow.setColor(Color.color(0, 0, 0, 0.1));
        Rectangle roundedTop = new Rectangle(402, 96, Color.WHITE);
        roundedTop.setArcWidth(96);
        roundedTop.setArcHeight(96);
        roundedTop.setEffect(sheetShadow);
        Rectangle sheetBody = new Rectangle(402, HomeView.HEIGHT - 166 - 48, Color.WHITE);
        sheetBody.setLayoutY(48);
        installDismissDrag(sheet, onDismiss);
        Pane content = new Pane();
        content.setPrefSize(402, 764);
        Rectangle photo = new Rectangle(348, 228, Color.web("#D9D9D9"));
        photo.setLayoutX(27);
        photo.setLayoutY(8);
        photo.setArcWidth(22);
        photo.setArcHeight(22);
        content.getChildren().add(photo);
        if (recipe.imageResource() != null && !recipe.imageResource().isBlank()) {
            ImageView image = UiAssets.imageView(recipe.imageResource(), 348, 228);
            image.setLayoutX(27);
            image.setLayoutY(8);
            Rectangle imageClip = new Rectangle(348, 228);
            imageClip.setArcWidth(22);
            imageClip.setArcHeight(22);
            image.setClip(imageClip);
            content.getChildren().add(image);
        }

        String titleText = recipe.title().equals("Recepie Title") ? "Recipe Title" : recipe.title();
        Label title = UiAssets.label(titleText, 24, FontWeight.EXTRA_BOLD, Color.BLACK);
        title.setLayoutX(43);
        title.setLayoutY(260);
        title.setPrefWidth(225);
        content.getChildren().add(title);
        Label category = UiAssets.label("Category", 16, FontWeight.MEDIUM, Color.BLACK);
        category.setLayoutX(43);
        category.setLayoutY(296);
        content.getChildren().add(category);

        Pane edit = new Pane();
        edit.setLayoutX(280);
        edit.setLayoutY(267);
        edit.setPrefSize(73, 35);
        ImageView editCircle = UiAssets.imageView("/images/fx/recipe_edit_circle.png", 43, 43);
        editCircle.setLayoutX(-4);
        ImageView pen = UiAssets.imageView("/images/fx/recipe_edit_pen.png", 24, 24);
        pen.setLayoutX(5);
        pen.setLayoutY(6);
        Text editLabel = new Text("Edit");
        editLabel.setFont(UiAssets.font(15, FontWeight.BOLD));
        editLabel.setFill(Color.BLACK);
        editLabel.setLayoutX(44);
        editLabel.setLayoutY(23);
        edit.getChildren().addAll(editCircle, pen, editLabel);
        edit.setStyle("-fx-cursor: hand;");
        content.getChildren().add(edit);

        Label descriptionHeading = UiAssets.label("Description", 14, FontWeight.NORMAL, Color.BLACK);
        descriptionHeading.setLayoutX(43);
        descriptionHeading.setLayoutY(338);
        String defaultCardDescription = "Little description about this recepie";
        String detailText = recipe.description().isBlank() || recipe.description().equals(defaultCardDescription)
                ? "Detail Description about the recipe, maximum 200 words, so make sure to add detail description about this food and make sure dont exceeded the word limit"
                : recipe.description();
        Label description = UiAssets.label(detailText, 14, FontWeight.LIGHT, Color.BLACK);
        description.setWrapText(true);
        description.setLayoutX(43);
        description.setLayoutY(363);
        description.setPrefSize(321, 90);
        description.setAlignment(Pos.TOP_LEFT);

        Label ingredientHeading = UiAssets.label("Ingredient", 14, FontWeight.NORMAL, Color.BLACK);
        ingredientHeading.setLayoutX(43);
        ingredientHeading.setLayoutY(463);
        content.getChildren().addAll(descriptionHeading, description, ingredientHeading);
        String[][] ingredients = {{"Gula", "100 mg"}, {"Garam", "200 mg"}, {"Cengkeh", "2 Sium"},
                {"Daging Ayam", "1 pcs"}, {"Bawang", "2 Sium"}, {"Pewarna Makanan", "10 ml"},
                {"Gula", "100 mg"}, {"Garam", "200 mg"}, {"Cengkeh", "2 Sium"},
                {"Daging Ayam", "1 pcs"}, {"Bawang", "2 Sium"}, {"Pewarna Makanan", "10 ml"}};
        for (int index = 0; index < ingredients.length; index++) {
            Label name = UiAssets.label("•  " + ingredients[index][0], 14, FontWeight.LIGHT, Color.BLACK);
            name.setLayoutX(43);
            name.setLayoutY(488 + index * 22);
            Label amount = UiAssets.label(ingredients[index][1], 14, FontWeight.LIGHT, Color.BLACK);
            amount.setLayoutX(192);
            amount.setLayoutY(488 + index * 22);
            amount.setPrefWidth(60);
            amount.setAlignment(Pos.CENTER_LEFT);
            content.getChildren().addAll(name, amount);
        }

        ScrollPane scroll = new ScrollPane(content);
        scroll.setLayoutY(44);
        scroll.setPrefSize(402, 554);
        scroll.setFitToWidth(false);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        ImageView dragHandle = UiAssets.imageView("/images/fx/recipe_drag_handle.png", 402, 44);
        dragHandle.setMouseTransparent(true);
        sheet.getChildren().addAll(roundedTop, sheetBody, scroll, dragHandle);

        Rectangle cook = new Rectangle(348, 57, Color.web("#CC3775"));
        cook.setLayoutX(27);
        cook.setLayoutY(784);
        cook.setArcWidth(22);
        cook.setArcHeight(22);
        Label cookLabel = UiAssets.label("Cook this Recipe", 20, FontWeight.SEMI_BOLD, Color.WHITE);
        cookLabel.setAlignment(Pos.CENTER);
        cookLabel.setLayoutX(27);
        cookLabel.setLayoutY(797);
        cookLabel.setPrefSize(348, 30);
        cookLabel.setMouseTransparent(true);
        getChildren().addAll(outsideArea, sheet, cook, cookLabel);
        cook.setOnMouseClicked(event -> onDismiss.run());
        cookLabel.setStyle("-fx-cursor: hand;");
    }

    private void installDismissDrag(Pane sheet, Runnable onDismiss) {
        double[] startY = new double[1];
        double[] offsetY = new double[1];
        boolean[] dragEnabled = new boolean[1];
        sheet.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            startY[0] = event.getScreenY();
            offsetY[0] = 0;
            double sheetTop = sheet.localToScreen(0, 0).getY();
            dragEnabled[0] = event.getScreenY() <= sheetTop + 44;
        });
        sheet.addEventFilter(MouseEvent.MOUSE_DRAGGED, event -> {
            if (!dragEnabled[0]) return;
            double offset = Math.max(0, event.getScreenY() - startY[0]);
            offsetY[0] = offset;
            sheet.setTranslateY(offset);
            getChildren().stream()
                    .filter(node -> node instanceof Rectangle && node != sheet.getClip())
                    .filter(node -> node.getLayoutY() == 784)
                    .forEach(node -> node.setTranslateY(offset));
            getChildren().stream()
                    .filter(node -> node instanceof Label && node.getLayoutY() == 797)
                    .forEach(node -> node.setTranslateY(offset));
            event.consume();
        });
        sheet.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if (!dragEnabled[0]) return;
            dragEnabled[0] = false;
            if (offsetY[0] > 110) {
                onDismiss.run();
            } else {
                animateBack(sheet, offsetY[0]);
                getChildren().stream()
                        .filter(node -> node.getLayoutY() == 784 || node.getLayoutY() == 797)
                        .forEach(node -> animateBack(node, offsetY[0]));
            }
        });
    }

    private void animateBack(javafx.scene.Node node, double offset) {
        TranslateTransition transition = new TranslateTransition(Duration.millis(160), node);
        transition.setFromY(offset);
        transition.setToY(0);
        transition.play();
    }
}
