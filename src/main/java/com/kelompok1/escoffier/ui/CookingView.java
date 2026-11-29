package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.data.RecipeItem;
import com.kelompok1.escoffier.ui.data.RecipeProcedure;
import javafx.application.Platform;
import javafx.geometry.VPos;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

import java.util.ArrayList;
import java.util.List;

/** Cooking progress screen, following the Cooking frame in Figma. */
public final class CookingView extends Pane {
    private static final Color ACTIVE = Color.web("#CC3775");
    private static final Color INACTIVE_TEXT = Color.web("#969696");
    private static final double ROW_HEIGHT = 148;
    private static final double LIST_TOP = 270;
    private static final double STEPS_OFFSET_X = -16;

    private final RecipeItem recipe;
    private final Runnable onBack;
    private final Runnable onFinish;
    private final Pane stepsContent = new Pane();
    private final ScrollPane stepScroll;
    private final Text buttonText;
    private final List<ImageView> markers = new ArrayList<>();
    private final List<Text> numbers = new ArrayList<>();
    private final List<Text> titles = new ArrayList<>();
    private final List<Text> instructions = new ArrayList<>();
    private final List<Double> stepOffsets = new ArrayList<>();
    private int currentStep;

    public CookingView(RecipeItem recipe, String userName, Runnable onBack, Runnable onFinish) {
        this.recipe = recipe;
        this.onBack = onBack;
        this.onFinish = onFinish;
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);
        getChildren().add(new Rectangle(HomeView.WIDTH, HomeView.HEIGHT, Color.WHITE));

        ImageView heroBackground = new ImageView(UiAssets.maskedColor(
                UiAssets.image("/images/fx/hero_mask.png"), 598, 290, 0xFFFBBE6B));
        heroBackground.setFitWidth(598);
        heroBackground.setFitHeight(290);
        heroBackground.setLayoutX(-98);
        heroBackground.setLayoutY(-30);

        Pane backButton = createBackButton();
        backButton.setLayoutX(22);
        backButton.setLayoutY(20);

        ImageView mascot = UiAssets.imageView("/images/fx/cooking_mascot.png", 123, 123);
        mascot.setLayoutX(139.5);
        mascot.setLayoutY(64);
        TextFlow greeting = makeGreeting(userName);
        greeting.setLayoutX(0);
        greeting.setLayoutY(190);
        greeting.setPrefWidth(HomeView.WIDTH);
        greeting.setTextAlignment(TextAlignment.CENTER);
        getChildren().addAll(heroBackground, backButton, mascot, greeting);

        double contentHeight = renderSteps();
        stepsContent.setPrefSize(HomeView.WIDTH, contentHeight);
        stepsContent.setMinSize(HomeView.WIDTH, contentHeight);
        stepsContent.setMaxSize(HomeView.WIDTH, contentHeight);

        stepScroll = new ScrollPane(stepsContent);
        stepScroll.setLayoutX(0);
        stepScroll.setLayoutY(LIST_TOP);
        stepScroll.setPrefSize(HomeView.WIDTH, 470);
        stepScroll.setMinSize(HomeView.WIDTH, 470);
        stepScroll.setMaxSize(HomeView.WIDTH, 470);
        stepScroll.setFitToWidth(false);
        stepScroll.setPannable(true);
        stepScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        stepScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        stepScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");

