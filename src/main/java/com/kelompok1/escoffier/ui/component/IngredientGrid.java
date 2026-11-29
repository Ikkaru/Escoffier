package com.kelompok1.escoffier.ui.component;

import com.kelompok1.escoffier.Bahan;
import javafx.scene.layout.Pane;
import java.util.List;
import java.util.function.Consumer;

/** Two-column inventory card grid with the spacing used by the Ingredient frame. */
public final class IngredientGrid extends Pane {
    private static final double COLUMN_GAP = 9.599;
    private static final double ROW_GAP = 10.513;
    private final Consumer<Bahan> onIngredientSelected;

    public IngredientGrid(List<Bahan> items) {
        this(items, ignored -> { });
    }

    public IngredientGrid(List<Bahan> items, Consumer<Bahan> onIngredientSelected) {
        this.onIngredientSelected = onIngredientSelected;
        setItems(items);
    }

    public void setItems(List<Bahan> items) {
        getChildren().clear();
        int rowCount = (items.size() + 1) / 2;
        double contentHeight = rowCount == 0 ? 86
                : IngredientCard.HEIGHT + (rowCount - 1) * (IngredientCard.HEIGHT + ROW_GAP);
        setPrefSize(342.356, contentHeight);
        if (items.isEmpty()) {
            EmptyState emptyState = new EmptyState(EmptyState.Type.INGREDIENT);
            emptyState.setLayoutX((342.356 - 252) / 2.0);
            getChildren().add(emptyState);
            return;
        }
        for (int index = 0; index < items.size(); index++) {
            IngredientCard card = new IngredientCard(items.get(index), onIngredientSelected);
            card.setLayoutX(index % 2 == 0 ? 0 : IngredientCard.WIDTH + COLUMN_GAP);
            card.setLayoutY((index / 2) * (IngredientCard.HEIGHT + ROW_GAP));
            getChildren().add(card);
        }
    }
}
