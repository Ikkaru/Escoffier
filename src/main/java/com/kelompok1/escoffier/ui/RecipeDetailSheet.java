package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.data.RecipeItem;
import com.kelompok1.escoffier.ui.data.RecipeIngredient;
import com.kelompok1.escoffier.ui.data.RecipeProcedure;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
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
import java.util.function.Consumer;

/** Scrollable recipe detail sheet shown on top of the recipe list. */
final class RecipeDetailSheet extends Pane {
    RecipeDetailSheet(RecipeItem recipe, Runnable onDismiss,
                      Consumer<RecipeItem> onEdit, Consumer<RecipeItem> onDelete,
                      Consumer<RecipeItem> onCook) {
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
        content.setPrefSize(402, 600);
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

        String titleText = recipe.title().isBlank() ? "Tanpa judul" : recipe.title();
        Text title = contentText(titleText, 24, FontWeight.EXTRA_BOLD, Color.BLACK, 43, 260, 225);
        content.getChildren().add(title);
        String categoryText = recipe.category().isBlank() ? "Tanpa kategori" : recipe.category();
        double categoryY = Math.max(296, 260 + title.getLayoutBounds().getHeight() + 8);
        Text category = contentText(categoryText, 16, FontWeight.MEDIUM, Color.BLACK, 43, categoryY, 0);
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
        edit.setOnMouseClicked(event -> {
            event.consume();
            onEdit.accept(recipe);
        });
        content.getChildren().add(edit);
        Text delete = contentText("Delete", 13, FontWeight.MEDIUM, Color.web("#C62828"), 288, 310, 0);
        delete.setStyle("-fx-cursor: hand;");
        delete.setOnMouseClicked(event -> onDelete.accept(recipe));
        content.getChildren().add(delete);

        double descriptionHeadingY = Math.max(338, categoryY + category.getLayoutBounds().getHeight() + 20);
        Text descriptionHeading = contentText("Description", 14, FontWeight.NORMAL, Color.BLACK,
                43, descriptionHeadingY, 0);
        String descriptionText = recipe.description().isBlank() ? "Belum ada deskripsi" : recipe.description();
        double descriptionY = descriptionHeadingY + 25;
        Text description = contentText(descriptionText, 14, FontWeight.LIGHT, Color.BLACK,
                43, descriptionY, 321);

        double ingredientHeadingY = Math.max(463,
                descriptionY + description.getLayoutBounds().getHeight() + 12);
        Text ingredientHeading = contentText("Ingredient", 14, FontWeight.NORMAL, Color.BLACK,
                43, ingredientHeadingY, 0);
        content.getChildren().addAll(descriptionHeading, description, ingredientHeading);
        double ingredientY = ingredientHeadingY + 25;
        for (int index = 0; index < recipe.ingredients().size(); index++) {
            RecipeIngredient ingredient = recipe.ingredients().get(index);
            Text name = contentText("\u2022  " + ingredient.name(), 14, FontWeight.LIGHT, Color.BLACK,
                    43, ingredientY, 145);
            Text amount = contentText((ingredient.amount() + " " + ingredient.unit()).trim(),
                    14, FontWeight.LIGHT, Color.BLACK, 192, ingredientY, 60);
            content.getChildren().addAll(name, amount);
            ingredientY += Math.max(22, Math.max(name.getLayoutBounds().getHeight(),
                    amount.getLayoutBounds().getHeight()) + 5);
        }
        if (recipe.ingredients().isEmpty()) {
            Text emptyIngredients = contentText("Belum ada ingredient", 13, FontWeight.LIGHT,
                    Color.GRAY, 43, ingredientY, 0);
            content.getChildren().add(emptyIngredients);
            ingredientY += 22;
        }
        double procedureHeadingY = ingredientY + 18;
        Text procedureHeading = contentText("Procedure", 14, FontWeight.NORMAL, Color.BLACK,
                43, procedureHeadingY, 0);
        content.getChildren().add(procedureHeading);
        double procedureY = procedureHeadingY + 25;
        if (recipe.procedures().isEmpty()) {
            Text emptyProcedures = contentText("Belum ada procedure", 13, FontWeight.LIGHT,
                    Color.GRAY, 43, procedureY, 0);
            content.getChildren().add(emptyProcedures);
            procedureY += emptyProcedures.getLayoutBounds().getHeight() + 12;
        }
        for (int index = 0; index < recipe.procedures().size(); index++) {
            RecipeProcedure procedure = recipe.procedures().get(index);
            Text procedureTitle = contentText((index + 1) + ". " + procedure.title(),
                    13, FontWeight.MEDIUM, Color.BLACK, 43, procedureY, 321);
            double stepsY = procedureY + Math.max(18, procedureTitle.getLayoutBounds().getHeight()) + 4;
            Text steps = contentText(procedure.steps(), 12, FontWeight.LIGHT,
                    Color.BLACK, 58, stepsY, 306);
            content.getChildren().addAll(procedureTitle, steps);
            procedureY = stepsY + Math.max(18, steps.getLayoutBounds().getHeight()) + 12;
        }
        double contentHeight = Math.max(570, procedureY + 24);
        content.setPrefSize(402, contentHeight);
        content.setMinSize(402, contentHeight);
        content.setMaxSize(402, contentHeight);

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
        scroll.toFront();
        dragHandle.toFront();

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
        cook.setOnMouseClicked(event -> {
            event.consume();
            onDismiss.run();
            onCook.accept(recipe);
        });
        cookLabel.setStyle("-fx-cursor: hand;");
    }

    private Text contentText(String value, double size, FontWeight weight, Color color,
                             double x, double y, double wrappingWidth) {
        Text text = new Text(value);
        text.setFont(UiAssets.font(size, weight));
        text.setFill(color);
        text.setTextOrigin(VPos.TOP);
        text.setLayoutX(x);
        text.setLayoutY(y);
        if (wrappingWidth > 0) text.setWrappingWidth(wrappingWidth);
        return text;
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
