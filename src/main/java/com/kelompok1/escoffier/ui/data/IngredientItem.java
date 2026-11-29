package com.kelompok1.escoffier.ui.data;

import java.util.Objects;

/** Inventory item shown by an ingredient card. */
public record IngredientItem(String name, String category, String expirationDate, String stock, String unit) {
    public IngredientItem {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(category, "category");
        stock = stock == null ? "" : stock;
        expirationDate = expirationDate == null ? "" : expirationDate;
        unit = unit == null ? "" : unit;
    }

    public IngredientItem(String name, String category, String expirationDate, int stock, String unit) {
        this(name, category, expirationDate, Integer.toString(stock), unit);
    }
}
