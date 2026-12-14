package cl.duoc.veterinaria.model;

public interface Facturable {
    int calcularCostoTotal();
    String generarDetalleCobro();
}