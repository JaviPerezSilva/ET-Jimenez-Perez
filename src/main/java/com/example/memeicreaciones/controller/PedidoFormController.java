package com.example.memeicreaciones.controller;

import com.example.memeicreaciones.dao.PersistenciaException;
import com.example.memeicreaciones.model.Cliente;
import com.example.memeicreaciones.model.FunkoHumano;
import com.example.memeicreaciones.model.FunkoMascota;
import com.example.memeicreaciones.model.FunkoPedido;
import com.example.memeicreaciones.repository.FunkoPedidoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;


public class PedidoFormController {
    private static final String ESTADO_INICIAL = "Agendado";
    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnActualizar;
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

    private final FunkoPedidoRepository repo;
    private final FunkoPedido pedidoEnEdicion;

    public PedidoFormController(FunkoPedidoRepository repo, FunkoPedido pedidoEnEdicion) {
        this.repo = repo;
        this.pedidoEnEdicion = pedidoEnEdicion;
    }
    @FXML
    private void initialize() {
        cmbTipoPedido.getItems().addAll("Funko Humano", "Funko Mascota");
        cmbEstado.getItems().addAll(PedidoFormController.ESTADO_INICIAL, "En Proceso", "Listo para Entrega", "Entregado");
        cmbGenero.getItems().addAll("Femenino", "Masculino");
        cmbTipoMascota.getItems().addAll("Gato", "Perro");

        cmbEstado.setValue(ESTADO_INICIAL);
        cmbEstado.setDisable(true);
        txtEdad.setDisable(true);
        chkConAccesorio.setDisable(true);
        cmbTipoMascota.setDisable(true);
        cmbGenero.setDisable(true);
        txtRazaMascota.setDisable(true);
        cmbEstado.setDisable(true);
        txtCodigo.setDisable(false);
        cmbTipoPedido.setOnAction((e) -> {
            String tipo = (String) cmbTipoPedido.getValue();
            cmbGenero.setDisable(!"Funko Humano".equals(tipo));
            txtEdad.setDisable(!"Funko Humano".equals(tipo));
            chkConAccesorio.setDisable(!"Funko Humano".equals(tipo));
            cmbTipoMascota.setDisable(!"Funko Mascota".equals(tipo));
            txtRazaMascota.setDisable(!"Funko Mascota".equals(tipo));
        });
        if (pedidoEnEdicion != null) {
            lblTitulo.setText("Editar Pedido");
            btnGuardar.setVisible(false);
            btnGuardar.setManaged(false);
            seleccionarFunkoPedido();
        } else {
            btnActualizar.setVisible(false);
            btnActualizar.setManaged(false);
        }
    }
    private void seleccionarFunkoPedido() {
        FunkoPedido seleccionado = pedidoEnEdicion;
        dpFechaReserva.setValue(seleccionado.getFechaReserva());
        txtCantFiguras.setText(String.valueOf(seleccionado.getCantFiguras()));
        txtCodigo.setText(String.valueOf(seleccionado.getCodigo()));
        cmbEstado.setValue(seleccionado.getEstado());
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
        cmbTipoPedido.setDisable(true);
    }
    @FXML
    private void guardarFunkoPedido() {
        try {
            LocalDate fechaReserva = dpFechaReserva.getValue();
            String tipoPedido = cmbTipoPedido.getValue();
            String codigo = txtCodigo.getText();
            String cantTxt = txtCantFiguras.getText();
            String estado = "Agendado";
            if (estado == null || estado.isBlank()) {
                estado = "Agendado";
            }
            boolean conCaja = chkConCaja.isSelected();

            String rut = txtRutCliente.getText();
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();

            if (fechaReserva == null) {
                lblMensaje.setText("Se debe seleccionar fecha de reserva");
                return;
            }
            if (tipoPedido == null || tipoPedido.isBlank()) {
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
            boolean codigoRep = repo.listarTodos().stream().anyMatch(p -> p.getCodigo().equalsIgnoreCase(codigoFor));
            if (codigoRep) {
                lblMensaje.setText("El codigo " + codigoFor + " ya existe");
                return;
            }
            if (cantTxt.isEmpty()) {
                lblMensaje.setText("Se debe ingresar la  cantidad de figuras");
                return;
            }
            int cantFiguras = Integer.parseInt(cantTxt);
            if (cantFiguras < 1 || cantFiguras > 10) {
                lblMensaje.setText("Cantidad invalida: Cantidad debe ser entre 1 y 10");
                return;
            }
            if (rut.isEmpty()) {
                lblMensaje.setText("Ingresa el RUT del cliente");
                return;
            }
            if (nombre.isEmpty()) {
                lblMensaje.setText("Ingresa el nombre del cliente");
                return;
            }
            if (telefono.isEmpty()) {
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
            if (!telefonoFor.matches("^9\\d{8}$")){
                lblMensaje.setText("Teléfono inválido: debe tener 9 dígitos y empezar con 9, ej. 912345678");
                return;
            }
            boolean rutConOtroNombre = repo.listarTodos().stream().anyMatch
                    (p ->p.getCliente().getRutCliente().equals(rutFor) && !p.getCliente().getNombre().equalsIgnoreCase(nombreFor));
            if (rutConOtroNombre) {
                lblMensaje.setText("El rut " + rutFor + " ya esta registrado con otro nombre");
                return;
            }
            Cliente cliente = new Cliente(rutFor, nombreFor, telefonoFor);
            if (tipoPedido.equals("Funko Humano")) {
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
                if (!edadTxt.trim().matches("\\d{1,3}")) {
                    lblMensaje.setText("La edad debe ser un número entero");
                    return;
                }
                int edad = Integer.parseInt(edadTxt.trim());
                if (edad < 1 || edad > 120) {
                    lblMensaje.setText("Edad invalida: debe estar entre 1 y 120");
                    return;
                }
                boolean conAccesorio = chkConAccesorio.isSelected();
                FunkoHumano h = new FunkoHumano(fechaReserva, cantFiguras, codigoFor, estado, cliente, genero, edad, conCaja, conAccesorio);
                repo.insertar(h);

            } else {
                String tipoMascota = cmbTipoMascota.getValue();
                String razaMascota = txtRazaMascota.getText();

                if (tipoMascota == null || tipoMascota.isBlank()) {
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
            cerrar();
        } catch(NumberFormatException e){
            lblMensaje.setText("La cantidad de figuras y la edad deben ser numeros");
        }catch (PersistenciaException e) {
            mostrarError("No fue posible guardar el pedido.", e);
        }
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
            if (!cantTxt.trim().matches("\\d{1,3}")) {
                lblMensaje.setText("La cantidad de figuras debe ser un número entero");
                return;
            }
            int cantFiguras = Integer.parseInt(cantTxt.trim());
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
            if (nombreFor.length() > 100) {
                lblMensaje.setText("El nombre puede tener como máximo 100 caracteres");
                return;
            }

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
                String razaMascota = txtRazaMascota.getText().trim();
                if (razaMascota.length() > 30) {
                    lblMensaje.setText("La raza puede tener como máximo 30 caracteres");
                    return;
                }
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

            cerrar();
        } catch (PersistenciaException e) {
            mostrarError("No fue posible actualizar el pedido.", e);
        } catch (NumberFormatException ex) {
            lblMensaje.setText("Cantidad de figuras y edad deben ser números.");
        }
    }
    @FXML
    private void limpiar(){
        if (pedidoEnEdicion != null) {
            seleccionarFunkoPedido();
            lblMensaje.setText("Mensaje:");
            return;
        }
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
        lblMensaje.setText("Mensaje:");
    }
    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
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

