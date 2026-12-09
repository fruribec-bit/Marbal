package cl.duoc.casomarbal.model;

import java.util.List;

public class AreaDesempeno {
    public static final List<String> AREAS_VALIDAS = List.of(
            "Proyectos viales",
            "Mantención semafórica",
            "Operaciones y terreno",
            "Ingeniería y desarrollo"
    );

    private String codigoArea;
    private String nombreArea;
    private String jefeACargo;
    private int presupuestoMensual;

    public AreaDesempeno() {
    }

    public AreaDesempeno(String codigoArea, String nombreArea, String jefeACargo, int presupuestoMensual) {
        setCodigoArea(codigoArea);
        setNombreArea(nombreArea);
        setJefeACargo(jefeACargo);
        setPresupuestoMensual(presupuestoMensual);
    }

    public String getCodigoArea() {
        return codigoArea;
    }

    public void setCodigoArea(String codigoArea) {
        if (codigoArea == null || codigoArea.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de área es obligatorio.");
        }
        this.codigoArea = codigoArea.trim().toUpperCase();
    }

    public String getNombreArea() {
        return nombreArea;
    }

    public void setNombreArea(String nombreArea) {
        if (nombreArea == null || !AREAS_VALIDAS.contains(nombreArea)) {
            throw new IllegalArgumentException("El nombre de área no es válido.");
        }
        this.nombreArea = nombreArea;
    }

    public String getJefeACargo() {
        return jefeACargo;
    }

    public void setJefeACargo(String jefeACargo) {
        if (jefeACargo == null || jefeACargo.trim().isEmpty()) {
            throw new IllegalArgumentException("El jefe a cargo es obligatorio.");
        }
        this.jefeACargo = jefeACargo.trim();
    }

    public int getPresupuestoMensual() {
        return presupuestoMensual;
    }

    public void setPresupuestoMensual(int presupuestoMensual) {
        if (presupuestoMensual <= 0) {
            throw new IllegalArgumentException("El presupuesto mensual debe ser mayor a cero.");
        }
        this.presupuestoMensual = presupuestoMensual;
    }

    @Override
    public String toString() {
        return codigoArea + " - " + nombreArea;
    }
}


