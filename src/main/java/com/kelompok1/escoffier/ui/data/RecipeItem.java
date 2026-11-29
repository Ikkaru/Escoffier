package com.kelompok1.escoffier.ui.data;

import java.util.Objects;
import java.util.List;
import java.util.Locale;

/** Content shown by a recipe card. Image paths are classpath paths, such as /images/recipe.png. */
public record RecipeItem(String title, String description, String imageResource, String status,
                         String category, List<RecipeIngredient> ingredients,
                         List<RecipeProcedure> procedures) {
    public RecipeItem {
        Objects.requireNonNull(title, "title");
        description = description == null ? "" : description;
        status = status == null ? "" : status;
        category = category == null ? "" : category;
        ingredients = List.copyOf(ingredients == null ? List.of() : ingredients);
        procedures = List.copyOf(procedures == null ? List.of() : procedures);
    }

    public RecipeItem(String title, String description, String imageResource, String status) {
        this(title, description, imageResource, status, "", List.of(), List.of());
    }

    public RecipeItem(String title, String description) {
        this(title, description, null, "", "", List.of(), List.of());
    }

    public boolean matches(String query) {
        if (query == null || query.isBlank()) return true;
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        return contains(title, normalized)
                || contains(description, normalized)
                || contains(category, normalized)
                || ingredients.stream().anyMatch(item -> contains(item.name(), normalized)
                        || contains(item.amount(), normalized) || contains(item.unit(), normalized))
                || procedures.stream().anyMatch(item -> contains(item.title(), normalized)
                        || contains(item.steps(), normalized));
    }

    private static boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }
}
