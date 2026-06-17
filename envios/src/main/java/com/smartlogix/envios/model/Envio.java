package com.smartlogix.envios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa un despacho (envío) asociado a un pedido aprobado.
 * Cada envío es persistido en la base de datos propia del MS-Envíos (db_envios),
 * cumpliendo el patrón Database-per-Service.
 */
@Entity
@Table(name = "envios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id del pedido (en MS-Pedidos) que originó este envío. */
    @Column(nullable = false)
    private Long pedidoId;

    private String cliente;

    private String direccion;

    /** Región de destino (ej: METROPOLITANA, VALPARAISO, OTRA). Define costo y plazo. */
    private String region;

    /** Peso total del paquete en kilogramos. */
    private Double pesoKg;

    /** Transportista asignado (CHILEXPRESS, STARKEN, CORREOS). */
    private String transportista;

    /** Costo del envío calculado por el transportista. */
    private Double costoEnvio;

    /** Días hábiles estimados de entrega. */
    private Integer diasEstimados;

    /** Estado logístico: PREPARANDO, EN_RUTA, ENTREGADO. */
    @Column(nullable = false)
    private String estado;

    /** Número de seguimiento (tracking) generado al crear el envío. */
    private String numeroSeguimiento;
}
