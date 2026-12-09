package cl.duoc.casomarbal.model;

import java.time.Year;
import java.util.List;
public abstract class Empleado implements Bonificable {

    public static final List<String> ESPECIALIDADES_VALIDAS = List.of(
            "Telecomunicaciones", "Informática", "Mecánica", "Electricidad"
    );
    public static final List<String> ROLES_VALIDOS = List.of(
            "Instalación", "Configuración", "Armado"
    );
    public static final List<String> ESTADOS_VALIDOS = List.of(
            "Registrado", "Activo en proyecto", "Con licencia o permiso", "Desvinculado"
    );

    private int id;
    private String rut;
    private String nombreCompleto;
    private String especialidad;
    private String rol;
    private String titulo;
    private int anioEgreso;
    private boolean enPractica;
    private int sueldoBase;
    private String estado;
    private AreaDesempeno areaDesempeno;

    protected Empleado(String rut, String nombreCompleto, String especialidad, String rol,
                       String titulo, int anioEgreso, boolean enPractica, int sueldoBase,
                       String estado, AreaDesempeno areaDesempeno) {
        this(0, rut, nombreCompleto, especialidad, rol, titulo, anioEgreso, enPractica, sueldoBase, estado, areaDesempeno);
    }


    protected Empleado(int id, String rut, String nombreCompleto, String especialidad, String rol,
                       String titulo, int anioEgreso, boolean enPractica, int sueldoBase,
                       String estado, AreaDesempeno areaDesempeno) {
        this.id = id;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setEspecialidad(especialidad);
        setRol(rol);
        setTitulo(titulo);
        setAnioEgreso(anioEgreso);
        setEnPractica(enPractica);
        setSueldoBase(sueldoBase);
        setEstado(estado);
        setAreaDesempeno(areaDesempeno);
    }

    public abstract String getTipo();
    public abstract int calcularSueldoLiquido();


    public int calcularSueldoLiquido(int asignacionEspecial) {
        if (asignacionEspecial < 0) {
            throw new IllegalArgumentException("La asignación especial no puede ser negativa.");
        }
        return calcularSueldoLiquido() + asignacionEspecial;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().toUpperCase().matches("^[0-9]{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("El RUT debe tener formato 18456789-2 o 9876543-K.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null || !ESPECIALIDADES_VALIDAS.contains(especialidad)) {
            throw new IllegalArgumentException("Especialidad inválida. Seleccione una opción permitida.");
        }
        this.especialidad = especialidad;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        if (rol == null || !ROLES_VALIDOS.contains(rol)) {
            throw new IllegalArgumentException("Rol inválido. Seleccione Instalación, Configuración o Armado.");
        }
        this.rol = rol;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnioEgreso() {
        return anioEgreso;
    }

    public void setAnioEgreso(int anioEgreso) {
        int anioActual = Year.now().getValue();
        if (anioEgreso < 1980 || anioEgreso > anioActual) {
            throw new IllegalArgumentException("El año de egreso debe estar entre 1980 y " + anioActual + ".");
        }
        this.anioEgreso = anioEgreso;
    }

    public boolean isEnPractica() {
        return enPractica;
    }

    public void setEnPractica(boolean enPractica) {
        this.enPractica = enPractica;
    }

    public int getSueldoBase() {
        return sueldoBase;
    }

    public void setSueldoBase(int sueldoBase) {
        if (sueldoBase < 500000 || sueldoBase > 3000000) {
            throw new IllegalArgumentException("El sueldo base debe estar entre $500.000 y $3.000.000.");
        }
        this.sueldoBase = sueldoBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("Estado laboral inválido.");
        }
        this.estado = estado;
    }

    public AreaDesempeno getAreaDesempeno() {
        return areaDesempeno;
    }

    public void setAreaDesempeno(AreaDesempeno areaDesempeno) {
        if (areaDesempeno == null) {
            throw new IllegalArgumentException("Debe asignar un área de desempeño al empleado.");
        }
        this.areaDesempeno = areaDesempeno;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto + " (" + getTipo() + ")";
    }
}

