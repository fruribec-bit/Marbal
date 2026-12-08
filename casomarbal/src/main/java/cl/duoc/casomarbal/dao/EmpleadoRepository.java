package cl.duoc.casomarbal.dao;

import cl.duoc.casomarbal.model.AreaDesempeno;
import cl.duoc.casomarbal.model.Empleado;
import cl.duoc.casomarbal.model.Profesional;
import cl.duoc.casomarbal.model.Tecnico;

import java.util.ArrayList;
import java.util.List;

public class EmpleadoRepository {

    private final EmpleadoDAO empleadoDAO;
    private final AreaDesempenoDAO areaDAO;
    private final List<Empleado> empleadosCache;

    public EmpleadoRepository(EmpleadoDAO empleadoDAO, AreaDesempenoDAO areaDAO) {
        this.empleadoDAO = empleadoDAO;
        this.areaDAO = areaDAO;
        this.empleadosCache = new ArrayList<>();
    }

    public List<AreaDesempeno> listarAreas() throws PersistenciaException {
        return areaDAO.obtenerTodas();
    }

    public List<Empleado> listarEmpleados() throws PersistenciaException {
        empleadosCache.clear();
        empleadosCache.addAll(empleadoDAO.obtenerTodos());
        return new ArrayList<>(empleadosCache);
    }

    public void registrarEmpleado(Empleado nuevo) throws PersistenciaException {
        listarEmpleados();
        validarReglasNegocio(nuevo, false);
        empleadoDAO.insertar(nuevo);
        empleadosCache.add(nuevo);
    }

    public void modificarEmpleado(Empleado editado) throws PersistenciaException {
        listarEmpleados();
        validarReglasNegocio(editado, true);
        empleadoDAO.actualizar(editado);
    }

    public void eliminarEmpleado(int id) throws PersistenciaException {
        empleadoDAO.eliminar(id);
        empleadosCache.removeIf(e -> e.getId() == id);
    }

    private void validarReglasNegocio(Empleado candidato, boolean esEdicion) throws PersistenciaException {
        long conteoArea = 0;
        long tecnicosActivos = 0;
        long profesionalesActivos = 0;

        for (Empleado existente : empleadosCache) {
            if (esEdicion && existente.getId() == candidato.getId()) {
                continue;
            }
            if (existente.getRut().equalsIgnoreCase(candidato.getRut())) {
                throw new PersistenciaException("Ya existe un empleado registrado con el RUT " + candidato.getRut() + ".");
            }
            if (existente.getAreaDesempeno().getCodigoArea().equals(candidato.getAreaDesempeno().getCodigoArea())) {
                conteoArea++;
            }
            if (!"Desvinculado".equalsIgnoreCase(existente.getEstado())) {
                if (existente instanceof Tecnico) {
                    tecnicosActivos++;
                } else if (existente instanceof Profesional) {
                    profesionalesActivos++;
                }
            }
        }

        if (conteoArea >= 8) {
            throw new PersistenciaException("El área '" + candidato.getAreaDesempeno().getNombreArea()
                    + "' ya alcanzó el máximo permitido de 8 empleados (R2).");
        }
        if (!"Desvinculado".equalsIgnoreCase(candidato.getEstado())) {
            if (candidato instanceof Tecnico && tecnicosActivos >= 15) {
                throw new PersistenciaException("Se alcanzó el límite máximo de 15 Técnicos no desvinculados (R3).");
            }
            if (candidato instanceof Profesional && profesionalesActivos >= 10) {
                throw new PersistenciaException("Se alcanzó el límite máximo de 10 Profesionales no desvinculados (R3).");
            }
        }
    }
}
