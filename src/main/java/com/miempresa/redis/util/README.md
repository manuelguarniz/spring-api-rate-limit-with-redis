# UrlUtils - Utilidades para manejo de URLs

## Descripción
`UrlUtils` es una clase utilitaria que proporciona métodos para normalizar y manipular endpoints y URLs de manera consistente en toda la aplicación.

## Propósito
El objetivo principal es asegurar que todos los endpoints se manejen de manera uniforme, especialmente en lo relacionado con la normalización de slashes iniciales, lo cual es crítico para el funcionamiento correcto del sistema de rate limiting.

## Métodos disponibles

### `normalizeEndpoint(String endpoint)`
**Propósito:** Normaliza un endpoint asegurando que siempre empiece con slash.

**Parámetros:**
- `endpoint`: El endpoint a normalizar (puede ser null, vacío, o con/sin slash inicial)

**Retorna:** El endpoint normalizado con slash al inicio

**Ejemplos:**
```java
UrlUtils.normalizeEndpoint("api/health")     // Retorna: "/api/health"
UrlUtils.normalizeEndpoint("/api/health")    // Retorna: "/api/health"
UrlUtils.normalizeEndpoint("")               // Retorna: "/"
UrlUtils.normalizeEndpoint(null)             // Retorna: "/"
```

### `isNormalized(String endpoint)`
**Propósito:** Verifica si un endpoint ya está normalizado (empieza con slash).

**Parámetros:**
- `endpoint`: El endpoint a verificar

**Retorna:** `true` si el endpoint está normalizado, `false` en caso contrario

**Ejemplos:**
```java
UrlUtils.isNormalized("/api/health")  // Retorna: true
UrlUtils.isNormalized("api/health")   // Retorna: false
UrlUtils.isNormalized("")             // Retorna: false
UrlUtils.isNormalized(null)           // Retorna: false
```

### `removeLeadingSlash(String endpoint)`
**Propósito:** Elimina el slash inicial de un endpoint si lo tiene.

**Parámetros:**
- `endpoint`: El endpoint del cual remover el slash inicial

**Retorna:** El endpoint sin slash inicial

**Ejemplos:**
```java
UrlUtils.removeLeadingSlash("/api/health")  // Retorna: "api/health"
UrlUtils.removeLeadingSlash("api/health")   // Retorna: "api/health"
UrlUtils.removeLeadingSlash("")             // Retorna: ""
UrlUtils.removeLeadingSlash(null)           // Retorna: ""
```

## Casos de uso en la aplicación

### 1. Rate Limit Service
Todos los métodos del `RateLimitService` utilizan `normalizeEndpoint()` para asegurar consistencia:
- `isAllowed()`
- `updateConfiguration()`
- `insertConfiguration()`
- `upsertConfiguration()`
- `getConfiguration()`

### 2. Rate Limit Config Controller
El controlador utiliza `normalizeEndpoint()` para normalizar endpoints extraídos de URLs:
- `getRateLimitConfig()`

## Beneficios de la refactorización

### 1. **Consistencia**
- Todos los endpoints se manejan de la misma manera
- No hay discrepancias entre almacenamiento y consulta

### 2. **Mantenibilidad**
- Lógica centralizada en un solo lugar
- Fácil de modificar y extender

### 3. **Reutilización**
- Métodos utilitarios que pueden ser usados en otras partes de la aplicación
- Evita duplicación de código

### 4. **Robustez**
- Manejo de casos edge (null, vacío)
- Validaciones centralizadas

## Ejemplo de implementación

```java
// Antes (código duplicado en múltiples lugares)
String normalizedEndpoint = endpoint;
if (!normalizedEndpoint.startsWith("/")) {
    normalizedEndpoint = "/" + normalizedEndpoint;
}

// Después (usando la utilidad)
String normalizedEndpoint = UrlUtils.normalizeEndpoint(endpoint);
```

## Consideraciones de diseño

### 1. **Métodos estáticos**
- No requiere instanciación
- Fácil de usar desde cualquier parte del código

### 2. **Inmutabilidad**
- Los métodos no modifican los parámetros originales
- Retornan nuevos valores normalizados

### 3. **Manejo de null**
- Todos los métodos manejan valores null de manera segura
- Retornan valores por defecto apropiados

### 4. **Extensibilidad**
- Fácil agregar nuevos métodos de utilidad
- Estructura clara para futuras funcionalidades 