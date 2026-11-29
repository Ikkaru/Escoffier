package com.kelompok1.escoffier.ui.component;

import java.util.List;
import java.util.function.Consumer;

import com.kelompok1.escoffier.ui.data.RecipeItem;

import javafx.scene.layout.Pane;

/** Two-column recipe layout that grows as recipes are added. */
public class RecipeGrid extends Pane {
    private static final double ROW_GAP = 219.9;
    private static final double BOTTOM_SPACE = 100;

    private double contentHeight;
    private final Consumer<RecipeItem> onSelect;

    public RecipeGrid(List<RecipeItem> recipes) {
        this(recipes, 29, 556);
    }

    public RecipeGrid(List<RecipeItem> recipes, double x, double y) {
        this(recipes, x, y, recipe -> { });
    }

    public RecipeGrid(List<RecipeItem> recipes, double x, double y, Consumer<RecipeItem> onSelect) {
        setLayoutX(x);
        setLayoutY(y);
        setPrefWidth(343.435);
        this.onSelect = onSelect;
        setRecipes(recipes);
    }

    public void setRecipes(List<RecipeItem> recipes) {
        getChildren().clear();
        int rowCount = (recipes.size() + 1) / 2;
        double lastRowOffset = rowCount == 0 ? 0 : rowOffset(rowCount - 1);
        contentHeight = rowCount == 0
                ? 86
                : lastRowOffset + RecipeCard.HEIGHT + BOTTOM_SPACE;
        setPrefHeight(contentHeight);
        setMinHeight(contentHeight);
        setMaxHeight(contentHeight);

        if (recipes.isEmpty()) {
            EmptyState emptyState = new EmptyState(EmptyState.Type.RECIPE);
            emptyState.setLayoutX((343.435 - 252) / 2.0);
            getChildren().add(emptyState);
        }

        for (int index = 0; index < recipes.size(); index++) {
            int row = index / 2;
            boolean rightColumn = index % 2 == 1;
            RecipeCard card = new RecipeCard(recipes.get(index), onSelect);
            card.setLayoutX(rightColumn ? 182.01 : 6.59);
            card.setLayoutY(rowOffset(row));
            getChildren().add(card);
        }
    }

    public double getContentHeight() {
        return contentHeight;
    }

    private static double rowOffset(int row) {
        return switch (row) {
            case 0 -> 0;
            case 1 -> ROW_GAP;
            case 2 -> 439.79;
            default -> 659.69 + (row - 3) * ROW_GAP;
        };
    }
}
