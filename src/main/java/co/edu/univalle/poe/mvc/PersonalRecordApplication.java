package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PersonalRecordApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(PersonalRecordApplication.class.getResource("view/juegoMemoria-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 680, 560);
        stage.setTitle("Bloques de memoria");
        stage.setScene(scene);
        stage.show();
    }
}
