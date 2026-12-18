module com.example.memeicreaciones {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires java.sql;
    requires java.desktop;

    opens com.example.memeicreaciones to javafx.fxml;
    opens com.example.memeicreaciones.controller to javafx.fxml;
    opens com.example.memeicreaciones.model to javafx.base;

    exports com.example.memeicreaciones;
}