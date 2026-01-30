package com.bigoutlet.stocksystem.controller;

import com.bigoutlet.stocksystem.entity.Product;
import com.bigoutlet.stocksystem.pricing.CompetitorPrice;
import com.bigoutlet.stocksystem.pricing.CompetitorPricingProvider;
import com.bigoutlet.stocksystem.repository.ProductRepository;
import com.bigoutlet.stocksystem.service.ProductService;
import com.bigoutlet.stocksystem.service.CurrencyService; 
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;
    private final ProductService productService;
    private final CompetitorPricingProvider pricingProvider;
    private final CurrencyService currencyService; 

    @Autowired
    public ProductController(
            ProductRepository repository,
            ProductService productService,
            CompetitorPricingProvider pricingProvider,
            CurrencyService currencyService 
    ) {
        this.repository = repository;
        this.productService = productService;
        this.pricingProvider = pricingProvider;
        this.currencyService = currencyService;
    }

    // --- LISTAR TODOS ---
    @GetMapping
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    //  Importar CSV (no uso x ahora, stock fijo)
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importar stock", description = "Sube un archivo CSV para actualizar la base de datos.")
    public String uploadCsv(@RequestParam("file") MultipartFile file) {
        try {
            productService.importFromCsv(file.getInputStream());
            return "✔ Stock importado correctamente";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    // Buscamos por SKU
    @GetMapping("/{sku}")
    @Operation(summary = "Buscar por codigo")
    public Product getProductBySku(@PathVariable String sku) {
        Product producto = repository.findBySku(sku);
        if (producto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + sku);
        }
        return producto;
    }

    // Comparación de precios 
    @GetMapping("/{sku}/analysis")
    @Operation(summary = "Análisis de precios de competencia", description = "Compara precio local vs competencia (JSON).")
    public Map<String, Object> analyzeProduct(@PathVariable String sku) {
        Product producto = repository.findBySku(sku);
        if (producto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }

        Optional<CompetitorPrice> competitorPrice = pricingProvider.findBestPrice(producto.getDescription());
        Map<String, Object> response = new HashMap<>();
        response.put("sku", producto.getSku());
        response.put("producto", producto.getDescription());
        response.put("precio_big_outlet", producto.getOwnPrice());

        if (competitorPrice.isPresent()) {
            CompetitorPrice cp = competitorPrice.get();
            response.put("competidor", cp.getCompetitor());
            response.put("precio_competencia", cp.getPrice());
            double diferencia = cp.getPrice() - producto.getOwnPrice();
            response.put("diferencia_pesos", diferencia);
            response.put("conclusion", diferencia > 0 ? "✅ Estamos mas baratos" : "❌ Estamos mas caros");
        } else {
            response.put("mensaje", "No se encontraron datos de la competencia.");
        }
        return response;
    }

    
    // Analisis financiero (Integración API Real)
    @GetMapping("/dashboard")
    @Operation(summary = "Comparacion financiera", description = "Calcula el valor total del stock y lo convierte a USD Blue cotizacion real.")
    public Map<String, Object> getDashboardMetrics() {
        List<Product> allProducts = repository.findAll();

        double totalArs = allProducts.stream()
                .mapToDouble(Product::getOwnPrice)
                .sum();

        Double dolarBlue = currencyService.getDolarBlueVenta();

        double totalUsd = (dolarBlue > 0) ? (totalArs / dolarBlue) : 0;

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total_de_items_en_stock", allProducts.size());
        metrics.put("valor_stock_en_ars", totalArs);
        metrics.put("cotizacion_de_dolar_blue", dolarBlue);
        metrics.put("valor_de_stock_usd", Math.round(totalUsd * 100.0) / 100.0);
        metrics.put("fuente_de_datos", "https://dolarapi.com");

        return metrics;
    }
    
 
    // Analisis financiero usd individual (Integración API Real)
    @GetMapping("/{sku}/international")
    @Operation(summary = "Precio en dolares (Unitario)", description = "Convierte el precio de un producto específico a dolar blue para comparacion internacional.")
    public Map<String, Object> getProductInUsd(@PathVariable String sku) {
        
        Product producto = repository.findBySku(sku);
        if (producto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + sku);
        }

        Double dolarBlue = currencyService.getDolarBlueVenta();
        double precioUsd = (dolarBlue > 0) ? (producto.getOwnPrice() / dolarBlue) : 0;

        Map<String, Object> response = new HashMap<>();
        response.put("sku", producto.getSku());
        response.put("producto", producto.getDescription());
        response.put("precio_ars", producto.getOwnPrice()); 
        response.put("precio_usd", Math.round(precioUsd * 100.0) / 100.0); 
        response.put("cotizacion_ref", dolarBlue);
        
        return response;
    }
    
    // Alerta de bajo stock
    @GetMapping("/alerts/low-stock")
    @Operation(summary = "Alerta de stock bajo", description = "Devuelve una lista de productos con stock proximo a agotarse.")
    public Map<String, Object> getLowStockAlerts(
            @RequestParam(defaultValue = "3") Integer limite //se podria  cambiar el límite en la URL (?limite=5)
    ) {
        List<Product> productosCriticos = repository.findByQuantityLessThan(limite);

        Map<String, Object> reporte = new HashMap<>();
        reporte.put("criterio_aplicado", "Menos de " + limite + " unidades");
        reporte.put("cantidad_productos_baja", productosCriticos.size());
        
        List<Map<String, Object>> detalle;
        detalle = productosCriticos.stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("sku", p.getSku());
            item.put("producto", p.getDescription());
            item.put("stock_actual", p.getQuantity()); 
            return item;
        }).toList();

        reporte.put("detalle_productos", detalle);

        if (productosCriticos.isEmpty()) {
            reporte.put("mensaje", "No hay productos con stock bajo.");
        } else {
            reporte.put("mensaje", "Stock bajo de los siguientes " + productosCriticos.size() + " items.");
        }

        return reporte;
    }
    
    
}
