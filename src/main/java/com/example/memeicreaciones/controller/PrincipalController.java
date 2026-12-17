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
    private ComboBox<String> cmbTipoPedido;
    @FXML
    private DatePicker dpFechaReserva;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtCantFiguras;
    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private ComboBox<String> cmbGenero;
    @FXML
    private TextField txtEdad;
    @FXML
    private CheckBox chkConAccesorio;
    @FXML
    private CheckBox chkConCaja;
    @FXML
    private ComboBox cmbTipoMascota;
    @FXML
    private TextField txtRazaMascota;
    @FXML
    private TextField txtRutCliente;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private Label lblMensaje;


    @FXML
    private TableView<FunkoPedido> tblFunkoPedido;
    @FXML
    private TableColumn<FunkoPedido, String> colTipoPedido;
    @FXML
    private TableColumn<FunkoPedido, String> colCodigo;
    @FXML
    private TableColumn<FunkoPedido, LocalDate> colFechaReserva;
    @FXML
    private TableColumn<FunkoPedido, Integer> colCantFiguras;
    @FXML
    private TableColumn<FunkoPedido, String> colEstado;
    @FXML
    private TableColumn<FunkoPedido, Integer> colPrecioFinal;

    private final FunkoPedidoDAO dao = new FunkoPedidoDAO();
    private final ObservableList<FunkoPedido> listaFunkoPedidos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        cmbTipoPedido.getItems().addAll("Funko Humano", "Funko Mascota");
        txtEdad.setDisable(true);
        chkConAccesorio.setDisable(true);
        cmbTipoMascota.setDisable(true);
        cmbEstado.setDisable(true);
        cmbGenero.setDisable(true);
        txtRazaMascota.setDisable(true);
        cmbTipoMascota.getItems().addAll("Gato", "Perro");
        cmbEstado.getItems().addAll("Agendado", "En preparación", "Listo para Entrega","Entregado");
        cmbGenero.getItems().addAll("Femenino", "Masculino");
        cmbTipoPedido.setOnAction((e) -> {
            String tipo = (String) cmbTipoPedido.getValue();
            cmbGenero.setDisable(!"Funko Humano".equals(tipo));
            txtEdad.setDisable(!"Funko Humano".equals(tipo));
            chkConAccesorio.setDisable(!"Funko Humano".equals(tipo));
            cmbTipoMascota.setDisable(!"Funko Mascota".equals(tipo));
            txtRazaMascota.setDisable(!"Funko Mascota".equals(tipo));
        });
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colFechaReserva.setCellValueFactory(new PropertyValueFactory<>("fechaReserva"));
        colCantFiguras.setCellValueFactory(new PropertyValueFactory<>("cantFiguras"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrecioFinal.setCellValueFactory(new PropertyValueFactory<>("PrecioFinal"));
        colTipoPedido.setCellValueFactory(cellData -> {
            FunkoPedido prod = cellData.getValue();
            String tipoPedido = "";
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

    public void cargarFunkoPedidos() {
        try {
            listaFunkoPedidos.setAll(dao.listarTodos());
            lblMensaje.setText("Productos cargados: " + getFunkoPedido().size());
        } catch (PersistenciaException e) {
            mostrarError("No fue posible cargar los productos. Revisa MySQL y la conexión.", e);
        }
    }

    @FXML
    private void guardarFunkoPedido() {
        try {
            LocalDate fechaReserva = dpFechaReserva.getValue();
            int cantFiguras = Integer.parseInt(txtCantFiguras.getText());
            String codigo = txtCodigo.getText();
            String estado = (String) cmbEstado.getValue();
            boolean conCaja = chkConCaja.isSelected();
            Cliente cliente = new Cliente(
                    txtRutCliente.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText());
            if (cliente.getRutCliente().isBlank()
                    || cliente.getNombre().isBlank()
                    || cliente.getTelefono().isBlank()) {
                lblMensaje.setText("Debes ingresar rut, nombre y teléfono del cliente.");
                return;
            }
            if (cmbTipoPedido.getValue().equals("Funko Humano")) {
                String genero = (String) cmbEstado.getValue();
                int edad = Integer.parseInt(txtEdad.getText());
                boolean conAccesorio = chkConAccesorio.isSelected();
                FunkoHumano h = new FunkoHumano(fechaReserva, cantFiguras, codigo, estado, cliente, genero, edad, conCaja, conAccesorio);
                dao.insertar(h);
            } else {
                String tipoMascota = (String) cmbTipoMascota.getValue();
                String razaMascota = txtRazaMascota.getText();
                FunkoMascota m = new FunkoMascota(fechaReserva, cantFiguras, codigo, estado, cliente, tipoMascota, razaMascota, conCaja);
                dao.insertar(m);
            }
            cargarFunkoPedidos();
        } catch (PersistenciaException e) {
            mostrarError("No fue posible guardar el pedido.", e);
        }
    }

    @FXML
    private void eliminarFunkoPedido() {
        FunkoPedido seleccionado = tblFunkoPedido.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Selecciona un Pedido");
            alerta.setHeaderText(null);
            alerta.setContentText("Selecciona una fila de la tabla antes de eliminar.");
            alerta.showAndWait();
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar a " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción quitará el registro de la lista actual.");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                dao.eliminar(seleccionado.getCodigo());
                cargarFunkoPedidos();
            } catch (PersistenciaException e) {
                mostrarError("No fue posible eliminar el pedido.", e);
            }
        }
    }
    @FXML
    private void seleccionarFunkoPedido(){
        FunkoPedido seleccionado = tblFunkoPedido.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Selecciona un Pedido");
            alerta.setHeaderText(null);
            alerta.setContentText("Selecciona una fila de la tabla antes de eliminar.");
            alerta.showAndWait();
            return;
        }
        dpFechaReserva.setValue(seleccionado.getFechaReserva());
        txtCantFiguras.setText(String.valueOf(seleccionado.getCantFiguras()));
        txtCodigo.setText(String.valueOf(seleccionado.getCodigo()));
        cmbEstado.setValue(seleccionado.isEstado());
        txtRutCliente.setText(seleccionado.getCliente().getRutCliente());
        txtNombre.setText(seleccionado.getCliente().getNombre());
        txtTelefono.setText(seleccionado.getCliente().getTelefono());
        if (seleccionado instanceof FunkoHumano humano) {
            cmbTipoPedido.setValue("Funko Humano");
            cmbGenero.setValue(humano.getGenero());
            txtEdad.setText(String.valueOf(humano.getEdad()));
            chkConAccesorio.setSelected(humano.isConAccesorio());
            chkConCaja.setSelected(humano.isConCaja());
        } else if (seleccionado instanceof FunkoMascota mascota) {
            cmbTipoPedido.setValue("Funko Mascota");
            cmbTipoMascota.setValue(mascota.getTipoMascota());
            txtRazaMascota.setText(mascota.getRazaMascota());
            chkConCaja.setSelected(mascota.isConCaja());
        }txtCodigo.setDisable(true);
    }
    @FXML
    private void limpiar(){
        cmbTipoPedido.setValue(null);
        dpFechaReserva.setValue(null);
        txtCantFiguras.clear();
        txtCodigo.clear();
        cmbEstado.setValue(null);
        chkConCaja.setSelected(false);
        cmbGenero.setValue(null);
        txtEdad.clear();
        chkConAccesorio.setSelected(false);
        cmbTipoMascota.setValue(null);
        txtRazaMascota.clear();
        txtRutCliente.clear();
        txtNombre.clear();
        txtTelefono.clear();
    }
    @FXML
    private void actualizarFunkoPedido(){
        try{
            LocalDate fechaReserva = dpFechaReserva.getValue();
            int cantFiguras = Integer.parseInt(txtCantFiguras.getText());
            String codigo = txtCodigo.getText();
            String estado = (String) cmbEstado.getValue();
            boolean conCaja = chkConCaja.isSelected();
            Cliente cliente = new Cliente(
                txtRutCliente.getText(),
                txtNombre.getText(),
                txtTelefono.getText());

            if (cmbTipoPedido.getValue().equals("Funko Humano")) {
                cmbTipoPedido.setValue("Funko Humano");
                String genero = (String) cmbGenero.getValue();
                int edad = Integer.parseInt(txtEdad.getText());
                boolean conAccesorio = chkConAccesorio.isSelected();
                FunkoHumano h = new FunkoHumano(fechaReserva, cantFiguras, codigo, estado,
                    cliente, genero, edad, conCaja, conAccesorio);
                dao.actualizar(h);
            } else {
                String tipoMascota = (String) cmbTipoMascota.getValue();
                String razaMascota = txtRazaMascota.getText();
                FunkoMascota m = new FunkoMascota(fechaReserva, cantFiguras, codigo, estado,
                    cliente, tipoMascota, razaMascota, conCaja);
                dao.actualizar(m);
        }
        limpiar();
        cargarFunkoPedidos();
        } catch (PersistenciaException e) {
            mostrarError("No fue posible actualizar el pedido.", e);
        } catch (NumberFormatException ex) {
            lblMensaje.setText("Cantidad de figuras y edad deben ser números.");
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