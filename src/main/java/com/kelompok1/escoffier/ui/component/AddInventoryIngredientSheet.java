package com.kelompok1.escoffier.ui.component;

import com.kelompok1.escoffier.Bahan;
import com.kelompok1.escoffier.ui.HomeView;
import com.kelompok1.escoffier.ui.UiAssets;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import javafx.util.StringConverter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/** Add ingredient bottom sheet matching the Ingredient flow in Figma. */
public final class AddInventoryIngredientSheet extends Pane {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd / MM / yyyy");

    public AddInventoryIngredientSheet(Consumer<Bahan> onAdd, Runnable onClose) {
        this(null, onAdd, ignored -> { }, onClose);
    }

    public AddInventoryIngredientSheet(Bahan bahanUntukDiedit, Consumer<Bahan> onSave, Runnable onClose) {
        this(bahanUntukDiedit, onSave, ignored -> { }, onClose);
    }

    public AddInventoryIngredientSheet(Bahan bahanUntukDiedit, Consumer<Bahan> onSave,
                                       Consumer<Bahan> onDelete, Runnable onClose) {
        setPrefSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMinSize(HomeView.WIDTH, HomeView.HEIGHT);
        setMaxSize(HomeView.WIDTH, HomeView.HEIGHT);

        Rectangle backdrop = new Rectangle(HomeView.WIDTH, HomeView.HEIGHT, Color.color(0, 0, 0, 0.38));
        backdrop.setOnMouseClicked(event -> onClose.run());

        Pane sheet = new Pane();
        sheet.setLayoutY(203);
        sheet.setPrefSize(402, 671);
        Rectangle roundedTop = new Rectangle(402, 56, Color.WHITE);
        roundedTop.setArcWidth(56);
        roundedTop.setArcHeight(56);
        Rectangle body = new Rectangle(402, 643, Color.WHITE);
        body.setLayoutY(28);
        sheet.getChildren().addAll(roundedTop, body);
        installDragToDismiss(sheet, onClose);

        Rectangle handle = new Rectangle(40, 4, Color.web("#DADADA"));
        handle.setLayoutX(181);
        handle.setLayoutY(12);
        handle.setArcWidth(4);
        handle.setArcHeight(4);

        boolean modeEdit = bahanUntukDiedit != null;
        Label title = label(modeEdit ? "Edit Ingredient" : "Add Ingredient", 22,
                FontWeight.BOLD, Color.web("#202020"),
                24, 38, 300, 32);
        Label subtitle = label("Simpan bahan dan pantau kedaluwarsanya.", 12,
                FontWeight.NORMAL, Color.web("#656565"), 24, 77, 354, 18);

        Pane closeButton = new Pane();
        closeButton.setLayoutX(334);
        closeButton.setLayoutY(31);
        closeButton.setPrefSize(44, 44);
        closeButton.setBackground(new Background(new BackgroundFill(
                Color.web("#F7F7F7"), new CornerRadii(22), Insets.EMPTY)));
        ImageView closeIcon = UiAssets.imageView("/images/fx/ingredient_sheet_close.png", 20, 20);
        closeIcon.setLayoutX(12);
        closeIcon.setLayoutY(12);
        closeButton.getChildren().add(closeIcon);
        closeButton.setOnMouseClicked(event -> onClose.run());

        Label nameLabel = label("Ingredient Name", 13, FontWeight.MEDIUM, Color.web("#202020"),
                24, 120, 354, 18);
        TextField name = field("Contoh: Bawang putih", 24, 148, 354, 48);

        Label categoryLabel = label("Category", 13, FontWeight.MEDIUM, Color.web("#202020"),
                24, 214, 354, 18);
        ComboBox<String> category = comboBox("Pilih kategori", Bahan.KATEGORI.toArray(String[]::new));
        category.setLayoutX(24);
        category.setLayoutY(242);
        category.setPrefSize(354, 48);
        category.setStyle(comboStyle());
        category.getStyleClass().add("ingredient-sheet-combo");
        ImageView categoryChevron = UiAssets.imageView("/images/fx/ingredient_sheet_chevron.png", 20, 20);
        categoryChevron.setLayoutX(343);
        categoryChevron.setLayoutY(255);
        categoryChevron.setMouseTransparent(true);

        Label amountLabel = label("Netto", 13, FontWeight.MEDIUM, Color.web("#202020"),
                24, 308, 222, 18);
        TextField amount = field("Contoh: 250", 24, 336, 222, 48);
        Label unitLabel = label("Unit", 13, FontWeight.MEDIUM, Color.web("#202020"),
                258, 308, 120, 18);
        ComboBox<String> unit = comboBox(null, Bahan.SATUAN.toArray(String[]::new));
        unit.setValue("g");
        unit.setLayoutX(258);
        unit.setLayoutY(336);
        unit.setPrefSize(120, 48);
        unit.setStyle(comboStyle());
        unit.getStyleClass().add("ingredient-sheet-combo");
        ImageView unitChevron = UiAssets.imageView("/images/fx/ingredient_sheet_chevron.png", 20, 20);
        unitChevron.setLayoutX(343);
        unitChevron.setLayoutY(349);
        unitChevron.setMouseTransparent(true);

        Label expirationLabel = label("Expiration Date", 13, FontWeight.MEDIUM,
                Color.web("#202020"), 24, 402, 354, 18);
        DatePicker expiration = new DatePicker();
        expiration.setPromptText("DD / MM / YYYY");
        expiration.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : DATE_FORMAT.format(date);
            }

