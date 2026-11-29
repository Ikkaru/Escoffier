package com.kelompok1.escoffier.ui.data;

import java.util.List;
import java.util.Objects;

/** Inventory item shown by an ingredient card. */
public record IngredientItem(String name, String category, String expirationDate, int stock, String unit) {
    public IngredientItem {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(category, "category");
        expirationDate = expirationDate == null ? "" : expirationDate;
        unit = unit == null ? "" : unit;
    }

    /** Placeholder rows matching the Ingredient frame until inventory data is supplied. */
    public static List<IngredientItem> sample() {
        return java.util.stream.IntStream.range(0, 12)
                .mapToObj(index -> new IngredientItem("Nama Bahan", "Kategori", "", 20, "ml"))
                .toList();
    }
}
