package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.product.ExpirableProductProcessingStrategy;
import com.nimbleways.springboilerplate.services.implementations.product.NormalProductProcessingStrategy;
import com.nimbleways.springboilerplate.services.implementations.product.ProductInventory;
import com.nimbleways.springboilerplate.services.implementations.product.ProductProcessingStrategy;
import com.nimbleways.springboilerplate.services.implementations.product.SeasonalProductProcessingStrategy;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@UnitTest
public class MyUnitTests {
    private static final LocalDate TODAY = LocalDate.of(2026, 5, 12);

    @Mock
    private NotificationService notificationService;
    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    public void setUp() {
        ProductInventory productInventory = new ProductInventory(productRepository, notificationService);
        SeasonalProductProcessingStrategy seasonalStrategy = new SeasonalProductProcessingStrategy(productInventory);
        ExpirableProductProcessingStrategy expirableStrategy = new ExpirableProductProcessingStrategy(productInventory);
        List<ProductProcessingStrategy> strategies = List.of(
                new NormalProductProcessingStrategy(productInventory),
                seasonalStrategy,
                expirableStrategy);
        Clock fixedClock = Clock.fixed(TODAY.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());

        productService = new ProductService(
                productInventory,
                seasonalStrategy,
                expirableStrategy,
                strategies,
                fixedClock);
    }

    @Test
    public void notifyDelayShouldSaveProductAndNotifyCustomers() {
        Product product = new Product(null, 15, 0, "NORMAL", "RJ45 Cable", null, null, null);

        productService.notifyDelay(product.getLeadTime(), product);

        assertEquals(0, product.getAvailable());
        assertEquals(15, product.getLeadTime());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.times(1)).sendDelayNotification(product.getLeadTime(), product.getName());
    }

    @Test
    public void normalProductWithStockShouldDecreaseAvailableQuantity() {
        Product product = new Product(null, 15, 30, "NORMAL", "USB Cable", null, null, null);

        productService.process(product);

        assertEquals(29, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verifyNoInteractions(notificationService);
    }

    @Test
    public void normalProductWithoutStockShouldNotifyDelayWhenLeadTimeIsPositive() {
        Product product = new Product(null, 10, 0, "NORMAL", "USB Dongle", null, null, null);

        productService.process(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendDelayNotification(10, "USB Dongle");
    }

    @Test
    public void normalProductWithoutStockAndWithoutLeadTimeShouldNotBeChanged() {
        Product product = new Product(null, 0, 0, "NORMAL", "USB Dongle", null, null, null);

        productService.process(product);

        assertEquals(0, product.getAvailable());
        Mockito.verifyNoInteractions(productRepository, notificationService);
    }

    @Test
    public void seasonalProductWithStockDuringSeasonShouldDecreaseAvailableQuantity() {
        Product product = new Product(null, 15, 30, "SEASONAL", "Watermelon", null,
                TODAY.minusDays(2), TODAY.plusDays(58));

        productService.process(product);

        assertEquals(29, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verifyNoInteractions(notificationService);
    }

    @Test
    public void seasonalProductWithoutStockShouldNotifyDelayWhenReplenishmentStaysInSeason() {
        Product product = new Product(null, 15, 0, "SEASONAL", "Watermelon", null,
                TODAY.minusDays(2), TODAY.plusDays(58));

        productService.process(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendDelayNotification(15, "Watermelon");
    }

    @Test
    public void seasonalProductWithoutStockShouldBecomeUnavailableWhenLeadTimeExceedsSeasonEnd() {
        Product product = new Product(null, 15, 0, "SEASONAL", "Strawberries", null,
                TODAY.minusDays(2), TODAY.plusDays(10));

        productService.process(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendOutOfStockNotification("Strawberries");
    }

    @Test
    public void seasonalProductBeforeSeasonShouldNotifyUnavailableWithoutDecrementingStock() {
        Product product = new Product(null, 15, 30, "SEASONAL", "Grapes", null,
                TODAY.plusDays(180), TODAY.plusDays(240));

        productService.process(product);

        assertEquals(30, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendOutOfStockNotification("Grapes");
    }

    @Test
    public void expirableProductWithStockBeforeExpiryDateShouldDecreaseAvailableQuantity() {
        Product product = new Product(null, 15, 30, "EXPIRABLE", "Butter",
                TODAY.plusDays(26), null, null);

        productService.process(product);

        assertEquals(29, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verifyNoInteractions(notificationService);
    }

    @Test
    public void expiredProductShouldNotifyExpirationAndClearStock() {
        Product product = new Product(null, 90, 6, "EXPIRABLE", "Milk",
                TODAY.minusDays(2), null, null);

        productService.process(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendExpirationNotification("Milk", TODAY.minusDays(2));
    }

    @Test
    public void unknownProductTypeShouldBeIgnored() {
        Product product = new Product(null, 5, 12, "UNKNOWN", "Mystery Box", null, null, null);

        productService.process(product);

        assertEquals(12, product.getAvailable());
        Mockito.verifyNoInteractions(productRepository, notificationService);
    }
}
