package com.kelompok1.escoffier;

import com.kelompok1.escoffier.ui.AppShell;
import com.kelompok1.escoffier.ui.HomeView;
import com.kelompok1.escoffier.ui.data.HomeData;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {


        Scene scene = new Scene(new AppShell(HomeData.empty()), HomeView.WIDTH, HomeView.HEIGHT, Color.WHITE);
        var stylesheet = App.class.getResource("/style/app.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        stage.setTitle("Escoffier");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
