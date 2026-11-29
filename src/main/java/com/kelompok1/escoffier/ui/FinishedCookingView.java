package com.kelompok1.escoffier.ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

/** Brief success screen shown after a recipe is cooked. */
final class FinishedCookingView extends Pane {
    FinishedCookingView(Runnable onClose) {
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);

        Rectangle background = new Rectangle(HomeView.WIDTH, HomeView.HEIGHT, Color.WHITE);
        ImageView hero = new ImageView(UiAssets.maskedColor(
                UiAssets.image("/images/fx/hero_mask.png"), 598, 290, 0xFFFBBE6B));
        hero.setFitWidth(598);
        hero.setFitHeight(290);
        hero.setLayoutX(-98);
        hero.setLayoutY(-30);

        ImageView character = UiAssets.imageView(
                "/images/fx/finished_cooking_character.png", 167, 167);
        character.setLayoutX(117);
        character.setLayoutY(251);

        Text first = new Text("C’est ");
        first.setFont(UiAssets.font(24, FontWeight.EXTRA_BOLD));
        first.setFill(Color.BLACK);
        Text second = new Text("délicieux !");
        second.setFont(UiAssets.font(24, FontWeight.EXTRA_BOLD));
        second.setFill(Color.web("#DF7C2E"));
        TextFlow message = new TextFlow(first, second);
        message.setLayoutX(31.5);
        message.setLayoutY(437);
        message.setPrefSize(339, 36);
        message.setTextAlignment(TextAlignment.CENTER);
        getChildren().addAll(background, hero, character, message);

        setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), this);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        PauseTransition hold = new PauseTransition(Duration.millis(2400));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), this);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        SequentialTransition sequence = new SequentialTransition(fadeIn, hold, fadeOut);
        sequence.setOnFinished(event -> onClose.run());
        sequence.play();
    }
}
