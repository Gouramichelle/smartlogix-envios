package com.smartlogix.envios.transportista;

/**
 * Transportista económico: la tarifa más baja a cambio de un plazo mayor.
 * Producto concreto del patrón Factory Method.
 */
public class CorreosChile implements Transportista {

    private static final double TARIFA_BASE = 1990;
    private static final double COSTO_POR_KG = 600;

    @Override
    public String getNombre() {
        return "CORREOS";
    }

    @Override
    public double calcularCosto(double pesoKg, String region) {
        double recargo = esMetropolitana(region) ? 1.0 : 1.3;
        return Math.round((TARIFA_BASE + COSTO_POR_KG * pesoKg) * recargo);
    }

    @Override
    public int calcularDiasEntrega(String region) {
        return esMetropolitana(region) ? 3 : 6;
    }

    private boolean esMetropolitana(String region) {
        return region != null && region.trim().equalsIgnoreCase("METROPOLITANA");
    }
}
