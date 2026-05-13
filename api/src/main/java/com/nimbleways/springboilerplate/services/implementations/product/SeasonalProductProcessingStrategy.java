package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enumerations.ProductType;

import org.springframework.stereotype.Component;

@Component
public class SeasonalProductProcessingStrategy implements ProductProcessingStrategy {
    private final ProductInventory productInventory;

    public SeasonalProductProcessingStrategy(ProductInventory productInventory) {
        this.productInventory = productInventory;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.SEASONAL;
    }

    @Override
    public void process(Product product, LocalDate today) {
        if (isInSeason(product, today) && product.getAvailable() > 0) {
            productInventory.decreaseAvailable(product);
        } else {
            processUnavailable(product, today);
        }
    }

    public void processUnavailable(Product product, LocalDate today) {
        if (today.plusDays(product.getLeadTime()).isAfter(product.getSeasonEndDate())) {
            productInventory.markOutOfStock(product);
        } else if (product.getSeasonStartDate().isAfter(today)) {
            productInventory.notifyOutOfStock(product);
        } else {
            productInventory.notifyDelay(product.getLeadTime(), product);
        }
    }

    private boolean isInSeason(Product product, LocalDate today) {
        return today.isAfter(product.getSeasonStartDate()) && today.isBefore(product.getSeasonEndDate());
    }
}
