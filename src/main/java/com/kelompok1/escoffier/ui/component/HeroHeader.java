package com.kelompok1.escoffier.ui.component;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.layout.Pane;
import javafx.scene.control.Label;

import com.kelompok1.escoffier.ui.UiAssets;

/** Hero photo, mascot, and personalized greeting at the top of the home screen. */
public class HeroHeader extends Pane {
    private static final Color ACCENT = Color.web("#DF7C2E");
    private static final Color TEXT = Color.BLACK;

    public HeroHeader(String userName) {
        setPrefSize(402, 300);

        Image photo = UiAssets.image("/images/hero_bg.png");
        Image mask = UiAssets.image("/images/fx/hero_mask.png");

        ImageView orangeMask = new ImageView(UiAssets.maskedColor(mask, 598, 290, 0xFFFBBE6B));
        orangeMask.setFitWidth(598);
        orangeMask.setFitHeight(290);
        orangeMask.setLayoutX(-98);
        orangeMask.setLayoutY(-30);
        getChildren().add(orangeMask);

        ImageView heroPhoto = new ImageView(UiAssets.maskedPhoto(photo, mask, 489, 260,
                0, 206, 736, 392, 69, 20));
        heroPhoto.setLayoutX(-29);
        heroPhoto.setLayoutY(-10);
        getChildren().add(heroPhoto);

        ImageView mascot = UiAssets.imageView("/images/logo_escoffier.png", 122, 122);
        mascot.setLayoutX(48);
        mascot.setLayoutY(85);
        getChildren().add(mascot);

        addGreeting(userName);
    }

    private void addGreeting(String userName) {
        if (userName == null || userName.isBlank()) {
            Label greeting = UiAssets.label("Halo,", 24, FontWeight.EXTRA_BOLD, TEXT);
            greeting.setLayoutX(46);
            greeting.setLayoutY(224);
            greeting.setPrefSize(339, 33);
            getChildren().add(greeting);

            Label secondLine = UiAssets.label("mau masak apa hari ini?", 24, FontWeight.EXTRA_BOLD, TEXT);
            secondLine.setLayoutX(46);
            secondLine.setLayoutY(263);
            secondLine.setPrefSize(340, 33);
            getChildren().add(secondLine);
            return;
        }

        Text hello = new Text("Halo ");
        hello.setFont(UiAssets.font(24, FontWeight.EXTRA_BOLD));
        hello.setFill(TEXT);

        Text name = new Text(userName);
        name.setFont(UiAssets.font(24, FontWeight.EXTRA_BOLD));
        name.setFill(ACCENT);

        Text comma = new Text(",");
        comma.setFont(UiAssets.font(24, FontWeight.EXTRA_BOLD));
        comma.setFill(TEXT);

        TextFlow firstLine = new TextFlow(hello, name, comma);
        firstLine.setLayoutX(46);
        firstLine.setLayoutY(224);
        firstLine.setPrefSize(339, 33);
        getChildren().add(firstLine);

        Label secondLine = UiAssets.label("mau masak apa hari ini?", 24, FontWeight.EXTRA_BOLD, TEXT);
        secondLine.setLayoutX(46);
        secondLine.setLayoutY(263);
        secondLine.setPrefSize(340, 33);
        getChildren().add(secondLine);
    }
}
