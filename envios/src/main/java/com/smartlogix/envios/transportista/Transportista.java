package com.smartlogix.envios.transportista;

/**
 * Producto abstracto del patrón Factory Method.
 *
 * Cada transportista (Chilexpress, Starken, Correos de Chile) implementa esta
 * interfaz con su propia lógica de tarifas y plazos de entrega. Esto permite
 * que el MS-Envíos incorpore nuevos proveedores logísticos sin modificar el
 * código que los consume (principio Open/Closed), tal como se justificó en el
 * informe de arquitectura de SmartLogix para "manejar la variabilidad de
 * proveedores externos en un entorno logístico distribuido".
 */
public interface Transportista {

    /** Nombre identificador del transportista. */
    String getNombre();

    /**
     * Calcula el costo del envío según el peso y la región de destino.
     *
     * @param pesoKg peso del paquete en kilogramos
     * @param region región de destino (METROPOLITANA, VALPARAISO, OTRA, ...)
     * @return costo del envío en pesos chilenos
     */
    double calcularCosto(double pesoKg, String region);

    /**
     * Calcula los días hábiles estimados de entrega según la región.
     *
     * @param region región de destino
     * @return días hábiles estimados
     */
    int calcularDiasEntrega(String region);
}
