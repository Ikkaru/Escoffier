package com.kelompok1.escoffier.ui.data;

import java.util.Objects;

/** Content shown in the home screen's expiring-ingredients card. */
public record ExpiringIngredient(String name, int daysRemaining) {
    public ExpiringIngredient {
        Objects.requireNonNull(name, "name");
    }

    public String displayDaysRemaining() {
        if (daysRemaining == 0) return "Hari ini";
        return daysRemaining + " hari";
    }
}
