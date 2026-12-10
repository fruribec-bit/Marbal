package cl.duoc.casomarbal.model;

import java.util.List;


    public class Tecnico extends Empleado {

        public static final String TIPO = "Técnico";
        public static final List<String> NIVELES_VALIDOS = List.of("Nivel Medio", "Nivel Superior");

        private String institucionEstudio;
        private String nivelTecnico;

        // Constructor sin ID (para creación desde interfaz)
        public Tecnico(String rut, String nombreCompleto, String especialidad, String rol,
                       String titulo, int anioEgreso, boolean enPractica, int sueldoBase,
                       String estado, AreaDesempeno areaDesempeno,
                       String institucionEstudio, String nivelTecnico) {
            super(rut, nombreCompleto, especialidad, rol, titulo, anioEgreso, enPractica, sueldoBase, estado, areaDesempeno);
            setInstitucionEstudio(institucionEstudio);
            setNivelTecnico(nivelTecnico);
        }

        // Constructor con ID (para lectura desde MySQL)
        public Tecnico(int id, String rut, String nombreCompleto, String especialidad, String rol,
                       String titulo, int anioEgreso, boolean enPractica, int sueldoBase,
                       String estado, AreaDesempeno areaDesempeno,
                       String institucionEstudio, String nivelTecnico) {
            super(id, rut, nombreCompleto, especialidad, rol, titulo, anioEgreso, enPractica, sueldoBase, estado, areaDesempeno);
            setInstitucionEstudio(institucionEstudio);
            setNivelTecnico(nivelTecnico);
        }

        public String getInstitucionEstudio() {
            return institucionEstudio;
        }

        public void setInstitucionEstudio(String institucionEstudio) {
            if (institucionEstudio == null || institucionEstudio.trim().isEmpty()) {
                throw new IllegalArgumentException("La institución de estudio es obligatoria para un Técnico.");
            }
            this.institucionEstudio = institucionEstudio.trim();
        }

        public String getNivelTecnico() {
            return nivelTecnico;
        }

        public void setNivelTecnico(String nivelTecnico) {
            if (nivelTecnico == null || !NIVELES_VALIDOS.contains(nivelTecnico)) {
                throw new IllegalArgumentException("El nivel técnico debe ser Nivel Medio o Nivel Superior.");
            }
            this.nivelTecnico = nivelTecnico;
        }

        @Override
        public String getTipo() {
            return TIPO;
        }

        @Override
        public int calcularBonoEstudio() {
            if (isEnPractica()) {
                return 40000;
            }
            return "Nivel Superior".equals(nivelTecnico) ? 150000 : 80000;
        }

        @Override
        public int calcularSueldoLiquido() {
            return getSueldoBase() + calcularBonoEstudio();
        }
    }


