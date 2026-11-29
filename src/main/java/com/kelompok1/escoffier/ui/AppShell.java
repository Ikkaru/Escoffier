package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.data.HomeData;
import com.kelompok1.escoffier.ui.data.RecipeItem;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.layout.StackPane;

/** Switches between the implemented home and recipe screens. */
public class AppShell extends StackPane {
    private final HomeData data;
    private final List<RecipeItem> recipes;

    public AppShell(HomeData data) {
        this.data = data;
        this.recipes = new ArrayList<>(data.recipes());
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);
        show("Home");
    }

    private void show(String destination) {
        switch (destination) {
            case "Home" -> getChildren().setAll(new HomeView(currentData(), this::show));
            case "Recipe" -> getChildren().setAll(new RecipeView(currentData(), this::show,
                    () -> getChildren().setAll(new AddRecipeView(this::show, recipe -> {
                        recipes.add(recipe);
                        show("Recipe");
                    }))));
            case "Ingredient" -> getChildren().setAll(new IngredientView(currentData(), this::show));
            default -> { }
        }
    }

    private HomeData currentData() {
        return new HomeData(data.userName(), data.expiringIngredients(), recipes);
    }
}
