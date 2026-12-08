package cl.duoc.casomarbal.controller;

import cl.duoc.casomarbal.model.AreaDesempeno;
import cl.duoc.casomarbal.model.Empleado;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.List;
import java.util.Locale;

/**
 * Controlador de la ventana secundaria que recibe datos desde MainController (IE 2.6.1).
 */
public class AreaController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TableView<AreaDesempeno> tablaAreas;
    @FXML private TableColumn<AreaDesempeno, String> colCodigo;
    @FXML private TableColumn<AreaDesempeno, String> colNombreArea;
    @FXML private TableColumn<AreaDesempeno, String> colJefe;
    @FXML private TableColumn<AreaDesempeno, String> colPresupuesto;
    @FXML private TableColumn<AreaDesempeno, String> colDotacion;

    private List<Empleado> empleadosActuales = List.of();

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoArea()));
        colNombreArea.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreArea()));
        colJefe.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJefeACargo()));
        colPresupuesto.setCellValueFactory(c ->
                new SimpleStringProperty(String.format(LOCALE_CL, "$%,d", c.getValue().getPresupuestoMensual())));
        colDotacion.setCellValueFactory(c -> {
            long asignados = empleadosActuales.stream()
                    .filter(e -> e.getAreaDesempeno().getCodigoArea().equals(c.getValue().getCodigoArea()))
                    .count();
            return new SimpleStringProperty(asignados + " / 8");
        });
    }

    public void cargarDatos(List<AreaDesempeno> areas, List<Empleado> empleados) {
        this.empleadosActuales = empleados;
        tablaAreas.setItems(FXCollections.observableArrayList(areas));
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) tablaAreas.getScene().getWindow();
        stage.close();
    }
}
