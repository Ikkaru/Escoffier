package com.kelompok1.escoffier;

import javafx.application.Application;

/** Classpath-safe entry point for launching the packaged JavaFX application. */
public final class ExecutableLauncher {
    private ExecutableLauncher() { }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
