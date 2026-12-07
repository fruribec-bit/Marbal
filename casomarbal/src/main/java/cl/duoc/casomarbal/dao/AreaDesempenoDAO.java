package cl.duoc.casomarbal.dao;

import cl.duoc.casomarbal.model.AreaDesempeno;
import java.util.List;


public interface AreaDesempenoDAO {
    List<AreaDesempeno> obtenerTodas() throws PersistenciaException;
}

