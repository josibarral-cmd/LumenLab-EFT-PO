package cl.duoc.lumenlab.controlador;

import cl.duoc.lumenlab.modelo.EstadoOrden;
import cl.duoc.lumenlab.modelo.Orden;
import cl.duoc.lumenlab.modelo.Orden3D;
import cl.duoc.lumenlab.modelo.OrdenLaser;
import cl.duoc.lumenlab.modelo.Organizacion;
import cl.duoc.lumenlab.modelo.ValidacionException;
import cl.duoc.lumenlab.repositorio.OrdenRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioController {
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private ComboBox<String> cboTipo;
    @FXML private ComboBox<EstadoOrden> cboEstado;
    @FXML private ComboBox<Organizacion> cboOrganizacion;
    @FXML private CheckBox chkNuevaOrganizacion;
    @FXML private VBox panelNuevaOrganizacion;
    @FXML private TextField txtNombreOrganizacion;
    @FXML private TextField txtContacto;
    @FXML private VBox panel3D;
    @FXML private VBox panelLaser;
    @FXML private TextField txtGramos;
    @FXML private TextField txtHoras;
    @FXML private TextField txtCentimetros;
    @FXML private TextField txtEspesor;

    private OrdenRepository repo;
    private Orden ordenEditar;
    private Stage ventana;
    private boolean guardado;

    @FXML
    private void initialize() {
        cboTipo.getItems().addAll("Impresión 3D", "Corte láser");
        cboTipo.valueProperty().addListener((o, a, n) -> cambiarTipo());
        chkNuevaOrganizacion.selectedProperty().addListener((o, a, n) -> cambiarOrganizacion());
        cambiarTipo();
        cambiarOrganizacion();
    }

    public void configurar(OrdenRepository repo, Orden editar, Stage ventana) {
        this.repo = repo;
        this.ordenEditar = editar;
        this.ventana = ventana;
        cboOrganizacion.getItems().setAll(repo.listarOrganizaciones());
        if (editar == null) {
            cboTipo.setValue("Impresión 3D");
            cboEstado.getItems().setAll(EstadoOrden.RECIBIDA);
            cboEstado.setValue(EstadoOrden.RECIBIDA);
            cboEstado.setDisable(true);
        } else {
            txtCodigo.setText(editar.getCodigo());
            txtCodigo.setDisable(true); // Identificador único e inmutable.
            txtDescripcion.setText(editar.getDescripcion());
            cboTipo.setValue(editar.getTipo());
            cboTipo.setDisable(true);
            cboOrganizacion.setValue(buscarOrganizacion(editar.getOrganizacion().getId()));
            cboEstado.getItems().add(editar.getEstado());
            if (editar.getEstado() != EstadoOrden.FINALIZADA) {
                cboEstado.getItems().add(editar.getEstado().siguiente());
            }
            cboEstado.setValue(editar.getEstado());
            if (editar instanceof Orden3D o) {
                txtGramos.setText(String.valueOf(o.getGramos()));
                txtHoras.setText(String.valueOf(o.getHoras()));
            } else if (editar instanceof OrdenLaser o) {
                txtCentimetros.setText(String.valueOf(o.getCentimetros()));
                txtEspesor.setText(String.valueOf(o.getEspesor()));
            }
        }
        cambiarTipo();
    }

    private Organizacion buscarOrganizacion(int id) {
        for (Organizacion o : cboOrganizacion.getItems()) {
            if (o.getId() == id) return o;
        }
        return null;
    }

    private void cambiarTipo() {
        boolean es3D = "Impresión 3D".equals(cboTipo.getValue());
        panel3D.setVisible(es3D);
        panel3D.setManaged(es3D);
        panelLaser.setVisible(!es3D);
        panelLaser.setManaged(!es3D);
    }

    private void cambiarOrganizacion() {
        boolean nueva = chkNuevaOrganizacion.isSelected();
        cboOrganizacion.setDisable(nueva);
        panelNuevaOrganizacion.setVisible(nueva);
        panelNuevaOrganizacion.setManaged(nueva);
    }

    @FXML
    private void guardar() {
        try {
            if (cboTipo.getValue() == null) throw new ValidacionException("Selecciona el tipo de trabajo.");
            if (txtDescripcion.getText() == null || txtDescripcion.getText().isBlank()) {
                throw new ValidacionException("Debes escribir la descripción.");
            }
            // Validación previa con organización temporal: evita guardar org si los campos son inválidos.
            Organizacion org = chkNuevaOrganizacion.isSelected()
                ? new Organizacion(0, txtNombreOrganizacion.getText(), txtContacto.getText())
                : cboOrganizacion.getValue();
            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
            EstadoOrden estado = cboEstado.getValue();
            Orden candidata = crearOrden(codigo, org, estado);
            if (ordenEditar == null && repo.existe(codigo)) {
                throw new ValidacionException("Ya existe una orden con ese código.");
            }
            if (chkNuevaOrganizacion.isSelected()) {
                org = repo.nuevaOrganizacion(org.getNombre(), org.getContacto());
                candidata = crearOrden(codigo, org, estado);
            }
            if (ordenEditar == null) repo.registrar(candidata);
            else repo.actualizar(candidata);
            guardado = true;
            ventana.close();
        } catch (NumberFormatException ex) {
            error("Revisa los números: escribe valores válidos sin letras.");
        } catch (RuntimeException ex) {
            error(ex.getMessage());
        }
    }

    private Orden crearOrden(String codigo, Organizacion org, EstadoOrden estado) {
        String descripcion = txtDescripcion.getText();
        if ("Impresión 3D".equals(cboTipo.getValue())) {
            return new Orden3D(codigo, org, descripcion, estado,
                               leerDecimal(txtGramos.getText()), Integer.parseInt(txtHoras.getText().trim()));
        }
        return new OrdenLaser(codigo, org, descripcion, estado,
                              leerDecimal(txtCentimetros.getText()), leerDecimal(txtEspesor.getText()));
    }

    private double leerDecimal(String texto) {
        if (texto == null) throw new NumberFormatException("Número vacío");
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    @FXML private void cancelar() { ventana.close(); }
    public boolean seGuardo() { return guardado; }

    private void error(String texto) {
        new Alert(Alert.AlertType.ERROR,
                  texto == null ? "No se pudo guardar; revisa los datos o MySQL." : texto,
                  ButtonType.OK).showAndWait();
    }
}
