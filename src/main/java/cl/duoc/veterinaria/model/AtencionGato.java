package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.NegocioException;

public class AtencionGato extends AtencionVeterinaria {
    private static final int TARIFA_BASE = 18000;
    private TipoPelaje tipoPelaje;
    private boolean esIndoor;

    public AtencionGato(String codigo, String motivo, double pesoKg, EstadoAtencion estado, Tutor tutor,
                        TipoPelaje tipoPelaje, boolean esIndoor) throws NegocioException {
        super(codigo, motivo, pesoKg, estado, tutor);
        setTipoPelaje(tipoPelaje);
        this.esIndoor = esIndoor;
    }

    public TipoPelaje getTipoPelaje() {
        return tipoPelaje;
    }

    public void setTipoPelaje(TipoPelaje tipoPelaje) throws NegocioException {
        if (tipoPelaje == null) {
            throw new NegocioException("Debe especificar el tipo de pelaje del gato.");
        }
        this.tipoPelaje = tipoPelaje;
    }

    public boolean isEsIndoor() {
        return esIndoor;
    }

    public void setEsIndoor(boolean esIndoor) {
        this.esIndoor = esIndoor;
    }

    @Override
    public String getTipoAtencion() {
        return "GATO";
    }

    @Override
    public int calcularCostoTotal() {
        int recargoPelaje = (tipoPelaje == TipoPelaje.LARGO) ? 4000 : 0;
        int descuentoIndoor = esIndoor ? 2000 : 0;
        return TARIFA_BASE + recargoPelaje - descuentoIndoor;
    }

    @Override
    public String generarDetalleCobro() {
        return "Consulta Base Gato ($18.000) | Pelaje: " + tipoPelaje +
                (tipoPelaje == TipoPelaje.LARGO ? " (+$4.000)" : " (+$0)") +
                " | Indoor: " + (esIndoor ? "Sí (-$2.000)" : "No") +
                " => Total: $" + calcularCostoTotal();
    }
}