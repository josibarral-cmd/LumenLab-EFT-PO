package cl.duoc.lumenlab.controlador;

import cl.duoc.lumenlab.App;
import cl.duoc.lumenlab.datos.OrdenDaoMySQL;
import cl.duoc.lumenlab.datos.OrganizacionDaoMySQL;
import cl.duoc.lumenlab.modelo.EstadoOrden;
import cl.duoc.lumenlab.modelo.Orden;
import cl.duoc.lumenlab.repositorio.OrdenRepository;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {
    @FXML private TableView<Orden> tabla;
    @FXML private TableColumn<Orden, String> colCodigo;
    @FXML private TableColumn<Orden, String> colTipo;
    @FXML private TableColumn<Orden, String> colOrganizacion;
    @FXML private TableColumn<Orden, String> colEstado;
    @FXML private TableColumn<Orden, String> colDescripcion;
    @FXML private TableColumn<Orden, Number> colCosto;
    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<String> cboTipoFiltro;
    @FXML private Label lblTotal;
    @FXML private Label lblSuma;

    // El Controller conoce al Repository, nunca al Connection ni al SQL.
    private final OrdenRepository repo = new OrdenRepository(new OrdenDaoMySQL(), new OrganizacionDaoMySQL());
    private final ObservableList<Orden> registros = FXCollections.observableArrayList();
    private final FilteredList<Orden> visibles = new FilteredList<>(registros, o -> true);
    private final NumberFormat pesos = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(v -> new ReadOnlyStringWrapper(v.getValue().getCodigo()));
        colTipo.setCellValueFactory(v -> new ReadOnlyStringWrapper(v.getValue().getTipo()));
        colOrganizacion.setCellValueFactory(v ->
            new ReadOnlyStringWrapper(v.getValue().getOrganizacion().getNombre()));
        colEstado.setCellValueFactory(v -> new ReadOnlyStringWrapper(v.getValue().getEstado().toString()));
        colDescripcion.setCellValueFactory(v -> new ReadOnlyStringWrapper(v.getValue().getDescripcion()));
        colCosto.setCellValueFactory(v -> new ReadOnlyObjectWrapper<>(v.getValue().calcularCosto()));
        colCosto.setCellFactory(c -> new javafx.scene.control.TableCell<>() {
            @Override protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : pesos.format(item.doubleValue()));
            }
        });

        cboTipoFiltro.getItems().addAll("Todos", "Impresión 3D", "Corte láser");
        cboTipoFiltro.setValue("Todos");
        tabla.setItems(visibles);
        txtBusqueda.textProperty().addListener((obs, anterior, nuevo) -> actualizarFiltro());
        cboTipoFiltro.valueProperty().addListener((obs, anterior, nuevo) -> actualizarFiltro());
        visibles.addListener((javafx.collections.ListChangeListener<Orden>) c -> actualizarResumen());
        cargarDatos();
    }

    private void actualizarFiltro() {
        String texto = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim().toLowerCase();
        String tipo = cboTipoFiltro.getValue();
        visibles.setPredicate(o -> {
            boolean coincideTexto = o.getCodigo().toLowerCase().contains(texto)
                || o.getOrganizacion().getNombre().toLowerCase().contains(texto);
            return coincideTexto && (tipo == null || "Todos".equals(tipo) || o.getTipo().equals(tipo));
        });
        actualizarResumen();
    }

    private void actualizarResumen() {
        lblTotal.setText("Total de órdenes: " + registros.size());
        double suma = 0;
        for (Orden orden : registros) suma += orden.calcularCosto();
        lblSuma.setText("Costo total: " + pesos.format(suma));
    }

    private void cargarDatos() {
        try {
            registros.setAll(repo.listar());
            actualizarFiltro();
        } catch (RuntimeException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML private void nuevo() { abrirFormulario(null); }

    @FXML private void editar() {
        Orden actual = tabla.getSelectionModel().getSelectedItem();
        if (actual == null) { mostrarError("Selecciona una orden para editar."); return; }
        if (actual.getEstado() == EstadoOrden.FINALIZADA) {
            mostrarError("No se puede editar una orden finalizada.");
            return;
        }
        abrirFormulario(actual);
    }

    @FXML private void eliminar() {
        Orden actual = tabla.getSelectionModel().getSelectedItem();
        if (actual == null) { mostrarError("Selecciona una orden para eliminar."); return; }
        if (actual.getEstado() == EstadoOrden.FINALIZADA) {
            mostrarError("No se puede eliminar una orden finalizada.");
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la orden " + actual.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        if (confirmar.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try {
            repo.eliminar(actual.getCodigo());
            cargarDatos();
        } catch (RuntimeException ex) { mostrarError(ex.getMessage()); }
    }

    @FXML private void recargar() { cargarDatos(); }

    private void abrirFormulario(Orden editar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/lumenlab/formulario.fxml"));
            Scene scene = new Scene(loader.load(), 650, 630);
            scene.getStylesheets().add(App.class.getResource("/cl/duoc/lumenlab/estilos.css").toExternalForm());
            Stage dialogo = new Stage();
            dialogo.setTitle(editar == null ? "Nueva orden" : "Editar " + editar.getCodigo());
            dialogo.initModality(Modality.APPLICATION_MODAL);
            dialogo.initOwner(tabla.getScene().getWindow());
            dialogo.setScene(scene);
            FormularioController controlador = loader.getController();
            controlador.configurar(repo, editar, dialogo);
            dialogo.showAndWait();
            if (controlador.seGuardo()) cargarDatos();
        } catch (IOException ex) {
            mostrarError("No se pudo abrir el formulario: " + ex.getMessage());
        }
    }

    private void mostrarError(String texto) {
        new Alert(Alert.AlertType.ERROR, texto == null ? "Ocurrió un error." : texto, ButtonType.OK).showAndWait();
    }
}
