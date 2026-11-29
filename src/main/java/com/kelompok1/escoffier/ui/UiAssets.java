package com.kelompok1.escoffier.ui;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Shared font and image loading for the JavaFX screens. */
public final class UiAssets {
    private static final Map<String, Image> IMAGES = new HashMap<>();
    private static final Map<String, Font> FONTS = new HashMap<>();

    private UiAssets() {
    }

    public static Image image(String path) {
        return IMAGES.computeIfAbsent(path, resourcePath -> {
            if (resourcePath.startsWith("file:")) {
                return new Image(resourcePath, false);
            }
            var resource = UiAssets.class.getResource(resourcePath);
            if (resource == null) {
                throw new IllegalStateException("Aset tidak ditemukan: " + resourcePath);
            }
            return new Image(resource.toExternalForm(), false);
        });
    }

    public static ImageView imageView(String path, double width, double height) {
        ImageView view = new ImageView(image(path));
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(false);
        view.setSmooth(true);
        return view;
    }

    public static Label label(String value, double size, FontWeight weight, Color color) {
        Label label = new Label(value);
        label.setFont(font(size, weight));
        label.setTextFill(color);
        label.setPadding(Insets.EMPTY);
        label.setWrapText(false);
        label.setMinSize(0, 0);
        return label;
    }

    public static Font font(double size, FontWeight weight) {
        String path = switch (weight) {
            case LIGHT -> "/fonts/Poppins-Light.ttf";
            case MEDIUM -> "/fonts/Poppins-Medium.ttf";
            case SEMI_BOLD -> "/fonts/Poppins-SemiBold.ttf";
            case BOLD -> "/fonts/Poppins-Bold.ttf";
            case EXTRA_BOLD -> "/fonts/Poppins-ExtraBold.ttf";
            default -> "/fonts/Poppins-Regular.ttf";
        };
        String key = path + "@" + size;
        return FONTS.computeIfAbsent(key, ignored -> {
            try (InputStream stream = UiAssets.class.getResourceAsStream(path)) {
                if (stream == null) {
                    throw new IllegalStateException("Font tidak ditemukan: " + path);
                }
                Font font = Font.loadFont(stream, size);
                if (font == null) {
                    throw new IllegalStateException("Font tidak dapat dibaca: " + path);
                }
                return font;
            } catch (Exception exception) {
                throw new IllegalStateException("Tidak dapat memuat font " + path, exception);
            }
        });
    }

    public static WritableImage maskedColor(Image mask, int width, int height, int argb) {
        PixelReader reader = mask.getPixelReader();
        WritableImage result = new WritableImage(width, height);
        PixelWriter writer = result.getPixelWriter();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int alpha = reader.getArgb(x, y) >>> 24;
                writer.setArgb(x, y, (alpha << 24) | (argb & 0x00FFFFFF));
            }
        }
        return result;
    }

    public static WritableImage maskedPhoto(Image source, Image mask, int width, int height,
                                             double sourceX, double sourceY,
                                             double sourceWidth, double sourceHeight,
                                             int maskOffsetX, int maskOffsetY) {
        PixelReader sourceReader = source.getPixelReader();
        PixelReader maskReader = mask.getPixelReader();
        WritableImage result = new WritableImage(width, height);
        PixelWriter writer = result.getPixelWriter();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int maskX = x + maskOffsetX;
                int maskY = y + maskOffsetY;
                int maskAlpha = maskX >= 0 && maskY >= 0
                        && maskX < (int) mask.getWidth() && maskY < (int) mask.getHeight()
                        ? maskReader.getArgb(maskX, maskY) >>> 24 : 0;
                if (maskAlpha == 0) {
                    writer.setArgb(x, y, 0);
                    continue;
                }

                double sourcePixelX = sourceX + (x + 0.5) * sourceWidth / width - 0.5;
                double sourcePixelY = sourceY + (y + 0.5) * sourceHeight / height - 0.5;
                int color = sampleBilinear(sourceReader, sourcePixelX, sourcePixelY,
                        (int) source.getWidth(), (int) source.getHeight());
                int alpha = (color >>> 24) * maskAlpha / 255;
                writer.setArgb(x, y, (alpha << 24) | (color & 0x00FFFFFF));
            }
        }
        return result;
    }

    private static int sampleBilinear(PixelReader reader, double x, double y, int width, int height) {
        double sampleX = Math.max(0, Math.min(width - 1, x));
        double sampleY = Math.max(0, Math.min(height - 1, y));
        int x0 = (int) Math.floor(sampleX);
        int y0 = (int) Math.floor(sampleY);
        int x1 = Math.min(width - 1, x0 + 1);
        int y1 = Math.min(height - 1, y0 + 1);
        double fractionX = sampleX - x0;
        double fractionY = sampleY - y0;
        int topLeft = reader.getArgb(x0, y0);
        int topRight = reader.getArgb(x1, y0);
        int bottomLeft = reader.getArgb(x0, y1);
        int bottomRight = reader.getArgb(x1, y1);

        int alpha = interpolate(topLeft >>> 24, topRight >>> 24,
                bottomLeft >>> 24, bottomRight >>> 24, fractionX, fractionY);
        int red = interpolate((topLeft >>> 16) & 255, (topRight >>> 16) & 255,
                (bottomLeft >>> 16) & 255, (bottomRight >>> 16) & 255, fractionX, fractionY);
        int green = interpolate((topLeft >>> 8) & 255, (topRight >>> 8) & 255,
                (bottomLeft >>> 8) & 255, (bottomRight >>> 8) & 255, fractionX, fractionY);
        int blue = interpolate(topLeft & 255, topRight & 255,
                bottomLeft & 255, bottomRight & 255, fractionX, fractionY);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static int interpolate(int topLeft, int topRight, int bottomLeft, int bottomRight,
                                   double fractionX, double fractionY) {
        double top = topLeft + (topRight - topLeft) * fractionX;
        double bottom = bottomLeft + (bottomRight - bottomLeft) * fractionX;
        return (int) Math.round(top + (bottom - top) * fractionY);
    }
}
