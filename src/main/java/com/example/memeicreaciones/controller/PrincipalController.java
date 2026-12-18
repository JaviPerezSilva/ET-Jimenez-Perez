package com.example.memeicreaciones.controller;

import com.example.memeicreaciones.dao.PersistenciaException;
import com.example.memeicreaciones.model.*;
import com.example.memeicreaciones.repository.FunkoPedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import java.time.LocalDate;
import java.util.Locale;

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
    private ComboBox<String> cmbTipoMascota;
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
    @FXML
    private TextField txtBuscar;
    @FXML
    private TableColumn<FunkoPedido, String> colCliente;

    private final FunkoPedidoRepository repo;
    public PrincipalController(FunkoPedidoRepository repo) {
        this.repo = repo;
    }
    private FilteredList<FunkoPedido> pedidosFiltrados;
    private final ObservableList<FunkoPedido> listaFunkoPedidos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        cmbTipoPedido.getItems().addAll("Funko Humano", "Funko Mascota");
        txtEdad.setDisable(true);
        chkConAccesorio.setDisable(true);
        cmbTipoMascota.setDisable(true);
        cmbGenero.setDisable(true);
        txtRazaMascota.setDisable(true);
        cmbTipoMascota.getItems().addAll("Gato", "Perro");
        cmbEstado.getItems().addAll("Agendado", "En Proceso", "Listo para Entrega", "Entregado");
        cmbEstado.setValue("Agendado");
        cmbEstado.setDisable(true);
        txtCodigo.setDisable(false);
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
        colCliente.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCliente().getNombre()));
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
        pedidosFiltrados = new FilteredList<>(listaFunkoPedidos, pedido ->true);

        SortedList<FunkoPedido> pedidosOrd = new SortedList<>(pedidosFiltrados);
        pedidosOrd.comparatorProperty().bind(tblFunkoPedido.comparatorProperty());
        tblFunkoPedido.setItems(pedidosOrd);

        if (txtBuscar !=null){
            txtBuscar.textProperty().addListener((obs,oldVal,newVal)-> filtroBusqueda());
        }
        cargarFunkoPedidos();
    }

    private ObservableList<FunkoPedido> getFunkoPedido() {
        return listaFunkoPedidos;
    }

    public void cargarFunkoPedidos() {
        try {
            listaFunkoPedidos.setAll(repo.listarTodos());
            lblMensaje.setText("Productos cargados: " + getFunkoPedido().size());
        } catch (PersistenciaException e) {
            mostrarError("No fue posible cargar los productos. Revisa MySQL y la conexión.", e);
        }
    }
    private void filtroBusqueda(){
        String filtro = (txtBuscar == null || txtBuscar.getText() == null)
                ? ""
                : txtBuscar.getText().trim().toLowerCase();
        pedidosFiltrados.setPredicate(pedido -> {
            if (pedido == null  ){
                return false;
            }
            if (filtro.isEmpty()){
                return true;
            }
            String codigo = pedido.getCodigo() == null ? "" : pedido.getCodigo().toLowerCase();
            return codigo.contains(filtro);
        });
    }

    @FXML
    private void guardarFunkoPedido() {
        try {
            LocalDate fechaReserva = dpFechaReserva.getValue();
            String tipoPedido  = cmbTipoPedido.getValue();
            String codigo = txtCodigo.getText();
            String cantTxt = txtCantFiguras.getText();
            String estado = "Agendado";
            if(estado == null || estado.isBlank()){
                estado ="Agendado";
            }
            boolean conCaja = chkConCaja.isSelected();

            String rut = txtRutCliente.getText();
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();

            if(fechaReserva == null){
                lblMensaje.setText("Se debe seleccionar fecha de reserva");
                return;
            }
            if(tipoPedido == null || tipoPedido.isBlank()){
                lblMensaje.setText("se debe seleccionar tipo de pedido");
                return;
            }
            if (codigo.isEmpty()) {
                lblMensaje.setText("Se debe ingresar el codigo del pedido");
                return;
            }
            String codigoFor = codigo.trim();
            if (!codigoFor.matches("^P\\d{3}$")) {
                lblMensaje.setText("Código inválido: debe ser la letra P y 3 dígitos, ej. P005");
                return;
            }
            boolean codigoRep =repo.listarTodos().stream().anyMatch(p -> p.getCodigo().equalsIgnoreCase(codigoFor));
            if (codigoRep){
                lblMensaje.setText("El codigo "+ codigoFor + " ya existe");
                return;
            }
            if(cantTxt.isEmpty()){
                lblMensaje.setText("Se debe ingresar la  cantidad de figuras");
                return;
            }
            int cantFiguras = Integer.parseInt(cantTxt);
            if (cantFiguras < 1 || cantFiguras > 10){
                lblMensaje.setText("Cantidad invalida: Cantidad debe ser entre 1 y 10");
                return;
            }
            if(rut.isEmpty()){
                lblMensaje.setText("Ingresa el RUT del cliente");
                return;
            }
            if(nombre.isEmpty()){
                lblMensaje.setText("Ingresa el nombre del cliente");
                return;
            }
            if(telefono.isEmpty()){
                lblMensaje.setText("Se debe ingresar el telefono de cliente");
                return;
            }
            String rutFor = rut.trim();
            String nombreFor = nombre.trim();
            String telefonoFor = telefono.trim();

            if (!rutFor.matches("^\\d{7,8}-[\\dkK]$")) {
                lblMensaje.setText("RUT inválido: usa el formato 12345678-9");
                return;
            }
            if (!telefonoFor.matches("^\\+?[0-9\\s-]{8,15}$")){
                lblMensaje.setText("Teléfono inválido: debe tener 9 dígitos y empezar con 9, ej. 912345678");
                return;
            }
            Cliente cliente = new Cliente(rutFor,nombreFor,telefonoFor);
            if(tipoPedido.equals("Funko Humano")) {
                String genero = cmbGenero.getValue();
                String edadTxt = txtEdad.getText();

                if (genero == null || genero.isBlank()) {
                    lblMensaje.setText("Se debe seleccionar el genero");
                    return;
                }
                if (edadTxt.isEmpty()) {
                    lblMensaje.setText("Se debe ingresar la edad");
                    return;
                }
                int edad = Integer.parseInt(edadTxt);

                if (edad < 1 || edad >120){
                    lblMensaje.setText("Edad invalida: debe estar entre 1 y 120");
                    return;
                }
                boolean conAccesorio = chkConAccesorio.isSelected();
                FunkoHumano h = new FunkoHumano(fechaReserva, cantFiguras, codigoFor, estado, cliente, genero, edad, conCaja, conAccesorio);
                repo.insertar(h);

            }else{
                String tipoMascota = cmbTipoMascota.getValue();
                String razaMascota = txtRazaMascota.getText();

                if (tipoMascota == null || tipoMascota.isBlank()){
                    lblMensaje.setText("Se debe seleccionar el tipo de mascota");
                    return;
                }
                if (razaMascota.isEmpty()) {
                    lblMensaje.setText("Se debe ingresar la raza de la mascota");
                    return;
                }
                FunkoMascota m = new FunkoMascota(fechaReserva, cantFiguras, codigoFor, estado, cliente, tipoMascota, razaMascota, conCaja);
                repo.insertar(m);
            }

            cargarFunkoPedidos();
        } catch(NumberFormatException e){
            lblMensaje.setText("La cantidad de figuras y la edad deben ser numeros");
        }catch (PersistenciaException e) {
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
        confirmacion.setContentText("Esta acción quitará el registro de la base de datos.");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repo.eliminar(seleccionado.getCodigo());
                cargarFunkoPedidos();
            } catch (PersistenciaException e) {
                mostrarError("No fue posible eliminar el pedido.", e);
            }
        }
    }
    @FXML
    private void seleccionarFunkoPedido(){
        FunkoPedido seleccionado = tblFunkoPedido.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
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
        }
        cmbEstado.setDisable(false);
        txtCodigo.setDisable(true);
    }
    @FXML
    private void limpiar(){
        cmbTipoPedido.setValue(null);
        dpFechaReserva.setValue(null);
        txtCantFiguras.clear();
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        cmbEstado.setValue("Agendado");
        cmbEstado.setDisable(true);
        txtCodigo.setDisable(false);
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
            String tipoPedido  = cmbTipoPedido.getValue();
            String codigo = txtCodigo.getText();
            String cantTxt = txtCantFiguras.getText();
            String estado = cmbEstado.getValue();
            boolean conCaja = chkConCaja.isSelected();
            String rut = txtRutCliente.getText();
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();

            if (fechaReserva == null){
                lblMensaje.setText("Se debe seleccionar la  fecha de reserva a actualizar");
                return;
            }
            if (tipoPedido == null || tipoPedido.isBlank()){
                lblMensaje.setText("Se debe seleccionar tipo de pedido");
                return;
            }

            if (codigo.isBlank()){
                lblMensaje.setText("Se debe ingresar el codigo de pedido a acutalizar");
                return;
            }
            codigo = codigo.trim();
            if (!codigo.matches("^[A-Za-z0-9_-]{3,15}$")){
                lblMensaje.setText("Codigo Invalido");
                return;
            }
            if (estado == null || estado.isBlank()) {
                lblMensaje.setText("Se debe seleccionar el estado del pedido");
                return;
            }
            if(cantTxt.isEmpty()){
                lblMensaje.setText("Se debe ingresar la  cantidad de figuras");
                return;
            }
            int cantFiguras =Integer.parseInt(cantTxt);
            if (cantFiguras < 1 || cantFiguras > 10) {
                lblMensaje.setText("Cantidad invalida: Cantidad debe ser entre 1 y 10");
                return;
            }
            if(rut.isEmpty()){
                lblMensaje.setText("Se debe ingresar el rut de cliente");
                return;
            }
            if(nombre.isEmpty()){
                lblMensaje.setText("Se debe ingresar el nombre de cliente");
                return;
            }
            if(telefono.isEmpty()){
                lblMensaje.setText("Se debe ingresar el telefono de cliente");
                return;
            }
            String rutFor = rut.trim();
            String nombreFor = nombre.trim();
            String telefonoFor = telefono.trim();

            if (!rutFor.matches("^\\d{7,8}-[\\dkK]$")) {
                lblMensaje.setText("RUT inválido: usa el formato 12345678-9");
                return;
            }
            if (!telefonoFor.matches("^\\+?[0-9\\s-]{8,15}$")){
                lblMensaje.setText("Teléfono inválido: debe tener 9 dígitos y empezar con 9, ej. 912345678");
                return;
            }

            Cliente cliente = new Cliente(rutFor,nombreFor,telefonoFor);

            if("Funko Humano".equals(tipoPedido)) {
                String genero = cmbGenero.getValue();
                String edadTxt = txtEdad.getText();

                if (genero == null || genero.isBlank()) {
                    lblMensaje.setText("Se debe seleccionar el genero");
                    return;
                }
                if (edadTxt.isEmpty()) {
                    lblMensaje.setText("Se debe ingresar la edad");
                    return;
                }
                int edad = Integer.parseInt(edadTxt);

                if (edad < 1 || edad >120){
                    lblMensaje.setText("Edad invalida: debe estar entre 1 y 120");
                    return;
                }
                boolean conAccesorio = chkConAccesorio.isSelected();
                FunkoHumano h = new FunkoHumano(fechaReserva, cantFiguras, codigo, estado, cliente, genero, edad, conCaja, conAccesorio);
                repo.actualizar(h);

            }else{
                String tipoMascota = cmbTipoMascota.getValue();
                String razaMascota = txtRazaMascota.getText();

                if (tipoMascota == null || tipoMascota.isBlank()){
                    lblMensaje.setText("Se debe seleccionar el tipo de mascota");
                    return;
                }
                if (razaMascota.isEmpty()) {
                    lblMensaje.setText("Se debe ingresar la raza de la mascota");
                    return;
                }
                FunkoMascota m = new FunkoMascota(fechaReserva, cantFiguras, codigo, estado, cliente, tipoMascota, razaMascota, conCaja);
                repo.actualizar(m);
            }
        limpiar();
        cargarFunkoPedidos();
        lblMensaje.setText("Pedido actualizado correctamente");
        } catch (PersistenciaException e) {
            mostrarError("No fue posible actualizar el pedido.", e);
        } catch (NumberFormatException ex) {
            lblMensaje.setText("Cantidad de figuras y edad deben ser números.");
        }
    }

    private void mostrarError(String mensaje, PersistenciaException e) {
        e.printStackTrace();
        lblMensaje.getStyleClass().remove("label-success");
        if (!lblMensaje.getStyleClass().contains("label-error")) {
            lblMensaje.getStyleClass().add("label-error");
        }
        lblMensaje.setText(mensaje);
    }
}