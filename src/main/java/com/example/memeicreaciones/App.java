package com.example.memeicreaciones;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource("/com/example/memeicreaciones/principal-view.fxml");
        if (vista == null) {
            System.out.println("No se encontró la vista principal");
            System.exit(0);
        }
        FXMLLoader loader = new FXMLLoader(vista);
        Parent root = loader.load();
        //*PrincipalController controller = loader.getController();
        stage.setTitle("Memei Creaciones");
        //*stage.setOnCloseRequest(event -> controller.confirmarCierre(event));
        stage.setScene(new Scene(root));
        stage.setMinWidth(900);
        stage.setMinHeight(500);
        stage.show();
    }
}
