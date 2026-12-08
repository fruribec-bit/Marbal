package cl.duoc.casomarbal.controller;

import cl.duoc.casomarbal.dao.*;
import cl.duoc.casomarbal.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Controlador principal MVC.
 * Interactúa exclusivamente con EmpleadoRepository (IE 2.7.1) y nunca contiene sentencias SQL.
 */
public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final EmpleadoRepository repository = new EmpleadoRepository(
            new EmpleadoMySQLDAO(), new AreaDesempenoMySQLDAO());

    private final ObservableList<Empleado> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Empleado> listaFiltrada;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbEspecialidad;
    @FXML private ComboBox<String> cbRol;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnioEgreso;
    @FXML private CheckBox chkPractica;
    @FXML private TextField txtSueldoBase;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<AreaDesempeno> cbArea;

    @FXML private TextField txtInstitucion;
    @FXML private ComboBox<String> cbNivelTecnico;
    @FXML private ComboBox<String> cbGradoProfesional;
    @FXML private TextField txtAniosExperiencia;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Empleado> tabla;
    @FXML private TableColumn<Empleado, String> colRut;
    @FXML private TableColumn<Empleado, String> colTipo;
    @FXML private TableColumn<Empleado, String> colNombre;
    @FXML private TableColumn<Empleado, String> colArea;
    @FXML private TableColumn<Empleado, String> colEstado;
    @FXML private TableColumn<Empleado, String> colSueldoLiquido;

    @FXML private Label lblMensaje;

    private Empleado empleadoEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Tecnico.TIPO, Profesional.TIPO));
        cbEspecialidad.setItems(FXCollections.observableArrayList(Empleado.ESPECIALIDADES_VALIDAS));
        cbRol.setItems(FXCollections.observableArrayList(Empleado.ROLES_VALIDOS));
        cbEstado.setItems(FXCollections.observableArrayList(Empleado.ESTADOS_VALIDOS));
        cbNivelTecnico.setItems(FXCollections.observableArrayList(Tecnico.NIVELES_VALIDOS));
        cbGradoProfesional.setItems(FXCollections.observableArrayList(Profesional.GRADOS_VALIDOS));

        cbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colArea.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAreaDesempeno().getNombreArea()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colSueldoLiquido.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularSueldoLiquido())));

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltro(nuevo));
        tabla.setItems(listaFiltrada);
        tabla.setPlaceholder(new Label("No hay empleados registrados en Marbal."));

        cargarAreas();
        limpiarFormulario();
        cargarTabla();
    }

    private void aplicarFiltro(String textoFiltro) {
        String filtro = (textoFiltro == null) ? "" : textoFiltro.trim().toLowerCase();
        listaFiltrada.setPredicate(emp -> {
            if (filtro.isEmpty()) {
                return true;
            }
            return emp.getRut().toLowerCase().contains(filtro)
                    || emp.getNombreCompleto().toLowerCase().contains(filtro)
                    || emp.getTipo().toLowerCase().contains(filtro)
                    || emp.getEstado().toLowerCase().contains(filtro)
                    || emp.getAreaDesempeno().getNombreArea().toLowerCase().contains(filtro);
        });
    }

    @FXML
    private void onRegistrar() {
        Empleado empleado;
        try {
            empleado = crearEmpleadoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (empleadoEnEdicion == null) {
                repository.registrarEmpleado(empleado);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Empleado " + empleado.getNombreCompleto() + " registrado correctamente.");
            } else {
                empleado.setId(empleadoEnEdicion.getId());
                repository.modificarEmpleado(empleado);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Empleado " + empleado.getNombreCompleto() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Empleado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un empleado de la tabla para editar.");
            return;
        }

        empleadoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtRut.setText(seleccionado.getRut());
        txtNombre.setText(seleccionado.getNombreCompleto());
        cbEspecialidad.setValue(seleccionado.getEspecialidad());
        cbRol.setValue(seleccionado.getRol());
        txtTitulo.setText(seleccionado.getTitulo());
        txtAnioEgreso.setText(String.valueOf(seleccionado.getAnioEgreso()));
        chkPractica.setSelected(seleccionado.isEnPractica());
        txtSueldoBase.setText(String.valueOf(seleccionado.getSueldoBase()));
        cbEstado.setValue(seleccionado.getEstado());

        for (AreaDesempeno area : cbArea.getItems()) {
            if (area.getCodigoArea().equals(seleccionado.getAreaDesempeno().getCodigoArea())) {
                cbArea.setValue(area);
                break;
            }
        }

        if (seleccionado instanceof Tecnico t) {
            txtInstitucion.setText(t.getInstitucionEstudio());
            cbNivelTecnico.setValue(t.getNivelTecnico());
        } else if (seleccionado instanceof Profesional p) {
            cbGradoProfesional.setValue(p.getGradoProfesional());
            txtAniosExperiencia.setText(String.valueOf(p.getAniosExperiencia()));
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando a " + seleccionado.getNombreCompleto() + ". Modifique los datos y guarde.");
    }

    @FXML
    private void onEliminar() {
        Empleado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un empleado de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarEmpleado(seleccionado.getId());
            if (empleadoEnEdicion != null && empleadoEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Empleado " + seleccionado.getNombreCompleto() + " eliminado del sistema.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onAbrirVistaAreas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/casomarbal/view/secundaria-view.fxml"));
            Scene scene = new Scene(loader.load());

            AreaController areaController = loader.getController();
            areaController.cargarDatos(cbArea.getItems(), List.copyOf(listaMaestra));

            Stage modal = new Stage();
            modal.setTitle("Resumen de Áreas de Desempeño — Marbal");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(scene);
            modal.showAndWait();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista secundaria de áreas: " + e.getMessage());
        }
    }

    private void cargarAreas() {
        try {
            cbArea.setItems(FXCollections.observableArrayList(repository.listarAreas()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            listaMaestra.setAll(repository.listarEmpleados());
        } catch (PersistenciaException e) {
            listaMaestra.clear();
            mostrarError(e.getMessage());
        }
    }

    private Empleado crearEmpleadoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de empleado (Técnico o Profesional).");
        }

        int anioEgreso = leerEntero(txtAnioEgreso.getText(), "El año de egreso debe ser un número entero.");
        int sueldoBase = leerEntero(txtSueldoBase.getText(), "El sueldo base debe ser un número entero.");

        if (Tecnico.TIPO.equals(tipo)) {
            return new Tecnico(
                    txtRut.getText(), txtNombre.getText(), cbEspecialidad.getValue(),
                    cbRol.getValue(), txtTitulo.getText(), anioEgreso,
                    chkPractica.isSelected(), sueldoBase, cbEstado.getValue(),
                    cbArea.getValue(), txtInstitucion.getText(), cbNivelTecnico.getValue()
            );
        } else {
            int aniosExp = leerEntero(txtAniosExperiencia.getText(), "Los años de experiencia deben ser un número entero.");
            return new Profesional(
                    txtRut.getText(), txtNombre.getText(), cbEspecialidad.getValue(),
                    cbRol.getValue(), txtTitulo.getText(), anioEgreso,
                    chkPractica.isSelected(), sueldoBase, cbEstado.getValue(),
                    cbArea.getValue(), cbGradoProfesional.getValue(), aniosExp
            );
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esTecnico = Tecnico.TIPO.equals(cbTipo.getValue());
        boolean esProfesional = Profesional.TIPO.equals(cbTipo.getValue());

        txtInstitucion.setDisable(!esTecnico);
        cbNivelTecnico.setDisable(!esTecnico);

        cbGradoProfesional.setDisable(!esProfesional);
        txtAniosExperiencia.setDisable(!esProfesional);
    }

    private void limpiarFormulario() {
        empleadoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtRut.clear();
        txtNombre.clear();
        cbEspecialidad.setValue(null);
        cbRol.setValue(null);
        txtTitulo.clear();
        txtAnioEgreso.clear();
        chkPractica.setSelected(false);
        txtSueldoBase.clear();
        cbEstado.setValue("Registrado");
        cbArea.setValue(null);

        txtInstitucion.clear();
        cbNivelTecnico.setValue(null);
        cbGradoProfesional.setValue(null);
        txtAniosExperiencia.clear();

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String formatearMonto(int monto) {
        return String.format(LOCALE_CL, "$%,d", monto);
    }

    private void mostrarExito(String msg) {
        mostrarMensaje(msg, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String msg) {
        mostrarMensaje(msg, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String msg) {
        mostrarMensaje(msg, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
