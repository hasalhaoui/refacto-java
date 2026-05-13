package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enumerations.ProductType;

import org.springframework.stereotype.Component;

@Component
public class ExpirableProductProcessingStrategy implements ProductProcessingStrategy {
    private final ProductInventory productInventory;

    public ExpirableProductProcessingStrategy(ProductInventory productInventory) {
        this.productInventory = productInventory;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.EXPIRABLE;
    }

    @Override
    public void process(Product product, LocalDate today) {
        if (product.getAvailable() > 0 && product.getExpiryDate().isAfter(today)) {
            productInventory.decreaseAvailable(product);
        } else {
            productInventory.notifyExpired(product);
        }
    }
}
