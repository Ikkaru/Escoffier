package com.kelompok1.escoffier.ui;

import com.kelompok1.escoffier.ui.component.BottomNavigationBar;
import com.kelompok1.escoffier.ui.data.RecipeItem;
import com.kelompok1.escoffier.ui.data.RecipeIngredient;
import com.kelompok1.escoffier.ui.data.RecipeProcedure;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Figma Add New Recipe screen, with editable fields and repeatable ingredient/procedure rows. */
public final class AddRecipeView extends Pane {
    private final Pane content = new Pane();
    private final TextField recipeName = field("Recipe name", 41, 248, 200, 38);
    private final TextField recipeCategory = field("Category", 253, 248, 112, 38);
    private final TextArea description = new TextArea();
    private final Pane ingredientRows = new Pane();
    private final Pane procedureRows = new Pane();
    private final List<TextField[]> ingredients = new ArrayList<>();
    private final List<TextArea> procedures = new ArrayList<>();
    private final List<TextField> procedureTitles = new ArrayList<>();
    private Pane ingredientAction;
    private Pane procedureAction;
    private Label procedureHeading;
    private Label descriptionHeading;
    private Pane submitAction;
    private final Label uploadText;
    private final Rectangle uploadBorder;
    private String imagePath;
    private final Consumer<RecipeItem> onSave;
    private final Consumer<String> onNavigate;
    private final RecipeItem recipeUntukDiedit;

    public AddRecipeView(Consumer<String> onNavigate, Consumer<RecipeItem> onSave) {
        this(onNavigate, null, onSave);
    }

    public AddRecipeView(Consumer<String> onNavigate, RecipeItem recipeUntukDiedit,
                         Consumer<RecipeItem> onSave) {
        this.onNavigate = onNavigate;
        this.onSave = onSave;
        this.recipeUntukDiedit = recipeUntukDiedit;
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);

        content.setPrefSize(402, 1260);
        content.setMinSize(402, 1260);
        ImageView hero = new ImageView(UiAssets.maskedColor(
                UiAssets.image("/images/fx/hero_mask.png"), 598, 290, 0xFFFBBE6B));
        hero.setLayoutX(-98);
        hero.setLayoutY(-30);
        hero.setMouseTransparent(true);
        content.getChildren().add(hero);

        ImageView icon = UiAssets.imageView("/images/fx/recipe_header_icon.png", 42.8869, 49.7619);
        icon.setLayoutX(39);
        icon.setLayoutY(53);
        Label title = UiAssets.label("Recipe", 32, FontWeight.EXTRA_BOLD, Color.BLACK);
        title.setLayoutX(36);
        title.setLayoutY(106);
        title.setPrefSize(339, 48);
        Label subtitle = UiAssets.label(recipeUntukDiedit == null ? "Add New Recipe" : "Edit Recipe",
                24, FontWeight.MEDIUM, Color.BLACK);
        subtitle.setLayoutX(36);
        subtitle.setLayoutY(147);
        content.getChildren().addAll(icon, title, subtitle);

        content.getChildren().addAll(sectionLabel("Recipe Name", 41, 218), recipeName,
                sectionLabel("Category", 253, 218), recipeCategory,
                sectionLabel("Food Image", 41, 303));
        Pane upload = new Pane();
        upload.setLayoutX(36);
        upload.setLayoutY(333);
        upload.setPrefSize(329, 171.39);
        uploadBorder = new Rectangle(329, 171.39, Color.TRANSPARENT);
        uploadBorder.setStroke(Color.web("#DF7C2E"));
        uploadBorder.setStrokeWidth(2.244);
        uploadBorder.setStrokeDashOffset(2);
        uploadBorder.getStrokeDashArray().setAll(7.5, 5.5);
        uploadBorder.setArcWidth(56.836);
        uploadBorder.setArcHeight(56.836);
        uploadBorder.setMouseTransparent(true);
        ImageView uploadIcon = UiAssets.imageView("/images/fx/upload_image.png", 46.508, 46.508);
        uploadIcon.setLayoutX(141.25);
        uploadIcon.setLayoutY(39.62);
        uploadIcon.setMouseTransparent(true);
        uploadText = UiAssets.label("Upload an Image", 12.919, FontWeight.MEDIUM, Color.BLACK);
        uploadText.setLayoutX(95);
        uploadText.setLayoutY(88.71);
        uploadText.setPrefWidth(140);
        uploadText.setAlignment(Pos.CENTER);
        uploadText.setMouseTransparent(true);
        Pane select = actionButton("Select File", 114.547, 29.283, Color.web("#54AFBA"), 12.919);
        select.setLayoutX(107.66);
        select.setLayoutY(112.82);
        select.setPickOnBounds(true);
        select.setOnMouseClicked(event -> chooseImage());
        upload.getChildren().addAll(uploadBorder, uploadIcon, uploadText, select);
        content.getChildren().add(upload);

