module com.example.knapsackvisualization {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Відкриваємо основний пакет — без цього JavaFX не може
    // створити екземпляр MainApp через рефлексію
    opens com.example.knapsackvisualization to javafx.graphics, javafx.fxml;
    opens com.example.knapsackvisualization.controller to javafx.fxml;
    opens com.example.knapsackvisualization.model to javafx.fxml;
    opens com.example.knapsackvisualization.logic to javafx.fxml;
}