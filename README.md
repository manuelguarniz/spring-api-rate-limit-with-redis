# Redis API - Spring Boot 3.4.5

Proyecto básico de Spring Boot 3.4.5 con Java 17 que expone un endpoint de health check.

## Características

- **Spring Boot 3.4.5** con Java 17
- **Endpoint de health** en `/api/health`
- **Spring Actuator** para monitoreo
- **Maven** como build tool

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/
│   │   └── com/miempresa/redis/
│   │       ├── RedisApplication.java
│   │       └── controller/
│   │           └── HealthController.java
│   └── resources/
│       └── application.properties
```

## Endpoints Disponibles

### GET /api/health
Endpoint de health check que retorna:
- Status: "UP"
- Timestamp: Hora actual en formato ISO
- Message: Mensaje de confirmación
- Version: Versión de la aplicación

**Ejemplo de respuesta:**
```json
{
  "status": "UP",
  "timestamp": "2024-01-15T10:30:45.123",
  "message": "Redis API is running successfully",
  "version": "1.0.0"
}
```

### GET /actuator/health
Endpoint de Spring Actuator para health check.

## Cómo Ejecutar

### Desarrollo Local
```bash
# Compilar y ejecutar
mvn spring-boot:run

# O compilar y ejecutar el JAR
mvn clean package
java -jar target/redis-api-1.0.0.jar
```

### Docker
```bash
# Construir imagen
docker build -t redis-api .

# Ejecutar contenedor
docker run -p 8080:8080 redis-api
```

### Kubernetes
```bash
# Aplicar manifests
kubectl apply -f k8s/

# Verificar estado
kubectl get pods
kubectl get services
```

## Configuración

### Variables de Entorno
- `SERVER_PORT`: Puerto del servidor (default: 8080)
- `SPRING_PROFILES_ACTIVE`: Perfil activo (default: default)

### Propiedades de Aplicación
- `spring.application.name`: Nombre de la aplicación
- `logging.level`: Nivel de logging
- `management.endpoints.web.exposure.include`: Endpoints de actuator expuestos

## Próximos Pasos

1. **Integrar Redis** para sesiones distribuidas
2. **Agregar autenticación** con JWT
3. **Implementar rate limiting**
4. **Configurar monitoreo** con Prometheus
5. **Agregar tests** unitarios e integración

## Tecnologías Utilizadas

- **Java 17**
- **Spring Boot 3.4.5**
- **Spring Web**
- **Spring Actuator**
- **Maven 3.x**

---

*Este proyecto es parte de los prototipos para migración desde WebSphere a Anthos.* # spring-api-rate-limit-with-redis
