package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enumerations.ProductType;
import com.nimbleways.springboilerplate.services.implementations.product.ExpirableProductProcessingStrategy;
import com.nimbleways.springboilerplate.services.implementations.product.ProductInventory;
import com.nimbleways.springboilerplate.services.implementations.product.ProductProcessingStrategy;
import com.nimbleways.springboilerplate.services.implementations.product.SeasonalProductProcessingStrategy;

@Service
public class ProductService {
    private final ProductInventory productInventory;
    private final SeasonalProductProcessingStrategy seasonalProductProcessingStrategy;
    private final ExpirableProductProcessingStrategy expirableProductProcessingStrategy;
    private final Map<ProductType, ProductProcessingStrategy> processingStrategies;
    private final Clock clock;

    public ProductService(
            ProductInventory productInventory,
            SeasonalProductProcessingStrategy seasonalProductProcessingStrategy,
            ExpirableProductProcessingStrategy expirableProductProcessingStrategy,
            List<ProductProcessingStrategy> processingStrategies,
            Clock clock) {
        this.productInventory = productInventory;
        this.seasonalProductProcessingStrategy = seasonalProductProcessingStrategy;
        this.expirableProductProcessingStrategy = expirableProductProcessingStrategy;
        this.processingStrategies = mapStrategiesByType(processingStrategies);
        this.clock = clock;
    }

    public void process(Product product) {
        ProductType.from(product.getType())
                .map(processingStrategies::get)
                .ifPresent(strategy -> strategy.process(product, today()));
    }

    public void notifyDelay(int leadTime, Product p) {
        productInventory.notifyDelay(leadTime, p);
    }

    public void handleSeasonalProduct(Product p) {
        seasonalProductProcessingStrategy.processUnavailable(p, today());
    }

    public void handleExpiredProduct(Product p) {
        expirableProductProcessingStrategy.process(p, today());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static Map<ProductType, ProductProcessingStrategy> mapStrategiesByType(
            List<ProductProcessingStrategy> processingStrategies) {
        Map<ProductType, ProductProcessingStrategy> strategiesByType = new EnumMap<>(ProductType.class);
        processingStrategies.forEach(strategy -> strategiesByType.put(strategy.supportedType(), strategy));
        return strategiesByType;
    }
}
