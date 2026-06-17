package com.smartlogix.envios.transportista;

import java.util.List;

/**
 * Fábrica del patrón Factory Method.
 *
 * Encapsula la lógica de creación de los distintos transportistas, de modo que
 * el resto del sistema solicita un transportista por su nombre (o pide la lista
 * completa para cotizar) sin conocer las clases concretas. Agregar un nuevo
 * proveedor logístico solo requiere implementar {@link Transportista} y
 * registrarlo aquí.
 */
public final class TransportistaFactory {

    private TransportistaFactory() {
        // Clase de utilidad: no instanciable.
    }

    /**
     * Crea el transportista correspondiente al tipo solicitado.
     *
     * @param tipo nombre del transportista (CHILEXPRESS, STARKEN, CORREOS)
     * @return instancia del transportista
     * @throws IllegalArgumentException si el transportista no está soportado
     */
    public static Transportista crear(String tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de transportista no puede ser nulo");
        }
        return switch (tipo.trim().toUpperCase()) {
            case "CHILEXPRESS" -> new Chilexpress();
            case "STARKEN" -> new Starken();
            case "CORREOS", "CORREOSCHILE", "CORREOS_CHILE" -> new CorreosChile();
            default -> throw new IllegalArgumentException("Transportista no soportado: " + tipo);
        };
    }

    /**
     * Devuelve una instancia de cada transportista disponible. Útil para cotizar
     * y seleccionar automáticamente la opción más conveniente.
     */
    public static List<Transportista> disponibles() {
        return List.of(new Chilexpress(), new Starken(), new CorreosChile());
    }
}
