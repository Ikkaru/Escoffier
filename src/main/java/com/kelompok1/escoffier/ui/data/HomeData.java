package com.kelompok1.escoffier.ui.data;

import java.util.List;
import java.util.Objects;

/** All user-provided content rendered by {@code HomeView}. */
public record HomeData(
        String userName,
        List<ExpiringIngredient> expiringIngredients,
        List<RecipeItem> recipes) {

    public HomeData {
        userName = userName == null ? "" : userName;
        expiringIngredients = List.copyOf(expiringIngredients);
        recipes = List.copyOf(recipes);
    }

    /** Empty application data; populate these lists from the application's data source. */
    public static HomeData empty() {
        return new HomeData("", List.of(), List.of());
    }
}
