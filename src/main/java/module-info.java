module org.example.memoria {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.example.memoria to javafx.fxml;
    opens org.example.memoria.controller to javafx.fxml;
    exports org.example.memoria;
    exports org.example.memoria.model;
}
