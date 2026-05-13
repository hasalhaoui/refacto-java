package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enumerations.ProductType;

public interface ProductProcessingStrategy {
    ProductType supportedType();

    void process(Product product, LocalDate today);
}
