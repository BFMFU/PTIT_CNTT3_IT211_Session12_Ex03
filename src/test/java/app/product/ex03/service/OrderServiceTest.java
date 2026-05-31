package app.product.ex03.service;

import app.product.ex03.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        // Reset service before each test
        orderService = new OrderService();
    }

    @Test
    void testGetAllOrders_ReturnNonEmptyList() {
        // Arrange
        Order order1 = new Order(null, "John Doe", "Laptop", 1, 1500.0);
        Order order2 = new Order(null, "Jane Smith", "Mouse", 2, 50.0);
        orderService.addOrder(order1);
        orderService.addOrder(order2);

        // Act
        List<Order> result = orderService.getAllOrders();

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
    }

    @Test
    void testGetOrderById_Found() {
        // Arrange
        Order order = new Order(null, "John Doe", "Laptop", 1, 1500.0);
        Order savedOrder = orderService.addOrder(order);
        Long orderId = savedOrder.getId();

        // Act
        Order result = orderService.getOrderById(orderId);

        // Assert
        assertNotNull(result);
        assertEquals(orderId, result.getId());
        assertEquals("John Doe", result.getCustomerName());
        assertEquals("Laptop", result.getProduct());
    }

    @Test
    void testGetOrderById_NotFound_ThrowException() {
        // Arrange
        Long nonExistentId = 999L;

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            orderService.getOrderById(nonExistentId);
        });
    }

    @Test
    void testAddOrder_Success() {
        // Arrange
        Order order = new Order(null, "John Doe", "Laptop", 1, 1500.0);

        // Act
        Order result = orderService.addOrder(order);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("John Doe", result.getCustomerName());
        assertEquals("Laptop", result.getProduct());
        assertEquals(1, result.getQuantity());
        assertEquals(1500.0, result.getTotalAmount());
    }

    @Test
    void testUpdateOrder_Success() {
        // Arrange
        Order order = new Order(null, "John Doe", "Laptop", 1, 1500.0);
        Order savedOrder = orderService.addOrder(order);
        Long orderId = savedOrder.getId();

        Order updatedDetails = new Order(null, "John Updated", "Desktop", 2, 2000.0);

        // Act
        Order result = orderService.updateOrder(orderId, updatedDetails);

        // Assert
        assertNotNull(result);
        assertEquals(orderId, result.getId());
        assertEquals("John Updated", result.getCustomerName());
        assertEquals("Desktop", result.getProduct());
        assertEquals(2, result.getQuantity());
        assertEquals(2000.0, result.getTotalAmount());
    }

    @Test
    void testDeleteOrder_RemovesElement() {
        // Arrange
        Order order1 = new Order(null, "John Doe", "Laptop", 1, 1500.0);
        Order order2 = new Order(null, "Jane Smith", "Mouse", 2, 50.0);
        orderService.addOrder(order1);
        orderService.addOrder(order2);
        Long orderIdToDelete = order1.getId();

        // Act
        orderService.deleteOrder(orderIdToDelete);

        // Assert
        List<Order> result = orderService.getAllOrders();
        assertEquals(1, result.size());
        assertThrows(RuntimeException.class, () -> {
            orderService.getOrderById(orderIdToDelete);
        });
    }
}

