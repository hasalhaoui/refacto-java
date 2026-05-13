package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enumerations.ProductType;

import org.springframework.stereotype.Component;

@Component
public class NormalProductProcessingStrategy implements ProductProcessingStrategy {
    private final ProductInventory productInventory;

    public NormalProductProcessingStrategy(ProductInventory productInventory) {
        this.productInventory = productInventory;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.NORMAL;
    }

    @Override
    public void process(Product product, LocalDate today) {
        if (product.getAvailable() > 0) {
            productInventory.decreaseAvailable(product);
        } else if (product.getLeadTime() > 0) {
            productInventory.notifyDelay(product.getLeadTime(), product);
        }
    }
}
