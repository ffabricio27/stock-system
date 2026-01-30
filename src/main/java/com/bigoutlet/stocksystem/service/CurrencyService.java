
package com.bigoutlet.stocksystem.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class CurrencyService {
    private final RestTemplate restTemplate = new RestTemplate();

    public Double getDolarBlueVenta() {
        String url = "https://dolarapi.com/v1/dolares/blue";
        try {
            System.out.println(">>> 💵 Consultando DolarApi.com...");
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            Double venta = Double.valueOf(response.get("venta").toString());
            System.out.println(">>> ✅ Cotizacion recibida: $" + venta);
            
            return venta;
        } catch (Exception e) {
            System.err.println("⚠️ Error conectando con DolarApi: " + e.getMessage());
            return 1200.0; 
        }
    }
    
}
