package com.smartlogix.envios.model;

/**
 * Resultado de cotizar un envío con un transportista específico.
 * Se usa para mostrar al cliente las distintas alternativas de despacho.
 */
public record Cotizacion(String transportista, double costo, int diasEstimados) {
}