        Label ingredientHeading = sectionLabel("Ingredient", 41, 530);
        content.getChildren().addAll(ingredientHeading, ingredientRows);
        ingredientAction = addPlusAction(content, "Add new Ingredient", 104, 706, 193, 34,
                this::showIngredientDialog);

        procedureHeading = sectionLabel("Procedure", 41, 763);
        content.getChildren().addAll(procedureHeading, procedureRows);
        procedureAction = addPlusAction(content, "Add new Procedure", 104, 897, 193, 34,
                this::showProcedureDialog);

        descriptionHeading = sectionLabel("Description", 39, 965);
        description.setFont(UiAssets.font(12, FontWeight.NORMAL));
        description.setPromptText("Description about the food\nMax: 200 words");
        description.setWrapText(true);
        description.setLayoutX(39);
        description.setLayoutY(995);
        description.setPrefSize(324, 125);
        description.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E2E2E2; "
                + "-fx-border-radius: 10; -fx-padding: 10 13 10 13; -fx-text-fill: black; "
                + "-fx-prompt-text-fill: rgba(0,0,0,0.28);");
        submitAction = actionButton(recipeUntukDiedit == null ? "Add This Recipe" : "Save Changes",
                324, 55, Color.web("#CC3775"), 20);
        submitAction.setLayoutX(39);
        submitAction.setLayoutY(1149);
        content.getChildren().addAll(descriptionHeading, description, submitAction);
        submitAction.setOnMouseClicked(event -> save());
        if (recipeUntukDiedit != null) {
            recipeName.setText(recipeUntukDiedit.title());
            recipeCategory.setText(recipeUntukDiedit.category());
            description.setText(recipeUntukDiedit.description());
            imagePath = recipeUntukDiedit.imageResource();
            if (imagePath != null && !imagePath.isBlank()) {
                uploadText.setText("Image selected");
                uploadBorder.setStroke(Color.web("#54AFBA"));
            }
            for (RecipeIngredient ingredient : recipeUntukDiedit.ingredients()) {
                addIngredient(ingredient.name(), ingredient.amount(), ingredient.unit());
            }
            for (RecipeProcedure procedure : recipeUntukDiedit.procedures()) {
                addProcedure(procedure.title(), procedure.steps());
            }
        }
        recipeName.setDisable(false);
        recipeName.setMouseTransparent(false);
        recipeCategory.setDisable(false);
        recipeCategory.setMouseTransparent(false);
        recipeName.toFront();
        recipeCategory.toFront();
        upload.toFront();
        updateSectionPositions();

        ScrollPane scroll = new ScrollPane(content);
        scroll.setPrefSize(402, 874);
        scroll.setMinSize(402, 874);
        scroll.setMaxSize(402, 874);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPannable(true);
        scroll.setStyle("-fx-background-color: white; -fx-background: white; -fx-padding: 0;");
        BottomNavigationBar navigation = new BottomNavigationBar("Recipe", destination -> {
            if (destination.equals("Home") || destination.equals("Recipe")) onNavigate.accept(destination);
        });
        navigation.setLayoutX(32);
        navigation.setLayoutY(774);
        getChildren().addAll(scroll, navigation);
    }

    private TextField field(String prompt, double x, double y, double width, double height) {
        TextField input = new TextField();
        input.setPromptText(prompt);
        input.setFont(UiAssets.font(12, FontWeight.NORMAL));
        input.setLayoutX(x);
        input.setLayoutY(y);
        input.setPrefSize(width, height);
        input.setStyle("-fx-background-color: white; -fx-background-radius: 9; -fx-border-color: #E5E5E5; "
                + "-fx-border-radius: 9; -fx-padding: 0 13; -fx-prompt-text-fill: rgba(0,0,0,0.28);");
        return input;
    }

    private Label sectionLabel(String text, double x, double y) {
        Label label = UiAssets.label(text, 15, FontWeight.MEDIUM, Color.BLACK);
        label.setLayoutX(x);
        label.setLayoutY(y);
        return label;
    }

    private Pane actionButton(String text, double width, double height, Color color, double fontSize) {
        Pane button = new Pane();
        button.setPrefSize(width, height);
        button.setBackground(new Background(new BackgroundFill(color, new CornerRadii(12), Insets.EMPTY)));
        button.setStyle("-fx-cursor: hand;");
        Label label = UiAssets.label(text, fontSize,
                fontSize > 18 ? FontWeight.SEMI_BOLD : FontWeight.MEDIUM, Color.WHITE);
        label.setPrefSize(width, height);
        label.setAlignment(Pos.CENTER);
        button.getChildren().add(label);
        return button;
    }

    private Pane addPlusAction(Pane parent, String text, double x, double y, double width, double height,
                               Runnable action) {
        Pane button = new Pane();
        button.setLayoutX(x);
        button.setLayoutY(y);
        button.setPrefSize(width, height);
        Rectangle circle = new Rectangle(34, 34, Color.web("#54AFBA"));
        circle.setArcWidth(34);
        circle.setArcHeight(34);
        ImageView plus = UiAssets.imageView("/images/fx/form_plus.png", 24, 24);
        plus.setLayoutX(5);
        plus.setLayoutY(5);
        Label label = UiAssets.label(text, 15, FontWeight.MEDIUM, Color.BLACK);
        label.setLayoutX(45);
        label.setLayoutY(5);
        button.getChildren().addAll(circle, plus, label);
        button.setStyle("-fx-cursor: hand;");
        button.setOnMouseClicked(event -> action.run());
        parent.getChildren().add(button);
        return button;
    }

    private void showIngredientDialog() {
        Pane overlay = new Pane();
        overlay.setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        Rectangle scrim = new Rectangle(HomeView.WIDTH, HomeView.HEIGHT, Color.color(0, 0, 0, 0.34));
        Pane dialog = new Pane();
        dialog.setLayoutX(26);
        dialog.setLayoutY(292);
        dialog.setPrefSize(350, 290);
        dialog.setStyle("-fx-background-color: white; -fx-background-radius: 24;");

        Label title = UiAssets.label("Tambah Ingredient", 20, FontWeight.SEMI_BOLD, Color.BLACK);
        title.setLayoutX(24);
        title.setLayoutY(22);
        Label close = UiAssets.label("×", 26, FontWeight.NORMAL, Color.web("#777777"));
        close.setLayoutX(310);
        close.setLayoutY(16);
        close.setStyle("-fx-cursor: hand;");

        Label nameLabel = UiAssets.label("Nama ingredient", 13, FontWeight.MEDIUM, Color.BLACK);
        nameLabel.setLayoutX(24);
        nameLabel.setLayoutY(75);
        TextField nameInput = field("Contoh: Bawang putih", 24, 101, 302, 42);
        Label amountLabel = UiAssets.label("Jumlah", 13, FontWeight.MEDIUM, Color.BLACK);
        amountLabel.setLayoutX(24);
        amountLabel.setLayoutY(158);
        Label unitLabel = UiAssets.label("Satuan", 13, FontWeight.MEDIUM, Color.BLACK);
        unitLabel.setLayoutX(238);
        unitLabel.setLayoutY(158);
        TextField amountInput = field("Contoh: 20", 24, 184, 206, 42);
        TextField unitInput = field("mg", 238, 184, 88, 42);

        Pane cancel = actionButton("Batal", 135, 42, Color.web("#F1F1F1"), 14);
        cancel.setLayoutX(24);
        cancel.setLayoutY(230);
        ((Label) cancel.getChildren().get(0)).setTextFill(Color.web("#333333"));
        Pane add = actionButton("Tambah", 151, 42, Color.web("#CC3775"), 14);
        add.setLayoutX(179);
        add.setLayoutY(230);

        Runnable dismiss = () -> getChildren().remove(overlay);
        close.setOnMouseClicked(event -> dismiss.run());
        cancel.setOnMouseClicked(event -> dismiss.run());
        add.setOnMouseClicked(event -> {
            if (!nameInput.getText().isBlank()) {
                addIngredient(nameInput.getText().trim(), amountInput.getText().trim(), unitInput.getText().trim());
                dismiss.run();
            } else {
                nameInput.requestFocus();
            }
        });
        dialog.getChildren().addAll(title, close, nameLabel, nameInput, amountLabel, unitLabel,
                amountInput, unitInput, cancel, add);
        overlay.getChildren().addAll(scrim, dialog);
        getChildren().add(overlay);
        nameInput.requestFocus();
    }

    private void showProcedureDialog() {
        Pane overlay = new Pane();
        overlay.setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        Rectangle scrim = new Rectangle(HomeView.WIDTH, HomeView.HEIGHT, Color.color(0, 0, 0, 0.34));
        Pane dialog = new Pane();
        dialog.setLayoutX(26);
        dialog.setLayoutY(276);
        dialog.setPrefSize(350, 322);
        dialog.setStyle("-fx-background-color: white; -fx-background-radius: 24;");

        Label title = UiAssets.label("Tambah Procedure", 20, FontWeight.SEMI_BOLD, Color.BLACK);
        title.setLayoutX(24);
        title.setLayoutY(22);
        Label close = UiAssets.label("×", 26, FontWeight.NORMAL, Color.web("#777777"));
        close.setLayoutX(310);
        close.setLayoutY(16);
        close.setStyle("-fx-cursor: hand;");

        Label titleLabel = UiAssets.label("Nama procedure", 13, FontWeight.MEDIUM, Color.BLACK);
        titleLabel.setLayoutX(24);
        titleLabel.setLayoutY(75);
        TextField procedureName = field("Contoh: Preparation", 24, 101, 302, 42);
        Label stepLabel = UiAssets.label("Langkah", 13, FontWeight.MEDIUM, Color.BLACK);
        stepLabel.setLayoutX(24);
        stepLabel.setLayoutY(158);
        TextArea stepInput = new TextArea();
        stepInput.setPromptText("Tulis langkah-langkah memasak");
        stepInput.setFont(UiAssets.font(12, FontWeight.NORMAL));
        stepInput.setWrapText(true);
        stepInput.setLayoutX(24);
        stepInput.setLayoutY(184);
        stepInput.setPrefSize(302, 72);
        stepInput.setStyle("-fx-background-color: white; -fx-background-radius: 9; -fx-border-color: #E5E5E5; "
                + "-fx-border-radius: 9; -fx-padding: 8 10; -fx-prompt-text-fill: rgba(0,0,0,0.28);");

        Pane cancel = actionButton("Batal", 135, 42, Color.web("#F1F1F1"), 14);
        cancel.setLayoutX(24);
        cancel.setLayoutY(270);
        ((Label) cancel.getChildren().get(0)).setTextFill(Color.web("#333333"));
        Pane add = actionButton("Tambah", 151, 42, Color.web("#CC3775"), 14);
        add.setLayoutX(179);
        add.setLayoutY(270);

        Runnable dismiss = () -> getChildren().remove(overlay);
        close.setOnMouseClicked(event -> dismiss.run());
        cancel.setOnMouseClicked(event -> dismiss.run());
        add.setOnMouseClicked(event -> {
            if (!procedureName.getText().isBlank() && !stepInput.getText().isBlank()) {
                addProcedure(procedureName.getText().trim(), stepInput.getText().trim());
                dismiss.run();
            } else if (procedureName.getText().isBlank()) {
                procedureName.requestFocus();
            } else {
                stepInput.requestFocus();
            }
        });
        dialog.getChildren().addAll(title, close, titleLabel, procedureName,
                stepLabel, stepInput, cancel, add);
        overlay.getChildren().addAll(scrim, dialog);
        getChildren().add(overlay);
        procedureName.requestFocus();
    }

    private void addIngredient(String name, String amount, String unit) {
        int rowIndex = ingredients.size();
        double y = 564 + rowIndex * 23;
        TextField nameField = field("Ingredient", 75, y, 145, 23);
        TextField amountField = field("Jumlah", 222, y, 52, 23);
        TextField unitField = field("Satuan", 278, y, 58, 23);
        nameField.setText(name);
        amountField.setText(amount);
        unitField.setText(unit);
        nameField.setPrefWidth(145);
        nameField.setFont(UiAssets.font(15, FontWeight.MEDIUM));
        nameField.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-border-color: transparent; -fx-padding: 0;");
        amountField.setFont(UiAssets.font(15, FontWeight.MEDIUM));
        amountField.setAlignment(Pos.CENTER_RIGHT);
        amountField.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-border-color: transparent; -fx-padding: 0;");
        unitField.setFont(UiAssets.font(15, FontWeight.MEDIUM));
        unitField.setAlignment(Pos.CENTER_RIGHT);
        unitField.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-border-color: transparent; -fx-padding: 0 0 0 3;");
        unitField.textProperty().addListener((observable, oldValue, newValue) ->
                positionAmountAndUnit(amountField, unitField, y));
        positionAmountAndUnit(amountField, unitField, y);
        Label bullet = UiAssets.label("•", 15, FontWeight.MEDIUM, Color.BLACK);
        bullet.setLayoutX(53);
        bullet.setLayoutY(y);
        ingredientRows.getChildren().addAll(nameField, amountField, unitField);
        ingredientRows.getChildren().add(bullet);
        ingredients.add(new TextField[]{nameField, amountField, unitField});
        updateSectionPositions();
    }

    private void positionAmountAndUnit(TextField amountField, TextField unitField, double y) {
        double unitWidth = 58;
        if (unitField.getText() != null && !unitField.getText().isBlank()) {
            Text measurement = new Text(unitField.getText());
            measurement.setFont(UiAssets.font(15, FontWeight.MEDIUM));
            unitWidth = Math.min(58, Math.max(16, measurement.getLayoutBounds().getWidth() + 4));
        }
        double unitX = 336 - unitWidth;
        unitField.setPrefWidth(unitWidth);
        unitField.setLayoutX(unitX);
        unitField.setLayoutY(y);
        amountField.setLayoutX(unitX - 56);
        amountField.setLayoutY(y);
    }

    private void addProcedure(String title, String steps) {
        int index = procedures.size();
        double top = 33 + index * 105;
        Label number = UiAssets.label(Integer.toString(index + 1), 15, FontWeight.MEDIUM, Color.WHITE);
        number.setAlignment(Pos.CENTER);
        number.setLayoutX(51);
        number.setLayoutY(top);
        number.setPrefSize(34, 34);
        number.setStyle("-fx-background-color: #D87A32; -fx-background-radius: 24;");
        TextField heading = field("Preparation", 91, top + 1, 210, 30);
        heading.setText(title);
        heading.setFont(UiAssets.font(15, FontWeight.MEDIUM));
        heading.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-border-color: transparent; -fx-padding: 0;");
        TextArea step = new TextArea(steps);
        step.setFont(UiAssets.font(12, FontWeight.NORMAL));
        step.setLayoutX(91);
        step.setLayoutY(top + 35);
        step.setPrefSize(240, 61);
        step.setWrapText(true);
        step.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-border-color: transparent; -fx-padding: 0;");
        procedureRows.getChildren().addAll(number, heading, step);
        procedureTitles.add(heading);
        procedures.add(step);
        updateSectionPositions();
    }

    private void updateSectionPositions() {
        double ingredientActionY = 591 + ingredients.size() * 23;
        if (ingredientAction != null) ingredientAction.setLayoutY(ingredientActionY);
        if (procedureHeading == null) return;
        double procedureTop = ingredientActionY + 57;
        procedureHeading.setLayoutY(procedureTop);
        procedureRows.setLayoutY(procedureTop);
        if (procedureAction == null) return;
        double procedureBottom = procedureTop + (procedures.isEmpty()
                ? 33 : 134 + (procedures.size() - 1) * 105);
        procedureAction.setLayoutY(procedureBottom);
        double descriptionTop = procedureBottom + 68;
        descriptionHeading.setLayoutY(descriptionTop);
        description.setLayoutY(descriptionTop + 30);
        double submitY = descriptionTop + 184;
        submitAction.setLayoutY(submitY);
        content.setPrefHeight(Math.max(HomeView.HEIGHT, submitY + 180));
        content.setMinHeight(content.getPrefHeight());
    }

    private void chooseImage() {
        Window window = getScene() == null ? null : getScene().getWindow();
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih gambar resep");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg", "*.webp"));
        File selected = chooser.showOpenDialog(window);
        if (selected != null) {
            imagePath = selected.toURI().toString();
            uploadText.setText(selected.getName());
            uploadBorder.setStroke(Color.web("#54AFBA"));
        }
    }

    private void save() {
        if (recipeName.getText().isBlank()) {
            recipeName.requestFocus();
            return;
        }
        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
        for (TextField[] ingredient : ingredients) {
            if (!ingredient[0].getText().isBlank()) {
                recipeIngredients.add(new RecipeIngredient(ingredient[0].getText().trim(),
                        ingredient[1].getText().trim(), ingredient[2].getText().trim()));
            }
        }
        List<RecipeProcedure> recipeProcedures = new ArrayList<>();
        for (int index = 0; index < procedures.size(); index++) {
            String title = procedureTitles.get(index).getText().trim();
            String steps = procedures.get(index).getText().trim();
            if (!title.isBlank() || !steps.isBlank()) recipeProcedures.add(new RecipeProcedure(title, steps));
        }
        try {
            String status = recipeUntukDiedit == null ? "" : recipeUntukDiedit.status();
            String category = recipeCategory.getText().trim();
            onSave.accept(new RecipeItem(recipeName.getText().trim(), description.getText().trim(), imagePath,
                    status, category, recipeIngredients, recipeProcedures));
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal menyimpan resep");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}
