package com.kelompok1.escoffier.ui.data;

import java.util.Objects;

/** Ingredient attached to a recipe. */
public record RecipeIngredient(String name, String amount, String unit) {
    public RecipeIngredient {
        Objects.requireNonNull(name, "name");
        amount = amount == null ? "" : amount;
        unit = unit == null ? "" : unit;
    }
}
