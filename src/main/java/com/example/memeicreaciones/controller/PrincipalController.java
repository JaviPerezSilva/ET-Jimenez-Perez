package com.example.memeicreaciones.controller;

import com.example.memeicreaciones.model.FunkoPedido;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PrincipalController {
    @FXML
    private ComboBox cmbTipoPedido;
    @FXML private DatePicker dpFechaReserva;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtCantFiguras;
    @FXML private TextField txtEstado;
    @FXML private TextField txtGenero;
    @FXML private TextField txtEdad;
    @FXML private CheckBox chkConAccesorio;
    @FXML private CheckBox chkConCaja;
    @FXML private ComboBox cmbTipoMascota;
    @FXML private TextField txtRazaMascota;
    @FXML private CheckBox chkConCaja2;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private Label lblMensaje;


    @FXML private TableView<FunkoPedido> tblFunkoPedido;
   //* @FXML private TableColumn<FunkoPedido, Integer> colCodigo;
   //* @FXML private TableColumn<FunkoPedido, String> colNombre;
   //* @FXML private TableColumn<FunkoPedido, Integer> colPrecio;
   //* @FXML private TableColumn<FunkoPedido, Integer> colStock;
   //* @FXML private TableColumn<FunkoPedido, Integer> colPrecioFinal;
}
