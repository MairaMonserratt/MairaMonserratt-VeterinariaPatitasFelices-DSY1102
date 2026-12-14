package cl.duoc.veterinaria.repository;

import cl.duoc.veterinaria.dao.AtencionDAO;
import cl.duoc.veterinaria.dao.TutorDAO;
import cl.duoc.veterinaria.exception.NegocioException;
import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.model.AtencionVeterinaria;
import cl.duoc.veterinaria.model.Tutor;

import java.util.List;
import java.util.Optional;

public class VeterinariaRepository {
    private static final int MAX_ATENCIONES_POR_TUTOR = 4;

    private final AtencionDAO atencionDAO;
    private final TutorDAO tutorDAO;

    public VeterinariaRepository(AtencionDAO atencionDAO, TutorDAO tutorDAO) {
        this.atencionDAO = atencionDAO;
        this.tutorDAO = tutorDAO;
    }

    public void registrarAtencion(AtencionVeterinaria atencion) throws NegocioException, PersistenciaException {
        if (atencion == null) {
            throw new NegocioException("La atención no puede ser nula.");
        }

        if (atencionDAO.buscarPorCodigo(atencion.getCodigo()).isPresent()) {
            throw new NegocioException("Ya existe una atención registrada con el código " + atencion.getCodigo() + ".");
        }

        Tutor tutor = atencion.getTutor();
        int atencionesActuales = atencionDAO.contarPorTutor(tutor.getRut());
        if (atencionesActuales >= MAX_ATENCIONES_POR_TUTOR) {
            throw new NegocioException(
                    "Regla de Negocio (R2): El tutor " + tutor.getNombreCompleto() +
                            " (" + tutor.getRut() + ") ya alcanzó el máximo de " + MAX_ATENCIONES_POR_TUTOR + " atenciones."
            );
        }

        Optional<Tutor> tutorExistente = tutorDAO.buscarPorRut(tutor.getRut());
        if (tutorExistente.isEmpty()) {
            tutorDAO.guardar(tutor);
        } else {
            tutorDAO.actualizar(tutor);
        }

        atencionDAO.guardar(atencion);
    }

    public void actualizarAtencion(AtencionVeterinaria atencion) throws NegocioException, PersistenciaException {
        if (atencion == null) {
            throw new NegocioException("La atención no puede ser nula.");
        }

        Optional<AtencionVeterinaria> previaOpt = atencionDAO.buscarPorCodigo(atencion.getCodigo());
        if (previaOpt.isEmpty()) {
            throw new NegocioException("No se encontró la atención " + atencion.getCodigo() + " para actualizar.");
        }

        Tutor nuevoTutor = atencion.getTutor();
        String rutAnterior = previaOpt.get().getTutor().getRut();

        if (!rutAnterior.equalsIgnoreCase(nuevoTutor.getRut())) {
            int atencionesNuevoTutor = atencionDAO.contarPorTutor(nuevoTutor.getRut());
            if (atencionesNuevoTutor >= MAX_ATENCIONES_POR_TUTOR) {
                throw new NegocioException(
                        "Regla de Negocio (R2): El tutor " + nuevoTutor.getNombreCompleto() +
                                " ya tiene el máximo permitido de " + MAX_ATENCIONES_POR_TUTOR + " atenciones."
                );
            }
        }

        if (tutorDAO.buscarPorRut(nuevoTutor.getRut()).isEmpty()) {
            tutorDAO.guardar(nuevoTutor);
        } else {
            tutorDAO.actualizar(nuevoTutor);
        }

        atencionDAO.actualizar(atencion);
    }

    public void eliminarAtencion(String codigo) throws NegocioException, PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new NegocioException("Debe indicar un código de atención válido.");
        }
        atencionDAO.eliminar(codigo.trim().toUpperCase());
    }

    public List<AtencionVeterinaria> listarTodasLasAtenciones() throws PersistenciaException {
        return atencionDAO.listarTodas();
    }

    public Optional<AtencionVeterinaria> buscarAtencionPorCodigo(String codigo) throws PersistenciaException {
        return atencionDAO.buscarPorCodigo(codigo);
    }

    public Optional<Tutor> buscarTutorPorRut(String rut) throws PersistenciaException {
        return tutorDAO.buscarPorRut(rut);
    }

    public List<Tutor> listarTodosLosTutores() throws PersistenciaException {
        return tutorDAO.listarTodos();
    }

    public int obtenerTotalAtenciones() throws PersistenciaException {
        return atencionDAO.listarTodas().size();
    }

    public int obtenerRecaudacionTotal() throws PersistenciaException {
        return atencionDAO.listarTodas().stream()
                .mapToInt(AtencionVeterinaria::calcularCostoTotal)
                .sum();
    }
}