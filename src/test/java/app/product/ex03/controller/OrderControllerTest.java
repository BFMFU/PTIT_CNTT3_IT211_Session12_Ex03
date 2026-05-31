package app.product.ex03.controller;

import app.product.ex03.model.Order;
import app.product.ex03.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    private Order sampleOrder;
    private Order sampleOrder2;

    @BeforeEach
    void setUp() {
        sampleOrder = new Order(1L, "John Doe", "Laptop", 1, 1500.0);
        sampleOrder2 = new Order(2L, "Jane Smith", "Mouse", 2, 50.0);
    }

    @Test
    void testGetAllOrders_ReturnsHttpStatus200WithJsonArray() throws Exception {
        // Arrange
        List<Order> orders = new ArrayList<>();
        orders.add(sampleOrder);
        orders.add(sampleOrder2);
        when(orderService.getAllOrders()).thenReturn(orders);

        // Act & Assert
        mockMvc.perform(get("/api/orders")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].customerName", is("John Doe")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].customerName", is("Jane Smith")));
    }

    @Test
    void testGetOrderById_Found_ReturnsHttpStatus200() throws Exception {
        // Arrange
        when(orderService.getOrderById(1L)).thenReturn(sampleOrder);

        // Act & Assert
        mockMvc.perform(get("/api/orders/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.customerName", is("John Doe")))
                .andExpect(jsonPath("$.product", is("Laptop")))
                .andExpect(jsonPath("$.quantity", is(1)))
                .andExpect(jsonPath("$.totalAmount", is(1500.0)));
    }

    @Test
    void testGetOrderById_NotFound_ReturnsHttpStatus404() throws Exception {
        // Arrange
        when(orderService.getOrderById(999L)).thenThrow(new RuntimeException("Order not found"));

        // Act & Assert
        mockMvc.perform(get("/api/orders/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testPostOrder_ReturnsHttpStatus201WithBody() throws Exception {
        // Arrange
        Order newOrder = new Order(null, "Alice Johnson", "Keyboard", 1, 100.0);
        Order savedOrder = new Order(3L, "Alice Johnson", "Keyboard", 1, 100.0);
        when(orderService.addOrder(any(Order.class))).thenReturn(savedOrder);

        // Act & Assert
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newOrder)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.customerName", is("Alice Johnson")))
                .andExpect(jsonPath("$.product", is("Keyboard")));
    }

    @Test
    void testPutOrder_Success_ReturnsHttpStatus200() throws Exception {
        // Arrange
        Order updatedOrder = new Order(1L, "John Updated", "Desktop", 2, 2000.0);
        when(orderService.updateOrder(eq(1L), any(Order.class))).thenReturn(updatedOrder);

        // Act & Assert
        mockMvc.perform(put("/api/orders/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.customerName", is("John Updated")));
    }

    @Test
    void testPutOrder_NotFound_ReturnsHttpStatus404() throws Exception {
        // Arrange
        Order updatedOrder = new Order(null, "Someone", "Something", 1, 100.0);
        when(orderService.updateOrder(eq(999L), any(Order.class))).thenThrow(new RuntimeException("Order not found"));

        // Act & Assert
        mockMvc.perform(put("/api/orders/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedOrder)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteOrder_Success_ReturnsHttpStatus204() throws Exception {
        // Arrange
        doNothing().when(orderService).deleteOrder(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());

        verify(orderService, times(1)).deleteOrder(1L);
    }

    @Test
    void testDeleteOrder_NotFound_ReturnsHttpStatus404() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Order not found")).when(orderService).deleteOrder(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/orders/999"))
                .andExpect(status().isNotFound());
    }
}

