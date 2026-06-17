package com.smartlogix.envios.transportista;

/**
 * Transportista premium: tarifa más alta pero entrega más rápida.
 * Producto concreto del patrón Factory Method.
 */
public class Chilexpress implements Transportista {

    private static final double TARIFA_BASE = 3990;
    private static final double COSTO_POR_KG = 1200;

    @Override
    public String getNombre() {
        return "CHILEXPRESS";
    }

    @Override
    public double calcularCosto(double pesoKg, String region) {
        double recargo = esMetropolitana(region) ? 1.0 : 1.5;
        return Math.round((TARIFA_BASE + COSTO_POR_KG * pesoKg) * recargo);
    }

    @Override
    public int calcularDiasEntrega(String region) {
        return esMetropolitana(region) ? 1 : 3;
    }

    private boolean esMetropolitana(String region) {
        return region != null && region.trim().equalsIgnoreCase("METROPOLITANA");
    }
}
