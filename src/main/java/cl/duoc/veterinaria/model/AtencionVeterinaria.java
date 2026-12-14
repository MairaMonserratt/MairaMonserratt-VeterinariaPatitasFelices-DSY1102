package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.NegocioException;

public abstract class AtencionVeterinaria implements Facturable {
    private String codigo;
    private String motivo;
    private double pesoKg;
    private EstadoAtencion estado;
    private Tutor tutor;

    public AtencionVeterinaria(String codigo, String motivo, double pesoKg, EstadoAtencion estado, Tutor tutor) throws NegocioException {
        setCodigo(codigo);
        setMotivo(motivo);
        setPesoKg(pesoKg);
        setEstado(estado);
        setTutor(tutor);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws NegocioException {
        if (codigo == null || !codigo.trim().matches("^AT-\\d{4}$")) {
            throw new NegocioException("El código de atención debe tener el formato AT-0000 (ej: AT-1003).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) throws NegocioException {
        if (motivo == null || motivo.trim().length() < 5) {
            throw new NegocioException("El motivo de consulta debe tener al menos 5 caracteres.");
        }
        this.motivo = motivo.trim();
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) throws NegocioException {
        if (pesoKg <= 0 || pesoKg > 150) {
            throw new NegocioException("El peso del paciente debe estar entre 0.1 y 150 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public EstadoAtencion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAtencion estado) throws NegocioException {
        if (estado == null) {
            throw new NegocioException("Debe seleccionar un estado clínico válido.");
        }
        this.estado = estado;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) throws NegocioException {
        if (tutor == null) {
            throw new NegocioException("La atención debe estar asociada a un tutor responsable.");
        }
        this.tutor = tutor;
    }

    public abstract String getTipoAtencion();
}