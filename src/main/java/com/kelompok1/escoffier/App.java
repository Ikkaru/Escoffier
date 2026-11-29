package com.kelompok1.escoffier;

// Java FX Imports
import com.kelompok1.escoffier.ui.AppShell;
import com.kelompok1.escoffier.ui.HomeView;
import com.kelompok1.escoffier.ui.data.HomeData;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;

// Module Imports
import com.kelompok1.escoffier.PengelolaPersediaan;
import com.kelompok1.escoffier.PengelolaResep;

public class App extends Application {
    public static final String USERNAME = "Ikhsan";

    @Override
    public void start(Stage stage) {
        // Buat Objek
        PengelolaPersediaan inventory = new PengelolaPersediaan();
        PengelolaResep recipeBook = new PengelolaResep();
        DaftarBelanja shoppingList = new DaftarBelanja();
        FileManager fileManager = new FileManager();

        // Load data dari file
        try {
            FileManager.DataAplikasi savedData = fileManager.bacaData();
            inventory.muatDaftarBahan(savedData.getDaftarBahan());
            savedData.getDaftarResep().forEach(recipeBook::tambahResep);
            savedData.getDaftarBelanja().getDaftarBelanja().forEach(shoppingList::tambahBahan);
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Gagal memuat data aplikasi.", e);
        }
        // Create Frame
        HomeData homeData = new HomeData(USERNAME, List.of(), List.of());
        Scene scene = new Scene(new AppShell(homeData, inventory, recipeBook,
                shoppingList, fileManager), HomeView.WIDTH, HomeView.HEIGHT, Color.WHITE);
        var stylesheet = App.class.getResource("/style/app.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        stage.setTitle("Escoffier");
        var appIcon = App.class.getResource("/images/logo_escoffier.png");
        if (appIcon != null) {
            stage.getIcons().add(new Image(appIcon.toExternalForm()));
        }
        stage.setResizable(false);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
