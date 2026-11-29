package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.component.BottomNavigationBar;
import com.kelompok1.escoffier.ui.component.ExpiringIngredientsCard;
import com.kelompok1.escoffier.ui.component.HeroHeader;
import com.kelompok1.escoffier.ui.component.RecipeGrid;
import com.kelompok1.escoffier.ui.component.SearchBar;
import com.kelompok1.escoffier.ui.data.HomeData;
import com.kelompok1.escoffier.ui.data.RecipeItem;

import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.application.Platform;
import javafx.scene.layout.Pane;
import java.util.function.Consumer;

/** Composition root for the Beranda screen. */
public class HomeView extends Pane {
    public static final double WIDTH = 402;
    public static final double HEIGHT = 874;
    private static final double RECIPE_LIST_TOP = 556;

    private final SearchBar searchBar;
    private final Pane overlayLayer = new Pane();
    private final Consumer<RecipeItem> onEditRecipe;
    private final Consumer<RecipeItem> onDeleteRecipe;
    private final Consumer<RecipeItem> onCookRecipe;

    public HomeView(HomeData data) {
        this(data, destination -> { });
    }

    public HomeView(HomeData data, Consumer<String> onNavigate) {
        this(data, onNavigate, recipe -> { }, recipe -> { });
    }

    public HomeView(HomeData data, Consumer<String> onNavigate,
                    Consumer<RecipeItem> onEditRecipe, Consumer<RecipeItem> onDeleteRecipe) {
        this(data, onNavigate, onEditRecipe, onDeleteRecipe, recipe -> { });
    }

    public HomeView(HomeData data, Consumer<String> onNavigate,
                    Consumer<RecipeItem> onEditRecipe, Consumer<RecipeItem> onDeleteRecipe,
                    Consumer<RecipeItem> onCookRecipe) {
        this.onEditRecipe = onEditRecipe;
        this.onDeleteRecipe = onDeleteRecipe;
        this.onCookRecipe = onCookRecipe;
        setPrefSize(WIDTH, HEIGHT);
        setMinSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);

        RecipeGrid recipeGrid = new RecipeGrid(data.recipes(), 29, RECIPE_LIST_TOP, this::showRecipeDetails);
        double contentHeight = Math.max(HEIGHT, RECIPE_LIST_TOP + recipeGrid.getContentHeight());

        Pane content = new Pane();
        content.setPrefSize(WIDTH, contentHeight);
        content.setMinSize(WIDTH, contentHeight);
        content.setMaxSize(WIDTH, contentHeight);

        HeroHeader hero = new HeroHeader(data.userName());
        hero.setLayoutX(0);
        hero.setLayoutY(0);

        searchBar = new SearchBar();
        searchBar.setLayoutX(42);
        searchBar.setLayoutY(313);

        ExpiringIngredientsCard expiryCard = new ExpiringIngredientsCard(data.expiringIngredients());
        expiryCard.setLayoutX(32);
        expiryCard.setLayoutY(392);

        content.getChildren().addAll(hero, searchBar, expiryCard, recipeGrid);
        searchBar.getTextField().textProperty().addListener((observable, oldValue, newValue) -> {
            recipeGrid.setRecipes(data.recipes().stream().filter(recipe -> recipe.matches(newValue)).toList());
            resizeContent(content, recipeGrid);
        });

        ScrollPane scroll = new ScrollPane(content);
        scroll.setPrefSize(WIDTH, HEIGHT);
        scroll.setMinSize(WIDTH, HEIGHT);
        scroll.setMaxSize(WIDTH, HEIGHT);
        scroll.setFitToWidth(false);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: white; -fx-background: white; -fx-padding: 0;");

        BottomNavigationBar navigation = new BottomNavigationBar("Home", onNavigate);
        navigation.setLayoutX(32);
        navigation.setLayoutY(774);
        overlayLayer.setPrefSize(WIDTH, HEIGHT);
        overlayLayer.setMouseTransparent(true);
        getChildren().addAll(scroll, navigation, overlayLayer);
    }

    /** Exposes the input so a controller can attach search behavior later. */
    public SearchBar getSearchBar() {
        return searchBar;
    }

    private void resizeContent(Pane content, RecipeGrid recipeGrid) {
        double height = Math.max(HEIGHT, RECIPE_LIST_TOP + recipeGrid.getContentHeight());
        content.setPrefSize(WIDTH, height);
        content.setMinSize(WIDTH, height);
        content.setMaxSize(WIDTH, height);
    }

    private void showRecipeDetails(RecipeItem recipe) {
        RecipeDetailSheet sheet = new RecipeDetailSheet(recipe, this::dismissRecipeDetails, selected -> {
            dismissRecipeDetails();
            Platform.runLater(() -> onEditRecipe.accept(selected));
        }, selected -> {
            try {
                onDeleteRecipe.accept(selected);
                dismissRecipeDetails();
            } catch (RuntimeException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Gagal menghapus resep");
                alert.setHeaderText(null);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }, onCookRecipe);
        overlayLayer.getChildren().setAll(sheet);
        overlayLayer.setMouseTransparent(false);
    }

    private void dismissRecipeDetails() {
        overlayLayer.getChildren().clear();
        overlayLayer.setMouseTransparent(true);
    }
}
