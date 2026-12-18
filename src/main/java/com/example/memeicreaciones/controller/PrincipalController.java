package com.example.memeicreaciones.controller;

import com.example.memeicreaciones.dao.PersistenciaException;
import com.example.memeicreaciones.model.Cliente;
import com.example.memeicreaciones.model.FunkoHumano;
import com.example.memeicreaciones.model.FunkoMascota;
import com.example.memeicreaciones.model.FunkoPedido;
import com.example.memeicreaciones.repository.FunkoPedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class PrincipalController {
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
            Cliente cliente = pedido.getCliente();
            String rut = (cliente == null || cliente.getRutCliente() == null) ? "" : cliente.getRutCliente().toLowerCase();
            return codigo.contains(filtro) || rut.contains(filtro);
        });
    }


    @FXML
    private void nuevoPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void editarPedido() {
        FunkoPedido seleccionado = tblFunkoPedido.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un pedido de la tabla para editarlo");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onTablaClick(MouseEvent e) {
        if (e.getClickCount() == 2) {
            editarPedido();
        }
    }

    private void abrirFormulario(FunkoPedido pedido) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/memeicreaciones/pedido-form-view.fxml"));
            loader.setControllerFactory(tipo -> new PedidoFormController(repo, pedido));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(pedido == null ? "Nuevo Pedido" : "Editar Pedido");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cargarFunkoPedidos();
        } catch (IOException e) {
            e.printStackTrace();
            lblMensaje.setText("No fue posible abrir el formulario.");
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
                repo.eliminar(seleccionado);
                cargarFunkoPedidos();
            } catch (PersistenciaException e) {
                mostrarError("No fue posible eliminar el pedido.", e);
            }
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
