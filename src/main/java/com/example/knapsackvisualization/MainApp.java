package com.example.knapsackvisualization;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/knapsackvisualization/main.fxml")
        );
        Scene scene = new Scene(loader.load(), 1280, 800);
        primaryStage.setTitle("Візуалізація задачі про рюкзак — Динамічне програмування");
        primaryStage.setMinWidth(950);
        primaryStage.setMinHeight(650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}