package com.kelompok1.escoffier.ui.data;

import java.util.List;
import java.util.Objects;

/** All user-provided content rendered by {@code HomeView}. */
public record HomeData(
        String userName,
        List<ExpiringIngredient> expiringIngredients,
        List<RecipeItem> recipes) {

    public HomeData {
        Objects.requireNonNull(userName, "userName");
        expiringIngredients = List.copyOf(expiringIngredients);
        recipes = List.copyOf(recipes);
    }

    /** Initial content matching the current Figma frame; replace these lists with application data. */
    public static HomeData sample() {
        return new HomeData(
                "Ikhsan",
                List.of(
                        new ExpiringIngredient("Sayur Bayam", 1),
                        new ExpiringIngredient("Ayam", 3),
                        new ExpiringIngredient("Singkong", 7),
                        new ExpiringIngredient("Jamur", 10)),
                List.of(
                        new RecipeItem("Recepie Title", "Little description about this recepie"),
                        new RecipeItem("Recepie Title", "Little description about this recepie"),
                        new RecipeItem("Recepie Title", "Little description about this recepie"),
                        new RecipeItem("Recepie Title", "Little description about this recepie"),
                        new RecipeItem("Recepie Title", "Little description about this recepie"),
                        new RecipeItem("Recepie Title", "Little description about this recepie"),
                        new RecipeItem("Recepie Title", "Little description about this recepie"),
                        new RecipeItem("Recepie Title", "Little description about this recepie")));
    }
}
