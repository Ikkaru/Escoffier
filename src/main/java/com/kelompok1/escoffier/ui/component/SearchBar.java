package com.kelompok1.escoffier.ui.component;

import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.FontWeight;
import javafx.scene.image.ImageView;

import com.kelompok1.escoffier.ui.UiAssets;

/** Search field styled to match the Figma home screen. */
public class SearchBar extends Pane {
    private final TextField textField = new TextField();

    public SearchBar() {
        this("Cari Resep");
    }

    public SearchBar(String promptText) {
        setPrefSize(315, 54);
        setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(13), Insets.EMPTY)));
        setBorder(new Border(new BorderStroke(
                new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#FFE09F")), new Stop(1, Color.web("#E88132"))),
                BorderStrokeStyle.SOLID,
                new CornerRadii(13), new BorderWidths(3))));

        ImageView icon = UiAssets.imageView("/images/fx/search_icon.png", 21, 21);
        icon.setLayoutX(22);
        icon.setLayoutY(16);

        textField.setPromptText(promptText);
        textField.setFont(UiAssets.font(16, FontWeight.NORMAL));
        textField.setStyle("-fx-text-fill: #978D8D; -fx-prompt-text-fill: #978D8D; "
                + "-fx-background-color: transparent; -fx-background-insets: 0; "
                + "-fx-padding: 0; -fx-border-color: transparent; -fx-border-width: 0;");
        textField.setLayoutX(67);
        textField.setLayoutY(14);
        textField.setPrefSize(230, 26);
        textField.setMinSize(230, 26);
        textField.setMaxSize(230, 26);

        getChildren().addAll(icon, textField);
    }

    public TextField getTextField() {
        return textField;
    }
}
