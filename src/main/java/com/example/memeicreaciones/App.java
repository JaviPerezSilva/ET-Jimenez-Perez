package com.example.memeicreaciones;

import com.example.memeicreaciones.controller.PrincipalController;
import com.example.memeicreaciones.dao.FunkoPedidoDAOImpl;
import com.example.memeicreaciones.repository.FunkoPedidoRepository;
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
        loader.setControllerFactory(c ->
                new PrincipalController(new FunkoPedidoRepository(new FunkoPedidoDAOImpl())));
        Parent root = loader.load();

        stage.setTitle("Memei Creaciones");
        stage.setScene(new Scene(root));
        stage.setMinWidth(900);
        stage.setMinHeight(500);
        stage.show();
    }
}
