package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.NegocioException;

public class Tutor {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Tutor(String rut, String nombreCompleto, String telefono) throws NegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws NegocioException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new NegocioException("El RUT debe tener formato válido sin puntos y con guion (ej: 15432876-5).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws NegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new NegocioException("El nombre del tutor debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws NegocioException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new NegocioException("El teléfono del tutor debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}