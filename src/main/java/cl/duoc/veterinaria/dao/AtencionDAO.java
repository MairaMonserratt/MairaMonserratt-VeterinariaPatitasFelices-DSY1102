package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.model.AtencionVeterinaria;

import java.util.List;
import java.util.Optional;

public interface AtencionDAO {
    void guardar(AtencionVeterinaria atencion) throws PersistenciaException;
    void actualizar(AtencionVeterinaria atencion) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    Optional<AtencionVeterinaria> buscarPorCodigo(String codigo) throws PersistenciaException;
    List<AtencionVeterinaria> listarTodas() throws PersistenciaException;
    int contarPorTutor(String rutTutor) throws PersistenciaException;
}