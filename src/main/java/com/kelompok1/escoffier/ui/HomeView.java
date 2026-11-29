package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.component.BottomNavigationBar;
import com.kelompok1.escoffier.ui.component.ExpiringIngredientsCard;
import com.kelompok1.escoffier.ui.component.HeroHeader;
import com.kelompok1.escoffier.ui.component.RecipeGrid;
import com.kelompok1.escoffier.ui.component.SearchBar;
import com.kelompok1.escoffier.ui.data.HomeData;

import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import java.util.function.Consumer;

/** Composition root for the Beranda screen. */
public class HomeView extends Pane {
    public static final double WIDTH = 402;
    public static final double HEIGHT = 874;
    private static final double RECIPE_LIST_TOP = 556;

    private final SearchBar searchBar;

    public HomeView(HomeData data) {
        this(data, destination -> { });
    }

    public HomeView(HomeData data, Consumer<String> onNavigate) {
        setPrefSize(WIDTH, HEIGHT);
        setMinSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);

        RecipeGrid recipeGrid = new RecipeGrid(data.recipes());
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
        getChildren().addAll(scroll, navigation);
    }

    /** Exposes the input so a controller can attach search behavior later. */
    public SearchBar getSearchBar() {
        return searchBar;
    }
}