        Rectangle button = new Rectangle(331, 59, ACTIVE);
        button.setLayoutX(35);
        button.setLayoutY(764);
        button.setArcWidth(21);
        button.setArcHeight(21);
        button.setStyle("-fx-cursor: hand;");
        buttonText = text(recipe.procedures().size() <= 1 ? "Finish Cooking" : "Next Steps",
                24, FontWeight.EXTRA_BOLD, Color.WHITE, 35, 793.5, 331);
        buttonText.setTextOrigin(VPos.CENTER);
        buttonText.setWrappingWidth(331);
        buttonText.setTextAlignment(TextAlignment.CENTER);
        button.setOnMouseClicked(event -> advanceStep());
        buttonText.setOnMouseClicked(event -> advanceStep());
        buttonText.setStyle("-fx-cursor: hand;");
        getChildren().addAll(stepScroll, button, buttonText);
        renderStepStates();
    }

    private Pane createBackButton() {
        Pane button = new Pane();
        button.setPrefSize(42, 42);
        button.setMinSize(42, 42);
        button.setMaxSize(42, 42);
        button.setPickOnBounds(true);
        button.setStyle("-fx-cursor: hand;");

        Circle background = new Circle(21, 21, 20, Color.WHITE);
        background.setEffect(new DropShadow(7, 0, 2, Color.color(0, 0, 0, 0.16)));
        Line arrowShaft = new Line(29, 21, 13, 21);
        Line arrowTop = new Line(13, 21, 20, 14);
        Line arrowBottom = new Line(13, 21, 20, 28);
        for (Line line : List.of(arrowShaft, arrowTop, arrowBottom)) {
            line.setStroke(Color.web("#292421"));
            line.setStrokeWidth(2.5);
            line.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        }
        button.getChildren().addAll(background, arrowShaft, arrowTop, arrowBottom);
        button.setOnMouseClicked(event -> {
            event.consume();
            onBack.run();
        });
        return button;
    }

    private TextFlow makeGreeting(String userName) {
        String name = userName == null || userName.isBlank() ? "Chef" : userName.trim();
        Text nameText = new Text(name);
        nameText.setFont(UiAssets.font(24, FontWeight.EXTRA_BOLD));
        nameText.setFill(Color.web("#DF7C2E"));
        Text greetingText = new Text(" is cooking!");
        greetingText.setFont(UiAssets.font(24, FontWeight.EXTRA_BOLD));
        greetingText.setFill(Color.BLACK);
        TextFlow flow = new TextFlow(nameText, greetingText);
        flow.setTextAlignment(TextAlignment.CENTER);
        flow.setPrefHeight(36);
        return flow;
    }

    private double renderSteps() {
        stepsContent.getChildren().clear();
        markers.clear();
        numbers.clear();
        titles.clear();
        instructions.clear();
        stepOffsets.clear();
        if (recipe.procedures().isEmpty()) {
            Text empty = text("Belum ada prosedur memasak.", 14, FontWeight.NORMAL,
                    INACTIVE_TEXT, 149, 30, 230);
            stepsContent.getChildren().add(empty);
            return 470;
        }

        List<Double> rowHeights = new ArrayList<>();
        for (int index = 0; index < recipe.procedures().size(); index++) {
            RecipeProcedure procedure = recipe.procedures().get(index);
            double rowY = rowHeights.stream().mapToDouble(Double::doubleValue).sum();
            stepOffsets.add(rowY);
            Text title = text(procedure.title().isBlank() ? "Step " + (index + 1) : procedure.title(),
                    24, FontWeight.EXTRA_BOLD, Color.BLACK, 149 + STEPS_OFFSET_X, rowY + 24, 230);
            double titleHeight = Math.max(29, title.getLayoutBounds().getHeight());
            double instructionY = rowY + 24 + titleHeight + 10;
            Text instruction = text(procedure.steps(), 13, FontWeight.NORMAL,
                    Color.BLACK, 149 + STEPS_OFFSET_X, instructionY, 230);
            double instructionHeight = Math.max(18, instruction.getLayoutBounds().getHeight());
            double rowHeight = Math.max(ROW_HEIGHT, instructionY - rowY + instructionHeight + 18);
            rowHeights.add(rowHeight);
            titles.add(title);
            instructions.add(instruction);
        }

        double rowY = 0;
        for (int index = 0; index < recipe.procedures().size(); index++) {
            if (index > 0) {
                double connectorHeight = Math.max(1, rowHeights.get(index - 1) - 56);
                ImageView connector = UiAssets.imageView("/images/fx/cooking_step_connector.png",
                        3, connectorHeight);
                connector.setLayoutX(92 + STEPS_OFFSET_X);
                connector.setLayoutY(rowY - rowHeights.get(index - 1) + 63);
                stepsContent.getChildren().add(connector);
            }
            ImageView marker = UiAssets.imageView("/images/fx/cooking_step_inactive.png", 51, 51);
            marker.setLayoutX(68 + STEPS_OFFSET_X);
            marker.setLayoutY(rowY + 12);
            Text number = text(Integer.toString(index + 1), 24, FontWeight.EXTRA_BOLD,
                    Color.BLACK, 68 + STEPS_OFFSET_X, rowY + 21, 51);
            number.setTextAlignment(TextAlignment.CENTER);
            titles.get(index).setLayoutY(rowY + 24);
            instructions.get(index).setLayoutY(rowY + 24
                    + Math.max(29, titles.get(index).getLayoutBounds().getHeight()) + 10);
            stepsContent.getChildren().addAll(marker, number, titles.get(index), instructions.get(index));
            markers.add(marker);
            numbers.add(number);
            rowY += rowHeights.get(index);
        }
        return Math.max(470, rowY);
    }

    private void renderStepStates() {
        for (int index = 0; index < markers.size(); index++) {
            boolean active = index == currentStep;
            markers.get(index).setImage(UiAssets.image(active
                    ? "/images/fx/cooking_step_active.png"
                    : "/images/fx/cooking_step_inactive.png"));
            titles.get(index).setFill(active ? Color.BLACK : INACTIVE_TEXT);
            instructions.get(index).setFill(active ? Color.BLACK : INACTIVE_TEXT);
            numbers.get(index).setFill(Color.BLACK);
        }
    }

    private void advanceStep() {
        int stepCount = recipe.procedures().size();
        if (currentStep < stepCount - 1) {
            currentStep++;
            renderStepStates();
            buttonText.setText(currentStep == stepCount - 1 ? "Finish Cooking" : "Next Steps");
            double contentHeight = stepsContent.getPrefHeight();
            double target = stepOffsets.get(currentStep);
            stepScroll.setVvalue(contentHeight <= stepScroll.getViewportBounds().getHeight()
                    ? 0 : Math.min(1, target / (contentHeight - stepScroll.getViewportBounds().getHeight())));
            return;
        }
        Platform.runLater(this::finishCooking);
    }

    private void finishCooking() {
        try {
            onFinish.run();
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal menyelesaikan resep");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private Text text(String value, double size, FontWeight weight, Color color,
                      double x, double y, double wrappingWidth) {
        Text text = new Text(value == null ? "" : value);
        text.setFont(UiAssets.font(size, weight));
        text.setFill(color);
        text.setTextOrigin(VPos.TOP);
        text.setLayoutX(x);
        text.setLayoutY(y);
        if (wrappingWidth > 0) text.setWrappingWidth(wrappingWidth);
        return text;
    }
}
