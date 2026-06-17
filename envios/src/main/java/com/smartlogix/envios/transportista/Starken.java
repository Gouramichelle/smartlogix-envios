package com.smartlogix.envios.transportista;

/**
 * Transportista intermedio: equilibrio entre costo y plazo de entrega.
 * Producto concreto del patrón Factory Method.
 */
public class Starken implements Transportista {

    private static final double TARIFA_BASE = 2990;
    private static final double COSTO_POR_KG = 850;

    @Override
    public String getNombre() {
        return "STARKEN";
    }

    @Override
    public double calcularCosto(double pesoKg, String region) {
        double recargo = esMetropolitana(region) ? 1.0 : 1.4;
        return Math.round((TARIFA_BASE + COSTO_POR_KG * pesoKg) * recargo);
    }

    @Override
    public int calcularDiasEntrega(String region) {
        return esMetropolitana(region) ? 2 : 4;
    }

    private boolean esMetropolitana(String region) {
        return region != null && region.trim().equalsIgnoreCase("METROPOLITANA");
    }
}
