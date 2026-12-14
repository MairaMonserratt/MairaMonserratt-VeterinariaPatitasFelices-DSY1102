package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.NegocioException;
import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.model.*;
import cl.duoc.veterinaria.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AtencionDAOImpl implements AtencionDAO {

    @Override
    public void guardar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sql = """
            INSERT INTO atenciones
            (codigo, tipo_atencion, motivo, peso_kg, estado, rut_tutor, tamano_perro, requiere_antirrabica, tipo_pelaje, es_indoor, costo_total)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, atencion.getCodigo());
            ps.setString(2, atencion.getTipoAtencion());
            ps.setString(3, atencion.getMotivo());
            ps.setDouble(4, atencion.getPesoKg());
            ps.setString(5, atencion.getEstado().name());
            ps.setString(6, atencion.getTutor().getRut());

            if (atencion instanceof AtencionPerro perro) {
                ps.setString(7, perro.getTamano().name());
                ps.setBoolean(8, perro.isRequiereAntirrabica());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.BOOLEAN);
            } else if (atencion instanceof AtencionGato gato) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setString(9, gato.getTipoPelaje().name());
                ps.setBoolean(10, gato.isEsIndoor());
            }

            ps.setInt(11, atencion.calcularCostoTotal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar atención en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sql = """
            UPDATE atenciones SET
                tipo_atencion = ?, motivo = ?, peso_kg = ?, estado = ?, rut_tutor = ?,
                tamano_perro = ?, requiere_antirrabica = ?, tipo_pelaje = ?, es_indoor = ?, costo_total = ?
            WHERE codigo = ?
        """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, atencion.getTipoAtencion());
            ps.setString(2, atencion.getMotivo());
            ps.setDouble(3, atencion.getPesoKg());
            ps.setString(4, atencion.getEstado().name());
            ps.setString(5, atencion.getTutor().getRut());

            if (atencion instanceof AtencionPerro perro) {
                ps.setString(6, perro.getTamano().name());
                ps.setBoolean(7, perro.isRequiereAntirrabica());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
            } else if (atencion instanceof AtencionGato gato) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.BOOLEAN);
                ps.setString(8, gato.getTipoPelaje().name());
                ps.setBoolean(9, gato.isEsIndoor());
            }

            ps.setInt(10, atencion.calcularCostoTotal());
            ps.setString(11, atencion.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar atención: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM atenciones WHERE codigo = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar atención: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<AtencionVeterinaria> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = """
            SELECT a.*, t.nombre_completo, t.telefono
            FROM atenciones a
            INNER JOIN tutores t ON a.rut_tutor = t.rut
            WHERE a.codigo = ?
        """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearAtencion(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException | NegocioException e) {
            throw new PersistenciaException("Error al buscar atención por código: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AtencionVeterinaria> listarTodas() throws PersistenciaException {
        List<AtencionVeterinaria> lista = new ArrayList<>();
        String sql = """
            SELECT a.*, t.nombre_completo, t.telefono
            FROM atenciones a
            INNER JOIN tutores t ON a.rut_tutor = t.rut
            ORDER BY a.codigo ASC
        """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearAtencion(rs));
            }
            return lista;
        } catch (SQLException | NegocioException e) {
            throw new PersistenciaException("Error al listar atenciones: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorTutor(String rutTutor) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM atenciones WHERE rut_tutor = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutTutor.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar atenciones por tutor: " + e.getMessage(), e);
        }
    }

    private AtencionVeterinaria mapearAtencion(ResultSet rs) throws SQLException, NegocioException {
        Tutor tutor = new Tutor(
                rs.getString("rut_tutor"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_atencion");
        String motivo = rs.getString("motivo");
        double pesoKg = rs.getDouble("peso_kg");
        EstadoAtencion estado = EstadoAtencion.valueOf(rs.getString("estado"));

        if ("PERRO".equalsIgnoreCase(tipo)) {
            TamanoPerro tamano = TamanoPerro.valueOf(rs.getString("tamano_perro"));
            boolean antirrabica = rs.getBoolean("requiere_antirrabica");
            return new AtencionPerro(codigo, motivo, pesoKg, estado, tutor, tamano, antirrabica);
        } else {
            TipoPelaje pelaje = TipoPelaje.valueOf(rs.getString("tipo_pelaje"));
            boolean indoor = rs.getBoolean("es_indoor");
            return new AtencionGato(codigo, motivo, pesoKg, estado, tutor, pelaje, indoor);
        }
    }
}