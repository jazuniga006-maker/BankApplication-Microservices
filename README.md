# Banco DevSu - Documentación de Validaciones y Arquitectura

## 1. Introducción
Este documento describe las validaciones, mecanismos de resiliencia y recomendaciones de arquitectura para el proyecto **BankApplication** (microservicios `account` y `client`).

El objetivo es aportar un marco seguro y de alto nivel para un sistema bancario distribuido, con enfoque en consistencia, escalabilidad y seguridad.

---

## 2. Reglas de validación de negocio

### 2.1. Transacciones
- No se debe crear una transacción si la cuenta no existe.
- No se debe crear una transacción si el cliente no existe.
- No se debe crear una transacción si la cuenta está inactiva.
- No se debe crear una transacción si el cliente está inactivo.

### 2.2. Cuentas
- No se debe crear una cuenta si el cliente no existe.
- No se debe crear una cuenta si el cliente está inactivo.

### 2.3. Clientes
- El registro o modificación de clientes debe validar estado: activo/inactivo.
- El campo `password` se codifica a través de `PasswordEncoder` de Spring Security para garantizar almacenamiento cifrado.

---

## 3. Integración entre microservicios

### 3.1. Comunicación `account` ↔ `client`
- La comunicación entre el microservicio de **account** y **client** se realiza mediante **FeignClient**.
- Esto permite invocar endpoints de `client` desde `account` con contrato declarativo.

### 3.2. Resiliencia en `client`
- Se ha añadido resiliencia en el microservicio **client**, para realizar una prueba de concepto en el método `getAll()`.
- Se recomienda usar patrones como:
  - Circuit Breaker
  - Timeouts
  - Retries
  - Fallbacks

---

## 4. Consistencia y bloqueo en transacciones

### 4.1. Condición de carrera e idempotencia
- Para evitar condiciones de carrera y manejar cierto nivel de idempotencia al registrar transacciones y actualizar saldo, se utiliza:
  - `@Lock(LockModeType.PESSIMISTIC_WRITE)` en la entidad `Account` (o en la consulta que carga el registro a modificar).

- Ejemplo en `AccountRepository`:
  - `@Lock(LockModeType.PESSIMISTIC_WRITE)`
  - `@Query("select a from Account a where a.id = :id")`
  - `Optional<Account> findByIdForUpdate(@Param("id") Long id);`

- Esto garantiza que un registro se bloquee para escritura durante el procesamiento de un movimiento, evitando pérdidas y sobreescrituras.

---

## 5. Sugerencias de escalabilidad y seguridad

### 5.1. Balanceo de peticiones y gateway
- Para manejar escalado se aconseja implementar un **Spring Cloud Gateway** (o API Gateway similar) para:
  - Balanceo de peticiones
  - Enrutamiento dinámico
  - Autenticación/autorización centralizada
  - Límite de tasa (rate limiting)

### 5.2. Seguridad y autenticación
- Implementar un microservicio de **OAuth2** y **JWT**:
  - Autenticar usuarios y servicios
  - Expedir tokens con permisos/roles
  - Validar acceso a recursos según permisos asignados en la base de datos
  - Soporta escenarios de auditoría y controles de acceso granular

---

## 6. Recomendaciones adicionales

- Auditoría de operaciones: guardar histórico de transacciones, intentos de acceso y cambios de estado.
- Monitoreo y alertas: métricas de latencia, fallos, saturación y seguridad (SIEM).
- Gestión de datos sensibles: encriptar bases, restringir logs y aplicar políticas de retención.

### 7. Observabilidad
- Implementar **Micrometer** y **Spring Boot Actuator** para exponer métricas estándar y endpoints de salud.
- Integrar con **Prometheus** para recolección de métricas y con **Grafana** para visualización de dashboards si se dispone de esta infraestructura.
- Registrar métricas clave: latencia de endpoints, tasa de errores (4xx/5xx), uso de CPU/memoria, colas de transacción y tiempos de respuesta de FeignClient.
- Utilizar trazabilidad distribuida (por ejemplo, Zipkin/Jaeger) para correlacionar transacciones entre microservicios.

---

## 7. Conclusión
Este documento establece un conjunto de validaciones y prácticas para un entorno bancario confiable. Su adopción mejora la estabilidad, seguridad y mantenibilidad del sistema de microservicios.

## 8. Pruebas de API
- Las pruebas de los endpoints de la aplicación están disponibles en la colección Postman: `collection_banck_postman.json.postman_collection.json`.
