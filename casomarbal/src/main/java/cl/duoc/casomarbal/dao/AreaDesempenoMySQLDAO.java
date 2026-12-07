package cl.duoc.casomarbal.dao;

import cl.duoc.casomarbal.conexion.ConexionBD;
import cl.duoc.casomarbal.model.AreaDesempeno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class AreaDesempenoMySQLDAO implements AreaDesempenoDAO {

    @Override
    public List<AreaDesempeno> obtenerTodas() throws PersistenciaException {
        List<AreaDesempeno> areas = new ArrayList<>();
        String sql = "SELECT codigo_area, nombre_area, jefe_a_cargo, presupuesto_mensual FROM area_desempeno ORDER BY codigo_area";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                areas.add(new AreaDesempeno(
                        rs.getString("codigo_area"),
                        rs.getString("nombre_area"),
                        rs.getString("jefe_a_cargo"),
                        rs.getInt("presupuesto_mensual")
                ));
            }
            return areas;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar las áreas de desempeño desde MySQL.", e);
        }
    }
}
