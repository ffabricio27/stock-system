
package com.bigoutlet.stocksystem.pricing;


public class CompetitorPrice {
    
    private String competitor;
    private Double price;

    public CompetitorPrice(String competitor, Double price) {
        this.competitor = competitor;
        this.price = price;
    }

    public String getCompetitor() {
        return competitor;
    }

    public Double getPrice() {
        return price;
    }
    
}
