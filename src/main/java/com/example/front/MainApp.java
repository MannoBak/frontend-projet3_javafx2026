package com.example.front;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/front/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 650);

        // Charger le CSS (assure-toi que le chemin existe)
        scene.getStylesheets().add(getClass().getResource("/com/example/front/styles.css").toExternalForm());

        stage.setTitle("Gestion Étudiants & Cours");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}