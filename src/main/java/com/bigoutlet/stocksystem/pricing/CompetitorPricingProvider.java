
package com.bigoutlet.stocksystem.pricing;

import java.util.Optional;

public interface CompetitorPricingProvider {

    Optional<CompetitorPrice> findBestPrice(String productDescription);
}
