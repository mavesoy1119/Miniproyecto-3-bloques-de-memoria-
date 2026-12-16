package org.example.memoria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MemoriaApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MemoriaApplication.class.getResource("memoria-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Bloques de memoria");
        stage.setScene(scene);
        stage.show();
    }
}
