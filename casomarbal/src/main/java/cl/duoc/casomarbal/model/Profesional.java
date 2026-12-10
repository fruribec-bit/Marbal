package cl.duoc.casomarbal.model;

import java.util.List;

public class Profesional extends Empleado {

    public static final String TIPO = "Profesional";
    public static final List<String> GRADOS_VALIDOS = List.of("Ingeniero Civil", "Profesional");

    private String gradoProfesional;
    private int aniosExperiencia;

    // Constructor sin ID
    public Profesional(String rut, String nombreCompleto, String especialidad, String rol,
                       String titulo, int anioEgreso, boolean enPractica, int sueldoBase,
                       String estado, AreaDesempeno areaDesempeno,
                       String gradoProfesional, int aniosExperiencia) {
        super(rut, nombreCompleto, especialidad, rol, titulo, anioEgreso, enPractica, sueldoBase, estado, areaDesempeno);
        setGradoProfesional(gradoProfesional);
        setAniosExperiencia(aniosExperiencia);
    }

    // Constructor con ID
    public Profesional(int id, String rut, String nombreCompleto, String especialidad, String rol,
                       String titulo, int anioEgreso, boolean enPractica, int sueldoBase,
                       String estado, AreaDesempeno areaDesempeno,
                       String gradoProfesional, int aniosExperiencia) {
        super(id, rut, nombreCompleto, especialidad, rol, titulo, anioEgreso, enPractica, sueldoBase, estado, areaDesempeno);
        setGradoProfesional(gradoProfesional);
        setAniosExperiencia(aniosExperiencia);
    }

    public String getGradoProfesional() {
        return gradoProfesional;
    }

    public void setGradoProfesional(String gradoProfesional) {
        if (gradoProfesional == null || !GRADOS_VALIDOS.contains(gradoProfesional)) {
            throw new IllegalArgumentException("El grado profesional debe ser Ingeniero Civil o Profesional.");
        }
        this.gradoProfesional = gradoProfesional;
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        if (aniosExperiencia < 0 || aniosExperiencia > 40) {
            throw new IllegalArgumentException("Los años de experiencia deben estar entre 0 y 40.");
        }
        this.aniosExperiencia = aniosExperiencia;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularBonoEstudio() {
        int bonoGrado = "Ingeniero Civil".equals(gradoProfesional) ? 400000 : 250000;
        return bonoGrado + (aniosExperiencia * 10000);
    }

    @Override
    public int calcularSueldoLiquido() {
        return getSueldoBase() + calcularBonoEstudio();
    }
}