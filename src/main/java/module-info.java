module com.example.memeicreaciones {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;

    opens com.example.memeicreaciones to javafx.fxml;
    exports com.example.memeicreaciones;
}