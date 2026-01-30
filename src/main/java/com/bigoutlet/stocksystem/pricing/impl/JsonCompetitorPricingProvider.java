package com.bigoutlet.stocksystem.pricing.impl;

import com.bigoutlet.stocksystem.pricing.CompetitorPrice;
import com.bigoutlet.stocksystem.pricing.CompetitorPricingProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
public class JsonCompetitorPricingProvider implements CompetitorPricingProvider {

    private final List<CompetitorEntry> prices = new ArrayList<>();

    @PostConstruct
    public void loadData() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = getClass()
                    .getClassLoader()
                    .getResourceAsStream("competitors/competitor-prices.json");

            Map<String, Object> root = mapper.readValue(is, Map.class);
            List<Map<String, Object>> competitors =
                    (List<Map<String, Object>>) root.get("competitors");

            for (Map<String, Object> competitor : competitors) {
                String competitorName = competitor.get("name").toString();
                List<Map<String, Object>> products =
                        (List<Map<String, Object>>) competitor.get("products");

                for (Map<String, Object> product : products) {
                    String query = product.get("query").toString();
                    Double price = Double.valueOf(product.get("price").toString());

                    prices.add(new CompetitorEntry(
                            competitorName,
                            normalize(query),
                            price
                    ));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error cargando precios de competencia", e);
        }
    }

    @Override
    public Optional<CompetitorPrice> findBestPrice(String productDescription) {

        String normalizedProduct = normalize(productDescription);

        return prices.stream()
                .filter(p -> normalizedProduct.contains(p.query()))
                .min(Comparator.comparingDouble(CompetitorEntry::price))
                .map(p -> new CompetitorPrice(p.competitor(), p.price()));
    }

    private String normalize(String text) {
        return text
                .replaceAll("[^a-zA-Z0-9\\s]", "")
                .toLowerCase()
                .trim();
    }
    private record CompetitorEntry(String competitor, String query, Double price) {}
}
