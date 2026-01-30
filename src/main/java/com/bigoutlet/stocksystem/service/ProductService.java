
package com.bigoutlet.stocksystem.service; 

import com.bigoutlet.stocksystem.entity.Product;
import com.bigoutlet.stocksystem.repository.ProductRepository;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository repository;

    public void importFromCsv(InputStream inputStream) throws Exception {
        
        CSVParser parser = new CSVParserBuilder()
                .withSeparator(';') 
                .build();
       
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)); 
             CSVReader csvReader = new CSVReaderBuilder(reader)
                .withCSVParser(parser)
                .withSkipLines(1)
                .build()) {

            String[] line;
            int contadorExitos = 0;
            int filaActual = 1;

            while ((line = csvReader.readNext()) != null) {
                filaActual++;
                
                if (line.length == 0 || line[0].trim().isEmpty()) {
                    continue; 
                }

                try {
                    Product p = new Product();
                    p.setSku(line[0].trim());
                    
                    String cantStr = line[1].trim().split("\\.")[0];
                    p.setQuantity(Integer.valueOf(cantStr));
                    
                    p.setDescription(line[2].trim());
                    p.setCategory(line[3].trim());
                    p.setSubCategory(line[4].trim());
                    
                    p.setReferencePrice(limpiarPrecio(line[5]));
                    p.setOwnPrice(limpiarPrecio(line[6]));

                    repository.save(p);
                    contadorExitos++;
                    System.out.println("✅ Fila " + filaActual + ": SKU " + p.getSku() + " guardado.");

                } catch (Exception e) {
                    System.err.println("❌ Error en Fila " + filaActual + ": " + e.getMessage());
                }
            }
            System.out.println("🏁 Fin del proceso. Total de productos guardados: " + contadorExitos);
        }
    }
    private Double limpiarPrecio(String precioRaw) {
        if (precioRaw == null || precioRaw.trim().isEmpty()) return 0.0;
        String limpio = precioRaw.trim()
                .replace("$", "")
                .replace(" ", "")
                .replace(",", "."); 
        if (limpio.indexOf('.') != limpio.lastIndexOf('.')) {
            limpio = limpio.replaceFirst("\\.", "");
        }
        return Double.valueOf(limpio);
    }
}