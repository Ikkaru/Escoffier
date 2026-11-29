package com.kelompok1.escoffier.ui.component;

import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

import com.kelompok1.escoffier.ui.UiAssets;
import com.kelompok1.escoffier.ui.data.ExpiringIngredient;

/** Expiring-ingredients summary card. */
public class ExpiringIngredientsCard extends Pane {
    public ExpiringIngredientsCard(List<ExpiringIngredient> ingredients) {
        setPrefSize(335, 131);

        getChildren().add(UiAssets.imageView("/images/fx/expired_card_bg.png", 335, 131));

        ImageView calendar = UiAssets.imageView("/images/fx/calendar_warning.png", 24, 24);
        calendar.setLayoutX(26);
        calendar.setLayoutY(10);
        getChildren().add(calendar);

        Label title = UiAssets.label("Bahan hampir kedaluarsa", 14,
                FontWeight.EXTRA_BOLD, Color.BLACK);
        title.setLayoutX(64);
        title.setLayoutY(11);
        title.setPrefSize(240, 21);
        getChildren().add(title);

        ImageView whiteFrame = UiAssets.imageView("/images/fx/expired_card_frame.png", 321, 120);
        whiteFrame.setLayoutX(7);
        whiteFrame.setLayoutY(40);
        getChildren().add(whiteFrame);

        Pane listContent = new Pane();
        if (ingredients.isEmpty()) {
            EmptyState emptyState = new EmptyState(EmptyState.Type.EXPIRING);
            emptyState.setLayoutX((313 - 252) / 2.0);
            listContent.getChildren().add(emptyState);
        }
        double listContentHeight = ingredients.isEmpty()
                ? 81
                : Math.max(81, 9 + (ingredients.size() - 1) * 23 + 18);
        listContent.setPrefSize(313, listContentHeight);
        for (int i = 0; i < ingredients.size(); i++) {
            ExpiringIngredient item = ingredients.get(i);
            double rowY = 9 + i * 23;

            Label name = UiAssets.label(item.name(), 12, FontWeight.LIGHT, Color.BLACK);
            name.setLayoutX(21);
            name.setLayoutY(rowY);
            name.setPrefSize(220, 18);

            Label days = UiAssets.label(item.displayDaysRemaining(), 12,
                    FontWeight.LIGHT, Color.BLACK);
            days.setAlignment(Pos.CENTER_RIGHT);
            days.setLayoutX(221);
            days.setLayoutY(rowY);
            days.setPrefSize(70, 18);
            listContent.getChildren().addAll(name, days);
        }

        if (ingredients.size() <= 4) {
            listContent.setLayoutX(11);
            listContent.setLayoutY(40);
            listContent.setClip(new Rectangle(313, 81));
            getChildren().add(listContent);
        } else {
            ScrollPane scrollableList = new ScrollPane(listContent);
            scrollableList.setLayoutX(11);
            scrollableList.setLayoutY(40);
            scrollableList.setPrefSize(313, 81);
            scrollableList.setMinSize(313, 81);
            scrollableList.setMaxSize(313, 81);
            scrollableList.setFitToWidth(true);
            scrollableList.setPannable(true);
            scrollableList.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollableList.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollableList.setStyle("-fx-background-color: transparent; -fx-background: transparent; "
                    + "-fx-padding: 0; -fx-border-color: transparent;");
            getChildren().add(scrollableList);
        }
    }
}
