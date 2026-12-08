package cl.duoc.casomarbal.dao;

import cl.duoc.casomarbal.conexion.ConexionBD;
import cl.duoc.casomarbal.model.AreaDesempeno;
import cl.duoc.casomarbal.model.Empleado;
import cl.duoc.casomarbal.model.Profesional;
import cl.duoc.casomarbal.model.Tecnico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoMySQLDAO implements EmpleadoDAO {

    @Override
    public List<Empleado> obtenerTodos() throws PersistenciaException {
        List<Empleado> lista = new ArrayList<>();
        String sql = """
                SELECT e.id, e.rut, e.nombre_completo, e.especialidad, e.rol, e.titulo,
                       e.anio_egreso, e.en_practica, e.sueldo_base, e.estado, e.tipo,
                       a.codigo_area, a.nombre_area, a.jefe_a_cargo, a.presupuesto_mensual,
                       t.institucion_estudio, t.nivel_tecnico,
                       p.grado_profesional, p.anios_experiencia
                FROM empleado e
                INNER JOIN area_desempeno a ON e.codigo_area = a.codigo_area
                LEFT JOIN tecnico t ON e.id = t.id
                LEFT JOIN profesional p ON e.id = p.id
                ORDER BY e.id ASC
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                AreaDesempeno area = new AreaDesempeno(
                        rs.getString("codigo_area"),
                        rs.getString("nombre_area"),
                        rs.getString("jefe_a_cargo"),
                        rs.getInt("presupuesto_mensual")
                );

                int id = rs.getInt("id");
                String rut = rs.getString("rut");
                String nombre = rs.getString("nombre_completo");
                String especialidad = rs.getString("especialidad");
                String rol = rs.getString("rol");
                String titulo = rs.getString("titulo");
                int anioEgreso = rs.getInt("anio_egreso");
                boolean enPractica = rs.getBoolean("en_practica");
                int sueldoBase = rs.getInt("sueldo_base");
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo");

                if (Tecnico.TIPO.equalsIgnoreCase(tipo)) {
                    lista.add(new Tecnico(
                            id, rut, nombre, especialidad, rol, titulo, anioEgreso,
                            enPractica, sueldoBase, estado, area,
                            rs.getString("institucion_estudio"),
                            rs.getString("nivel_tecnico")
                    ));
                } else {
                    lista.add(new Profesional(
                            id, rut, nombre, especialidad, rol, titulo, anioEgreso,
                            enPractica, sueldoBase, estado, area,
                            rs.getString("grado_profesional"),
                            rs.getInt("anios_experiencia")
                    ));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar los empleados en MySQL.", e);
        }
    }

    @Override
    public void insertar(Empleado empleado) throws PersistenciaException {
        String sqlBase = """
                INSERT INTO empleado (rut, nombre_completo, especialidad, rol, titulo,
                                      anio_egreso, en_practica, sueldo_base, estado, tipo, codigo_area)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlTecnico = "INSERT INTO tecnico (id, institucion_estudio, nivel_tecnico) VALUES (?, ?, ?)";
        String sqlProfesional = "INSERT INTO profesional (id, grado_profesional, anios_experiencia) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psBase = conn.prepareStatement(sqlBase, Statement.RETURN_GENERATED_KEYS)) {
                psBase.setString(1, empleado.getRut());
                psBase.setString(2, empleado.getNombreCompleto());
                psBase.setString(3, empleado.getEspecialidad());
                psBase.setString(4, empleado.getRol());
                psBase.setString(5, empleado.getTitulo());
                psBase.setInt(6, empleado.getAnioEgreso());
                psBase.setBoolean(7, empleado.isEnPractica());
                psBase.setInt(8, empleado.getSueldoBase());
                psBase.setString(9, empleado.getEstado());
                psBase.setString(10, empleado.getTipo());
                psBase.setString(11, empleado.getAreaDesempeno().getCodigoArea());

                int filas = psBase.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se insertó el registro base del empleado.");
                }

                try (ResultSet keys = psBase.getGeneratedKeys()) {
                    if (keys.next()) {
                        empleado.setId(keys.getInt(1));
                    } else {
                        throw new SQLException("No se obtuvo el ID autogenerado por MySQL.");
                    }
                }
            }

            if (empleado instanceof Tecnico t) {
                try (PreparedStatement psTec = conn.prepareStatement(sqlTecnico)) {
                    psTec.setInt(1, t.getId());
                    psTec.setString(2, t.getInstitucionEstudio());
                    psTec.setString(3, t.getNivelTecnico());
                    if (psTec.executeUpdate() == 0) {
                        throw new SQLException("No se insertó el detalle en la tabla tecnico.");
                    }
                }
            } else if (empleado instanceof Profesional p) {
                try (PreparedStatement psProf = conn.prepareStatement(sqlProfesional)) {
                    psProf.setInt(1, p.getId());
                    psProf.setString(2, p.getGradoProfesional());
                    psProf.setInt(3, p.getAniosExperiencia());
                    if (psProf.executeUpdate() == 0) {
                        throw new SQLException("No se insertó el detalle en la tabla profesional.");
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new PersistenciaException("Error al registrar el empleado en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Empleado empleado) throws PersistenciaException {
        String sqlBase = """
                UPDATE empleado
                SET rut = ?, nombre_completo = ?, especialidad = ?, rol = ?, titulo = ?,
                    anio_egreso = ?, en_practica = ?, sueldo_base = ?, estado = ?, codigo_area = ?
                WHERE id = ?
                """;
        String sqlTecnico = "UPDATE tecnico SET institucion_estudio = ?, nivel_tecnico = ? WHERE id = ?";
        String sqlProfesional = "UPDATE profesional SET grado_profesional = ?, anios_experiencia = ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psBase = conn.prepareStatement(sqlBase)) {
                psBase.setString(1, empleado.getRut());
                psBase.setString(2, empleado.getNombreCompleto());
                psBase.setString(3, empleado.getEspecialidad());
                psBase.setString(4, empleado.getRol());
                psBase.setString(5, empleado.getTitulo());
                psBase.setInt(6, empleado.getAnioEgreso());
                psBase.setBoolean(7, empleado.isEnPractica());
                psBase.setInt(8, empleado.getSueldoBase());
                psBase.setString(9, empleado.getEstado());
                psBase.setString(10, empleado.getAreaDesempeno().getCodigoArea());
                psBase.setInt(11, empleado.getId());

                int filas = psBase.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se encontró el empleado con ID " + empleado.getId() + " para actualizar.");
                }
            }

            if (empleado instanceof Tecnico t) {
                try (PreparedStatement psTec = conn.prepareStatement(sqlTecnico)) {
                    psTec.setString(1, t.getInstitucionEstudio());
                    psTec.setString(2, t.getNivelTecnico());
                    psTec.setInt(3, t.getId());
                    if (psTec.executeUpdate() == 0) {
                        throw new SQLException("No se actualizó el detalle en la tabla tecnico.");
                    }
                }
            } else if (empleado instanceof Profesional p) {
                try (PreparedStatement psProf = conn.prepareStatement(sqlProfesional)) {
                    psProf.setString(1, p.getGradoProfesional());
                    psProf.setInt(2, p.getAniosExperiencia());
                    psProf.setInt(3, p.getId());
                    if (psProf.executeUpdate() == 0) {
                        throw new SQLException("No se actualizó el detalle en la tabla profesional.");
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new PersistenciaException("Error al actualizar el empleado en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM empleado WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el empleado seleccionado para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el empleado en MySQL.", e);
        }
    }
}