            @Override
            public LocalDate fromString(String value) {
                return value == null || value.isBlank() ? null : LocalDate.parse(value, DATE_FORMAT);
            }
        });
        expiration.setLayoutX(24);
        expiration.setLayoutY(430);
        expiration.setPrefSize(354, 48);
        expiration.setStyle("-fx-background-color: white; -fx-background-radius: 8; "
                + "-fx-border-color: #C2C2C2; -fx-border-radius: 8; -fx-padding: 0 36px 0 0;");
        expiration.getStyleClass().add("ingredient-sheet-date-picker");
        expiration.getEditor().setFont(UiAssets.font(13, FontWeight.NORMAL));
        expiration.getEditor().setPromptText("DD / MM / YYYY");
        expiration.getEditor().setStyle("-fx-background-color: transparent; -fx-background-insets: 0; "
                + "-fx-padding: 0 0 0 13; -fx-prompt-text-fill: #656565;");
        if (modeEdit) {
            name.setText(bahanUntukDiedit.getNamaBahan());
            category.setValue(bahanUntukDiedit.getKategori());
            amount.setText(Integer.toString(bahanUntukDiedit.getJumlahStok()));
            unit.setValue(bahanUntukDiedit.getSatuan());
            String storedDate = bahanUntukDiedit.getTanggalKedaluwarsa();
            if (storedDate != null && !storedDate.isBlank()) {
                expiration.setValue(LocalDate.parse(storedDate));
            }
        }
        ImageView calendarIcon = UiAssets.imageView("/images/fx/ingredient_sheet_calendar.png", 20, 20);
        calendarIcon.setLayoutX(343);
        calendarIcon.setLayoutY(443);
        calendarIcon.setMouseTransparent(true);

        Pane quantity = quantityControl();
        quantity.setLayoutX(106);
        quantity.setLayoutY(505);
        quantity.setVisible(!modeEdit);

        Pane cancel = actionButton("Cancel", 106, 52,
                Color.WHITE, Color.web("#DADADA"), Color.web("#202020"));
        cancel.setLayoutX(modeEdit ? 142 : 24);
        cancel.setLayoutY(567);
        Pane add = actionButton(modeEdit ? "Save" : "Add Ingredient", modeEdit ? 106 : 236, 52,
                Color.web("#CC3775"),
                Color.web("#CC3775"), Color.WHITE);
        add.setLayoutX(modeEdit ? 260 : 142);
        add.setLayoutY(567);
        Pane delete = modeEdit
                ? actionButton("Delete", 106, 52, Color.WHITE, Color.web("#D63B3B"), Color.web("#D63B3B"))
                : null;
        if (delete != null) {
            delete.setLayoutX(24);
            delete.setLayoutY(567);
            delete.setOnMouseClicked(event -> onDelete.accept(bahanUntukDiedit));
        }

        int[] amountCount = {1};
        ImageView minusCircle = (ImageView) quantity.getChildren().get(0);
        ImageView plusCircle = (ImageView) quantity.getChildren().get(1);
        Label countLabel = (Label) quantity.getChildren().get(4);
        minusCircle.setOnMouseClicked(event -> {
            if (amountCount[0] > 1) countLabel.setText(Integer.toString(--amountCount[0]));
        });
        plusCircle.setOnMouseClicked(event -> countLabel.setText(Integer.toString(++amountCount[0])));
        cancel.setOnMouseClicked(event -> onClose.run());
        add.setOnMouseClicked(event -> {
            if (name.getText().isBlank()) {
                name.requestFocus();
            } else if (category.getValue() == null) {
                category.requestFocus();
                category.show();
            } else if (amount.getText().isBlank()) {
                amount.requestFocus();
            } else {
                String stock = multipliedAmount(amount.getText().trim(), amountCount[0]);
                int stockValue;
                try {
                    stockValue = Integer.parseInt(stock);
                } catch (NumberFormatException e) {
                    amount.requestFocus();
                    return;
                }
                String expires = expiration.getValue() == null ? "" : DATE_FORMAT.format(expiration.getValue());
                String storedExpiration = expires.isBlank()
                        ? "" : LocalDate.parse(expires, DATE_FORMAT).toString();

                // Add new bahan object
                onSave.accept(new Bahan(name.getText().trim(), category.getValue(), stockValue,
                        unit.getValue(), storedExpiration));
            }
        });

        sheet.getChildren().addAll(handle, title, subtitle, closeButton, nameLabel, name,
                categoryLabel, category, categoryChevron, amountLabel, amount, unitLabel, unit,
                unitChevron, expirationLabel, expiration, calendarIcon, quantity, cancel, add);
        if (delete != null) sheet.getChildren().add(delete);
        getChildren().addAll(backdrop, sheet);
    }

    private Pane quantityControl() {
        Pane control = new Pane();
        control.setPrefSize(188, 36);
        ImageView minusCircle = UiAssets.imageView("/images/fx/ingredient_sheet_counter_circle.png", 36, 36);
        minusCircle.setPickOnBounds(true);
        ImageView plusCircle = UiAssets.imageView("/images/fx/ingredient_sheet_counter_circle.png", 36, 36);
        plusCircle.setLayoutX(152);
        plusCircle.setPickOnBounds(true);
        ImageView minus = UiAssets.imageView("/images/fx/ingredient_sheet_minus.png", 34, 34);
        minus.setMouseTransparent(true);
        minus.setLayoutX(1);
        minus.setLayoutY(1);
        ImageView plus = UiAssets.imageView("/images/fx/ingredient_sheet_plus.png", 34, 34);
        plus.setMouseTransparent(true);
        plus.setLayoutX(153);
        plus.setLayoutY(1);
        Label amount = label("1", 20, FontWeight.BOLD, Color.BLACK, 93, 3, 16, 30);
        amount.setMouseTransparent(true);
        amount.setAlignment(Pos.CENTER);
        control.getChildren().addAll(minusCircle, plusCircle, minus, plus, amount);
        return control;
    }

    private ComboBox<String> comboBox(String prompt, String... options) {
        ComboBox<String> box = new ComboBox<>(FXCollections.observableArrayList(options));
        box.setPromptText(prompt);
        box.setEditable(false);
        return box;
    }

    private String comboStyle() {
        return "-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #C2C2C2; "
                + "-fx-border-radius: 8; -fx-padding: 0 38px 0 13; -fx-font-family: 'Poppins'; -fx-font-size: 13px;";
    }

    private TextField field(String prompt, double x, double y, double width, double height) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setFont(UiAssets.font(13, FontWeight.NORMAL));
        field.setLayoutX(x);
        field.setLayoutY(y);
        field.setPrefSize(width, height);
        field.setStyle("-fx-background-color: white; -fx-background-insets: 0; -fx-background-radius: 8; "
                + "-fx-border-color: #C2C2C2; -fx-border-radius: 8; -fx-padding: 0 13; "
                + "-fx-text-fill: #202020; -fx-prompt-text-fill: #656565;");
        return field;
    }

    private Label label(String text, double size, FontWeight weight, Color color,
                        double x, double y, double width, double height) {
        Label label = UiAssets.label(text, size, weight, color);
        label.setLayoutX(x);
        label.setLayoutY(y);
        label.setPrefSize(width, height);
        return label;
    }

    private Pane actionButton(String text, double width, double height, Color fill,
                              Color border, Color textColor) {
        Pane button = new Pane();
        button.setPrefSize(width, height);
        button.setBackground(new Background(new BackgroundFill(fill, new CornerRadii(12), Insets.EMPTY)));
        button.setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                border, javafx.scene.layout.BorderStrokeStyle.SOLID, new CornerRadii(12),
                new javafx.scene.layout.BorderWidths(1))));
        Label label = label(text, 14, FontWeight.SEMI_BOLD, textColor, 0, 0, width, height);
        label.setAlignment(Pos.CENTER);
        label.setMouseTransparent(true);
        button.getChildren().add(label);
        button.setStyle("-fx-cursor: hand;");
        return button;
    }

    private String multipliedAmount(String value, int count) {
        try {
            double result = Double.parseDouble(value) * count;
            return result == Math.rint(result) ? Long.toString((long) result) : Double.toString(result);
        } catch (NumberFormatException ignored) {
            return value;
        }
    }

    private void installDragToDismiss(Pane sheet, Runnable onClose) {
        double[] pressY = new double[1];
        double[] dragY = new double[1];
        boolean[] dragging = new boolean[1];
        sheet.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            pressY[0] = event.getScreenY();
            dragY[0] = 0;
            dragging[0] = event.getScreenY() <= sheet.localToScreen(0, 0).getY() + 28;
        });
        sheet.addEventFilter(MouseEvent.MOUSE_DRAGGED, event -> {
            if (!dragging[0]) return;
            dragY[0] = Math.max(0, event.getScreenY() - pressY[0]);
            sheet.setTranslateY(dragY[0]);
            event.consume();
        });
        sheet.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if (!dragging[0]) return;
            dragging[0] = false;
            if (dragY[0] > 110) onClose.run();
            else {
                TranslateTransition transition = new TranslateTransition(Duration.millis(160), sheet);
                transition.setFromY(dragY[0]);
                transition.setToY(0);
                transition.play();
            }
        });
    }
}
