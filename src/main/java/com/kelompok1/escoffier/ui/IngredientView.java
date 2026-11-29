package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.component.AddIngredientButton;
import com.kelompok1.escoffier.ui.component.AddInventoryIngredientSheet;
import com.kelompok1.escoffier.ui.component.BottomNavigationBar;
import com.kelompok1.escoffier.ui.component.ExpiringIngredientsCard;
import com.kelompok1.escoffier.ui.component.IngredientGrid;
import com.kelompok1.escoffier.ui.component.SearchBar;
import com.kelompok1.escoffier.ui.data.HomeData;
import com.kelompok1.escoffier.ui.data.IngredientItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.scene.text.FontWeight;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

/** Composition root for the Ingredient inventory screen. */
public final class IngredientView extends Pane {
    private static final double INGREDIENT_LIST_TOP = 417;
    private static final double LIST_BOTTOM_SPACE = 190;
    private final SearchBar searchBar;
    private final List<IngredientItem> ingredients;
    private final IngredientGrid ingredientGrid;
    private final Consumer<IngredientItem> onIngredientAdded;
    private Pane content;
    private String currentQuery = "";

    public IngredientView(HomeData data, Consumer<String> onNavigate) {
        this(data, List.of(), onNavigate, item -> { });
    }

    public IngredientView(HomeData data, List<IngredientItem> ingredients,
                          Consumer<String> onNavigate, Consumer<IngredientItem> onIngredientAdded) {
        this.ingredients = new ArrayList<>(ingredients);
        this.onIngredientAdded = onIngredientAdded;
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);

        content = new Pane();
        resizeContent(content, ingredientGridHeight());

        ImageView heroBackground = new ImageView(UiAssets.maskedColor(
                UiAssets.image("/images/fx/hero_mask.png"), 598, 290, 0xFFFBBE6B));
        heroBackground.setLayoutX(-98);
        heroBackground.setLayoutY(-30);
        content.getChildren().add(heroBackground);

        ImageView icon = UiAssets.imageView("/images/fx/ingredient_icon.png", 55, 55);
        icon.setLayoutX(43);
        icon.setLayoutY(50);
        Label title = UiAssets.label("Ingredient", 32, FontWeight.EXTRA_BOLD, Color.BLACK);
        title.setLayoutX(36);
        title.setLayoutY(106);
        title.setPrefSize(339, 48);

        searchBar = new SearchBar("Cari Bahan");
        searchBar.setLayoutX(39);
        searchBar.setLayoutY(173);
        ExpiringIngredientsCard expiringCard = new ExpiringIngredientsCard(data.expiringIngredients());
        expiringCard.setLayoutX(33);
        expiringCard.setLayoutY(252);

        ingredientGrid = new IngredientGrid(this.ingredients);
        ingredientGrid.setLayoutX(30);
        ingredientGrid.setLayoutY(INGREDIENT_LIST_TOP);
        content.getChildren().addAll(icon, title, searchBar, expiringCard, ingredientGrid);

        searchBar.getTextField().textProperty().addListener((observable, oldValue, newValue) -> {
            currentQuery = newValue == null ? "" : newValue.trim().toLowerCase();
            refreshIngredientList();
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

        AddIngredientButton addButton = new AddIngredientButton(this::showAddIngredientDialog);
        addButton.setLayoutX(100);
        addButton.setLayoutY(695);
        BottomNavigationBar navigation = new BottomNavigationBar("Ingredient", onNavigate);
        navigation.setLayoutX(32);
        navigation.setLayoutY(774);
        getChildren().addAll(scroll, addButton, navigation);
    }

    public SearchBar getSearchBar() {
        return searchBar;
    }

    public IngredientGrid getIngredientGrid() {
        return ingredientGrid;
    }

    private void refreshIngredientList() {
        ingredientGrid.setItems(ingredients.stream()
                .filter(item -> item.name().toLowerCase().contains(currentQuery)
                        || item.category().toLowerCase().contains(currentQuery))
                .toList());
        resizeContent(content, ingredientGrid.getPrefHeight());
    }

    private void showAddIngredientDialog() {
        AddInventoryIngredientSheet[] sheetRef = new AddInventoryIngredientSheet[1];
        Runnable close = () -> getChildren().remove(sheetRef[0]);
        sheetRef[0] = new AddInventoryIngredientSheet(item -> {
            ingredients.add(item);
            onIngredientAdded.accept(item);
            refreshIngredientList();
            close.run();
        }, close);
        getChildren().add(sheetRef[0]);
    }

    private double ingredientGridHeight() {
        int rows = (ingredients.size() + 1) / 2;
        return rows == 0 ? 0 : 64.906 + (rows - 1) * 75.419;
    }

    private void resizeContent(Pane content, double gridHeight) {
        double height = Math.max(HomeView.HEIGHT, INGREDIENT_LIST_TOP + gridHeight + LIST_BOTTOM_SPACE);
        content.setPrefSize(HomeView.WIDTH, height);
        content.setMinSize(HomeView.WIDTH, height);
        content.setMaxSize(HomeView.WIDTH, height);
    }
}
