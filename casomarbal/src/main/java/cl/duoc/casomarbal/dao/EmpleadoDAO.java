package cl.duoc.casomarbal.dao;

import cl.duoc.casomarbal.model.Empleado;
import java.util.List;

public interface EmpleadoDAO {
    List<Empleado> obtenerTodos() throws PersistenciaException;
    void insertar(Empleado empleado) throws PersistenciaException;
    void actualizar(Empleado empleado) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}
