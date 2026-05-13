package com.nimbleways.springboilerplate.services.implementations;

import java.util.Optional;
import java.util.Set;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@UnitTest
public class OrderProcessingServiceTests {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductService productService;

    @Test
    public void processOrderShouldProcessEveryOrderItemAndReturnOrderId() {
        Product usbCable = new Product(null, 15, 30, "NORMAL", "USB Cable", null, null, null);
        Product butter = new Product(null, 15, 30, "EXPIRABLE", "Butter", null, null, null);
        Order order = new Order(42L, Set.of(usbCable, butter));
        OrderProcessingService orderProcessingService = new OrderProcessingService(orderRepository, productService);

        Mockito.when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        Long processedOrderId = orderProcessingService.processOrder(42L);

        assertEquals(42L, processedOrderId);
        Mockito.verify(productService).process(usbCable);
        Mockito.verify(productService).process(butter);
    }
}
