package cl.duoc.veterinaria.model;

import cl.duoc.veterinaria.exception.NegocioException;

public class AtencionPerro extends AtencionVeterinaria {
    private static final int TARIFA_BASE = 20000;
    private TamanoPerro tamano;
    private boolean requiereAntirrabica;

    public AtencionPerro(String codigo, String motivo, double pesoKg, EstadoAtencion estado, Tutor tutor,
                         TamanoPerro tamano, boolean requiereAntirrabica) throws NegocioException {
        super(codigo, motivo, pesoKg, estado, tutor);
        setTamano(tamano);
        this.requiereAntirrabica = requiereAntirrabica;
    }

    public TamanoPerro getTamano() {
        return tamano;
    }

    public void setTamano(TamanoPerro tamano) throws NegocioException {
        if (tamano == null) {
            throw new NegocioException("Debe especificar el tamaño del perro.");
        }
        this.tamano = tamano;
    }

    public boolean isRequiereAntirrabica() {
        return requiereAntirrabica;
    }

    public void setRequiereAntirrabica(boolean requiereAntirrabica) {
        this.requiereAntirrabica = requiereAntirrabica;
    }

    @Override
    public String getTipoAtencion() {
        return "PERRO";
    }

    @Override
    public int calcularCostoTotal() {
        int recargoTamano = (tamano == TamanoPerro.GRANDE) ? 5000 : 0;
        int recargoVacuna = requiereAntirrabica ? 8000 : 0;
        return TARIFA_BASE + recargoTamano + recargoVacuna;
    }

    @Override
    public String generarDetalleCobro() {
        return "Consulta Base Perro ($20.000) | Tamaño: " + tamano +
                (tamano == TamanoPerro.GRANDE ? " (+$5.000)" : " (+$0)") +
                " | Antirrábica: " + (requiereAntirrabica ? "Sí (+$8.000)" : "No") +
                " => Total: $" + calcularCostoTotal();
    }
}