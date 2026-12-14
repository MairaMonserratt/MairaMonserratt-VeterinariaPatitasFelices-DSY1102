package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.model.Tutor;

import java.util.List;
import java.util.Optional;

public interface TutorDAO {
    void guardar(Tutor tutor) throws PersistenciaException;
    void actualizar(Tutor tutor) throws PersistenciaException;
    Optional<Tutor> buscarPorRut(String rut) throws PersistenciaException;
    List<Tutor> listarTodos() throws PersistenciaException;
}