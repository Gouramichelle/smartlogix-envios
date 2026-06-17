# SmartLogix · MS-Envíos

Microservicio de **Coordinación de Envíos** de la plataforma SmartLogix. Es el
tercer microservicio backend definido en el diseño de arquitectura (junto a
Inventario y Pedidos) y se encarga de generar y gestionar los despachos de los
pedidos aprobados.

## Responsabilidad

Cuando un pedido es aprobado, MS-Pedidos solicita a este servicio la generación
del despacho. El MS-Envíos:

1. Asigna un **transportista** (Chilexpress, Starken o Correos de Chile).
2. Calcula el **costo** y los **días estimados** de entrega según el peso y la región.
3. Genera un **número de seguimiento** y persiste el envío en su propia base de datos.
4. Permite consultar, cotizar y actualizar el estado logístico del envío.

## Elemento de diseño destacado: patrón Factory Method

La selección del transportista se resuelve con el patrón **Factory Method**
(`TransportistaFactory`), tal como se justificó en el informe de arquitectura de
SmartLogix para "manejar la variabilidad de proveedores externos en un entorno
logístico distribuido". Cada transportista implementa la interfaz `Transportista`
con su propia lógica de tarifas y plazos:

| Transportista | Tarifa base | Costo/kg | Recargo fuera RM | Plazo RM / otras |
|---------------|------------:|---------:|-----------------:|------------------|
| Chilexpress   | $3.990      | $1.200   | ×1,5             | 1 / 3 días       |
| Starken       | $2.990      | $850     | ×1,4             | 2 / 4 días       |
| Correos       | $1.990      | $600     | ×1,3             | 3 / 6 días       |

Si no se indica transportista, el servicio **cotiza con los tres y selecciona
automáticamente el más económico**. Agregar un nuevo proveedor solo requiere
implementar `Transportista` y registrarlo en la fábrica (principio Open/Closed).

## Tecnologías

- Java 21, Spring Boot 4.0.6, Spring Data JPA
- MySQL 9.6 (esquema propio `db_envios` — patrón *Database-per-Service*)
- Resilience4j (Circuit Breaker)
- SpringDoc OpenAPI (Swagger UI)
- JaCoCo (cobertura de pruebas)

## Puerto y base de datos

- Puerto: `http://localhost:8087`
- Base de datos: `db_envios` (se crea automáticamente con `ddl-auto: update`)

## API REST

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET    | `/api/envios` | Lista todos los envíos |
| GET    | `/api/envios/{id}` | Obtiene un envío por su ID |
| GET    | `/api/envios/pedido/{pedidoId}` | Envío asociado a un pedido |
| GET    | `/api/envios/seguimiento/{numeroSeguimiento}` | Consulta pública por nº de seguimiento (tracking) |
| GET    | `/api/envios/cotizar?pesoKg=&region=` | Cotiza con los 3 transportistas |
| POST   | `/api/envios` | Crea un envío (transportista indicado o automático) |
| PUT    | `/api/envios/{id}/estado?estado=` | Actualiza el estado (PREPARANDO, EN_RUTA, ENTREGADO) |
| DELETE | `/api/envios/{id}` | Elimina un envío |

**Swagger UI:** http://localhost:8087/swagger-ui.html
**OpenAPI JSON:** http://localhost:8087/v3/api-docs

### Ejemplo de petición (crear envío con selección automática)

```bash
curl -X POST http://localhost:8087/api/envios \
  -H "Content-Type: application/json" \
  -d '{ "pedidoId": 1, "cliente": "Cliente Web", "direccion": "Av. Siempre Viva 742", "region": "BIOBIO", "pesoKg": 2 }'
```

Respuesta:

```json
{
  "id": 1,
  "pedidoId": 1,
  "cliente": "Cliente Web",
  "direccion": "Av. Siempre Viva 742",
  "region": "BIOBIO",
  "pesoKg": 2.0,
  "transportista": "CORREOS",
  "costoEnvio": 4147.0,
  "diasEstimados": 6,
  "estado": "PREPARANDO",
  "numeroSeguimiento": "SLX-1A2B3C4D"
}
```

## Instalación y ejecución

### Prerrequisitos
- Java 21
- MySQL 9.6 corriendo en `localhost:3306` (usuario `root`, sin contraseña por defecto)

### Ejecutar

```bash
cd envios
./mvnw spring-boot:run
```

## Pruebas y cobertura

```bash
cd envios
./mvnw test
```

- El reporte de cobertura JaCoCo se genera en `envios/target/site/jacoco/index.html`.
- Las pruebas usan **H2 en memoria** (no requieren MySQL).
- Cobertura actual: **~97%** de instrucciones.

## Estructura

```
envios/
├── pom.xml
├── src/main/java/com/smartlogix/envios/
│   ├── EnviosApplication.java
│   ├── config/OpenApiConfig.java
│   ├── model/            (Envio, Cotizacion)
│   ├── transportista/    (Transportista, Chilexpress, Starken, CorreosChile, TransportistaFactory)
│   ├── repository/       (EnvioRepository)
│   ├── service/          (EnvioService)
│   └── controller/       (EnvioController)
└── src/test/java/...     (pruebas unitarias)
```
