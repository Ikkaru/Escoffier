package com.kelompok1.escoffier.ui.data;

import java.util.Objects;

/** Content shown by a recipe card. Image paths are classpath paths, such as /images/recipe.png. */
public record RecipeItem(String title, String description, String imageResource, String status) {
    public RecipeItem {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(description, "description");
        status = status == null || status.isBlank() ? "Dapat dibuat" : status;
    }

    public RecipeItem(String title, String description) {
        this(title, description, null, "Dapat dibuat");
    }
}
