package com.kelompok1.escoffier.ui;

import java.util.function.Consumer;

import com.kelompok1.escoffier.ui.component.AddRecipeButton;
import com.kelompok1.escoffier.ui.component.BottomNavigationBar;
import com.kelompok1.escoffier.ui.component.RecipeGrid;
import com.kelompok1.escoffier.ui.component.SearchBar;
import com.kelompok1.escoffier.ui.data.HomeData;

import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.application.Platform;
import com.kelompok1.escoffier.ui.data.RecipeItem;

/** Recipe browsing screen matching the Recipe frame in Figma. */
public class RecipeView extends Pane {
    private final SearchBar searchBar;
    private final Pane overlayLayer = new Pane();
    private final Consumer<RecipeItem> onEditRecipe;
    private final Consumer<RecipeItem> onDeleteRecipe;
    private final Consumer<RecipeItem> onCookRecipe;

    public RecipeView(HomeData data, Consumer<String> onNavigate) {
        this(data, onNavigate, () -> { });
    }

    public RecipeView(HomeData data, Consumer<String> onNavigate, Runnable onAddRecipe) {
        this(data, onNavigate, onAddRecipe, recipe -> { }, recipe -> { });
    }

    public RecipeView(HomeData data, Consumer<String> onNavigate, Runnable onAddRecipe,
                      Consumer<RecipeItem> onEditRecipe, Consumer<RecipeItem> onDeleteRecipe) {
        this(data, onNavigate, onAddRecipe, onEditRecipe, onDeleteRecipe, recipe -> { });
    }

    public RecipeView(HomeData data, Consumer<String> onNavigate, Runnable onAddRecipe,
                      Consumer<RecipeItem> onEditRecipe, Consumer<RecipeItem> onDeleteRecipe,
                      Consumer<RecipeItem> onCookRecipe) {
        this.onEditRecipe = onEditRecipe;
        this.onDeleteRecipe = onDeleteRecipe;
        this.onCookRecipe = onCookRecipe;
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);

        RecipeGrid recipeGrid = new RecipeGrid(data.recipes(), 29, 260, this::showRecipeDetails);
        double contentHeight = Math.max(HomeView.HEIGHT, 260 + recipeGrid.getContentHeight());

        Pane content = new Pane();
        content.setPrefSize(HomeView.WIDTH, contentHeight);
        content.setMinSize(HomeView.WIDTH, contentHeight);
        content.setMaxSize(HomeView.WIDTH, contentHeight);

        ImageView heroBackground = new ImageView(UiAssets.maskedColor(
                UiAssets.image("/images/fx/hero_mask.png"), 598, 290, 0xFFFBBE6B));
        heroBackground.setLayoutX(-98);
        heroBackground.setLayoutY(-30);
        content.getChildren().add(heroBackground);

        ImageView recipeIcon = UiAssets.imageView("/images/fx/recipe_header_icon.png", 42.8869, 49.7619);
        recipeIcon.setLayoutX(39);
        recipeIcon.setLayoutY(53);
        content.getChildren().add(recipeIcon);

        Label title = UiAssets.label("Recipe", 32, FontWeight.EXTRA_BOLD, Color.BLACK);
        title.setLayoutX(36);
        title.setLayoutY(106);
        title.setPrefSize(339, 48);
        content.getChildren().add(title);

        searchBar = new SearchBar();
        searchBar.setLayoutX(42);
        searchBar.setLayoutY(171);
        content.getChildren().addAll(searchBar, recipeGrid);
        searchBar.getTextField().textProperty().addListener((observable, oldValue, newValue) -> {
            recipeGrid.setRecipes(data.recipes().stream()
                    .filter(recipe -> recipe.matches(newValue)).toList());
            resizeContent(content, recipeGrid);
        });

        ScrollPane scroll = new ScrollPane(content);
        scroll.setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        scroll.setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        scroll.setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);
        scroll.setFitToWidth(false);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: white; -fx-background: white; -fx-padding: 0;");

        AddRecipeButton addRecipe = new AddRecipeButton(event -> onAddRecipe.run());
        addRecipe.setLayoutX(100);
        addRecipe.setLayoutY(710);

        BottomNavigationBar navigation = new BottomNavigationBar("Recipe", onNavigate);
        navigation.setLayoutX(32);
        navigation.setLayoutY(774);
        overlayLayer.setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        overlayLayer.setMouseTransparent(true);
        getChildren().addAll(scroll, addRecipe, navigation, overlayLayer);
    }

    /** Exposes the input so a controller can attach recipe search behavior. */
    public SearchBar getSearchBar() {
        return searchBar;
    }

    private void resizeContent(Pane content, RecipeGrid recipeGrid) {
        double height = Math.max(HomeView.HEIGHT, 260 + recipeGrid.getContentHeight());
        content.setPrefSize(HomeView.WIDTH, height);
        content.setMinSize(HomeView.WIDTH, height);
        content.setMaxSize(HomeView.WIDTH, height);
    }

    private void showRecipeDetails(RecipeItem recipe) {
        RecipeDetailSheet sheet = new RecipeDetailSheet(recipe, () -> {
            overlayLayer.getChildren().clear();
            overlayLayer.setMouseTransparent(true);
        }, selected -> {
            overlayLayer.getChildren().clear();
            overlayLayer.setMouseTransparent(true);
            Platform.runLater(() -> onEditRecipe.accept(selected));
        }, selected -> {
            try {
                onDeleteRecipe.accept(selected);
            } catch (RuntimeException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Gagal menghapus resep");
                alert.setHeaderText(null);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
                return;
            }
            overlayLayer.getChildren().clear();
            overlayLayer.setMouseTransparent(true);
        }, onCookRecipe);
        overlayLayer.getChildren().setAll(sheet);
        overlayLayer.setMouseTransparent(false);
    }
}
