# 🛒 Stock System API - Big Outlet

## 📋 Descripción del Proyecto
API RESTful que fue desarrollada en **Java 17 y Spring Boot** para la gestión inteligente de inventario. El sistema no se limita a un ABM tradicional, sino que integra herramientas de Business Intelligence para la toma de decisiones comerciales en tiempo real y un stock competitivo en áreas comerciales.

El objetivo principal fue crear una solución backend que permita al equipo (desde deposito hasta áreas de marketing) de un ecommerce:
1. Centralizar el stock desde archivos externos (CSV).
2. Comparar precios contra la competencia (Benchmarking).
3. Valorizar el inventario en moneda extranjera (Integración API Dólar).
4. Exponer datos seguros para integraciones B2B.

---

## Funcionalidades clave del proyecto

### 1. Gestión de Stock & Persistencia
- Carga masiva de productos vía CSV (Bulk Import).
- Arquitectura Escalable: El diseño desacoplado permite reemplazar la carga manual por una sincronización automática con APIs de terceros (como Tienda Nube o Shopify) en futuras iteraciones.
- Persistencia de datos mediante H2 Database (método mas file-based) para asegurar que la información sobreviva a reinicios del servidor sin requerir una instalación de SQL.

### 2. Estrategia de precios (Benchmarking)
- Implementación del Provider Pattern para desacoplar la lógica de comparación.
- Sistema de Fuzzy Search para encontrar coincidencias de productos en listas de competidores (Mercado Libre, Frávega, etc.) simulados vía JSON.
- Análisis automático: Indica si el stock propio está más barato o caro que la competencia.

### 3. Dashboard Financiero (Integración API Externa)
- Conexión REST con **DolarApi.com**.
- Conversión en tiempo real del valor total del stock de ARS a USD (Blue).
- Endpoint de internacionalización para calcular el precio en dólares de un producto específico (para paridad de exportación).

### 4. Alertas Preventivas
- Consultas JPA personalizadas (`findByQuantityLessThan`) para detectar stock crítico.
- Reporte automático de productos que con bajo stock, para reposición y entendimiento de productos favoritos y tendencias de consumo.
- Alerta de productos que pueden ser utilizados para promociones (Ultimo en stock al -50%)

### 5. Seguridad & Documentación
- **Seguridad B2B:** Filtro personalizado (`OncePerRequestFilter`) que protege los endpoints transaccionales mediante API Key en Headers HTTP.
- **Swagger UI:** Documentación interactiva (OpenAPI 3.0) con soporte para autenticación y whitelist para acceso público a la documentación.

---

## 🛠️ Stack Tecnológico Utilizado:

- **Lenguaje:** Java 17
- **Framework:** Spring Boot 3 (Web, Data JPA)
- **Base de Datos:** H2 Database (Embebida/Persistente)
- **Documentación:** SpringDoc OpenAPI (Swagger)
- **Herramientas:** Maven, Postman.

---

## Desafíos y Soluciones enfrentadas (Arquitectura)

Durante el desarrollo, me enfrenté a desafíos técnicos que terminaron moldearon la arquitectura final:

### Bloqueo de Mercado Libre (WAF)
* **Problema:** Inicialmente, intenté integrar la API pública de Mercado Libre para obtener precios en tiempo real. Sin embargo, las políticas de seguridad (WAF) y los errores 403 impedían una conexión estable sin credenciales comerciales.
* **Solución:** Implementé una arquitectura flexible basada en **Interfaces**. Creé un `CompetitorPricingProvider` que hoy lee un JSON local (simulando la respuesta), pero que está diseñado para ser reemplazado por un adaptador real (ej: API de Tienda Nube o Scraper) sin romper la lógica de negocio.

### Seguridad sin Complicaciones
* **Problema:** Necesitaba proteger la API de accesos no autorizados sin implementar un sistema complejo de Login/Usuarios.
* **Solución:** Opté por una estrategia de **API Key**. Desarrollé un filtro servlet que intercepta cada petición, valida el header `X-API-KEY`, y permite el paso solo a clientes autorizados, manteniendo una "Lista Blanca" para que Swagger siga siendo accesible públicamente.

---

## Ejecutar el proyecto! 

1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/ffabricio27/stock-system.git](https://github.com/ffabricio27/stock-system.git)