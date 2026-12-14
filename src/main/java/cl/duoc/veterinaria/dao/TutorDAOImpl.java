package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.NegocioException;
import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.model.Tutor;
import cl.duoc.veterinaria.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TutorDAOImpl implements TutorDAO {

    @Override
    public void guardar(Tutor tutor) throws PersistenciaException {
        String sql = "INSERT INTO tutores (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tutor.getRut());
            ps.setString(2, tutor.getNombreCompleto());
            ps.setString(3, tutor.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar tutor en base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Tutor tutor) throws PersistenciaException {
        String sql = "UPDATE tutores SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tutor.getNombreCompleto());
            ps.setString(2, tutor.getTelefono());
            ps.setString(3, tutor.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar tutor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Tutor> buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM tutores WHERE rut = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearTutor(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException | NegocioException e) {
            throw new PersistenciaException("Error al buscar tutor por RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Tutor> listarTodos() throws PersistenciaException {
        List<Tutor> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM tutores ORDER BY nombre_completo";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearTutor(rs));
            }
            return lista;
        } catch (SQLException | NegocioException e) {
            throw new PersistenciaException("Error al listar tutores: " + e.getMessage(), e);
        }
    }

    private Tutor mapearTutor(ResultSet rs) throws SQLException, NegocioException {
        return new Tutor(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}