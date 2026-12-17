package com.example.memeicreaciones.controller;

import com.example.memeicreaciones.dao.FunkoPedidoDAO;
import com.example.memeicreaciones.dao.PersistenciaException;
import com.example.memeicreaciones.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.LocalDate;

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
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblMensaje;


    @FXML private TableView<FunkoPedido> tblFunkoPedido;
    @FXML private TableColumn<FunkoPedido, String> colTipoPedido;
    @FXML private TableColumn<FunkoPedido, String> colCodigo;
    @FXML private TableColumn<FunkoPedido, LocalDate> colFechaReserva;
    @FXML private TableColumn<FunkoPedido, Integer> colCantFiguras;
    @FXML private TableColumn<FunkoPedido, String> colEstado;
    @FXML private TableColumn<FunkoPedido, Integer> colPrecioFinal;

    private final FunkoPedidoDAO dao = new FunkoPedidoDAO();
    private final ObservableList<FunkoPedido> listaFunkoPedidos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        cmbTipoPedido.getItems().addAll("Funko Humano", "Funko Mascota");
        txtGenero.setDisable(true);
        txtEdad.setDisable(true);
        chkConAccesorio.setDisable(true);
        cmbTipoMascota.setDisable(true);
        txtRazaMascota.setDisable(true);
        cmbTipoPedido.setOnAction((e) -> {
            String tipo = (String) cmbTipoPedido.getValue();
            txtGenero.setDisable(!"Funko Humano".equals(tipo));
            txtEdad.setDisable(!"Funko Humano".equals(tipo));
            chkConAccesorio.setDisable(!"Funko Humano".equals(tipo));
            cmbTipoMascota.setDisable(!"Funko Mascota".equals(tipo));
            cmbTipoMascota.getItems().addAll("Gato", "Perro");
            txtRazaMascota.setDisable(!"Funko Mascota".equals(tipo));
        });
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colFechaReserva.setCellValueFactory(new PropertyValueFactory<>("fechaReserva"));
        colCantFiguras.setCellValueFactory(new PropertyValueFactory<>("cantFiguras"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrecioFinal.setCellValueFactory(new PropertyValueFactory<>("PrecioFinal"));
        colTipoPedido.setCellValueFactory(cellData -> {
            FunkoPedido prod = cellData.getValue();
            String tipoPedido="";
            if (prod instanceof FunkoHumano) {
                tipoPedido = "Funko Humano";
            } else if (prod instanceof FunkoMascota) {
                tipoPedido = "Funko Mascota";
            }
            return new SimpleStringProperty(tipoPedido);
        });
        tblFunkoPedido.setItems(getFunkoPedido());
        cargarFunkoPedidos();
        }
        private ObservableList<FunkoPedido> getFunkoPedido() {
        return listaFunkoPedidos;
    }
        public void cargarFunkoPedidos()  {
            try {
            listaFunkoPedidos.setAll(dao.listarTodos());
            lblMensaje.setText("Productos cargados: " + getFunkoPedido().size());
        } catch (PersistenciaException e) {
            mostrarError("No fue posible cargar los productos. Revisa MySQL y la conexión.", e);
        }
    }
    @FXML
    private void guardarFunkoPedido() {
        try{
        LocalDate fechaReserva = dpFechaReserva.getValue();
        int cantFiguras = Integer.parseInt(txtCantFiguras.getText());
        String codigo = txtCodigo.getText();
        String estado = txtEstado.getText();
        boolean conCaja = chkConCaja.isSelected();
        Cliente cliente = new Cliente(
                txtRutCliente.getText(),
                txtNombre.getText(),
                txtTelefono.getText());
        if (cliente.getRutCliente().isBlank()
                || cliente.getNombreCliente().isBlank()
                || cliente.getTelefonoCliente().isBlank()) {
            lblMensaje.setText("Debes ingresar rut, nombre y teléfono del cliente.");
            return;
        }
        System.out.println("RUT enviado: [" + cliente.getRutCliente() + "]");
        if (cmbTipoPedido.getValue().equals("Funko Humano")){
            String genero = txtGenero.getText();
            int edad = Integer.parseInt(txtEdad.getText());
            boolean conAccesorio = chkConAccesorio.isSelected();
            FunkoHumano e= new FunkoHumano(fechaReserva, cantFiguras, codigo, estado, cliente, genero, edad, conCaja, conAccesorio);
            dao.insertar(e);
        }
        else {
            String tipoMascota = (String) cmbTipoMascota.getValue();
            String razaMascota = txtRazaMascota.getText();
            FunkoMascota v = new FunkoMascota(fechaReserva, cantFiguras, codigo, estado, cliente, tipoMascota, razaMascota, conCaja);
            dao.insertar(v);
        }
        cargarFunkoPedidos();
        } catch (PersistenciaException e) {
        mostrarError("No fue posible guardar el pedido.", e);
    }
    }
    private void mostrarError(String mensaje, PersistenciaException e) {
        e.printStackTrace(); // <-- agrega esta línea
        lblMensaje.getStyleClass().remove("label-success");
        if (!lblMensaje.getStyleClass().contains("label-error")) {
            lblMensaje.getStyleClass().add("label-error");
        }
        lblMensaje.setText(mensaje);
    }
}