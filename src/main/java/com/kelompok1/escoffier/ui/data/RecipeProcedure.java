package com.kelompok1.escoffier.ui.data;

import java.util.Objects;

/** A named recipe step and its instructions. */
public record RecipeProcedure(String title, String steps) {
    public RecipeProcedure {
        Objects.requireNonNull(title, "title");
        steps = steps == null ? "" : steps;
    }
}
