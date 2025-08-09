package com.miempresa.redis.util;

/**
 * Utilidades para el manejo de URLs y endpoints
 */
public class UrlUtils {

  /**
   * Normaliza un endpoint asegurando que siempre empiece con slash
   * 
   * @param endpoint El endpoint a normalizar
   * @return El endpoint normalizado con slash al inicio
   */
  public static String normalizeEndpoint(String endpoint) {
    if (endpoint == null || endpoint.trim().isEmpty()) {
      return "/";
    }

    String normalized = endpoint.trim();
    if (!normalized.startsWith("/")) {
      normalized = "/" + normalized;
    }

    return normalized;
  }

  /**
   * Verifica si un endpoint está normalizado (empieza con slash)
   * 
   * @param endpoint El endpoint a verificar
   * @return true si el endpoint está normalizado, false en caso contrario
   */
  public static boolean isNormalized(String endpoint) {
    return endpoint != null && endpoint.trim().startsWith("/");
  }

  /**
   * Elimina el slash inicial de un endpoint si lo tiene
   * 
   * @param endpoint El endpoint del cual remover el slash inicial
   * @return El endpoint sin slash inicial
   */
  public static String removeLeadingSlash(String endpoint) {
    if (endpoint == null || endpoint.trim().isEmpty()) {
      return "";
    }

    String trimmed = endpoint.trim();
    if (trimmed.startsWith("/")) {
      return trimmed.substring(1);
    }

    return trimmed;
  }
}