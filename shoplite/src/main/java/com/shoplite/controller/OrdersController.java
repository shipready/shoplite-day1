package com.shoplite.controller;

import com.shoplite.domain.Order;
import com.shoplite.domain.OrderLine;
import com.shoplite.domain.Product;
import com.shoplite.repo.OrderRepository;
import com.shoplite.repo.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@Validated
public class OrdersController {
    private final OrderRepository orders;
    private final ProductRepository products;

    public OrdersController(OrderRepository orders, ProductRepository products) {
        this.orders = orders; this.products = products;
    }

    public static record Line(@NotBlank String productId, @Min(1) int quantity) {}
    public static record CreateOrderRequest(@Email String customerEmail, @NotEmpty List<Line> lines) {}
    public static record OrderSummary(Long id, String customerEmail, double total, int lineCount) {}

    @PostMapping
    @Transactional
    public ResponseEntity<OrderSummary> create(@Valid @RequestBody CreateOrderRequest req) {
        Order order = new Order();
        order.setCustomerEmail(req.customerEmail());
        order.setTotal(0.0);

        for (Line l : req.lines()) {
            Product p = products.findById(l.productId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + l.productId()));
            OrderLine ol = new OrderLine();
            ol.setOrder(order);
            ol.setProductId(p.getId());
            ol.setName(p.getName());
            ol.setQuantity(l.quantity());
            ol.setUnitPrice(p.getPrice());
            order.getLines().add(ol);
            order.setTotal(order.getTotal() + p.getPrice() * l.quantity());
        }
        Order saved = orders.save(order);
        return ResponseEntity.ok(new OrderSummary(
            saved.getId(), saved.getCustomerEmail(), saved.getTotal(), saved.getLines().size()));
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<OrderSummary> all() {
        List<Order> list = orders.findAll();
        List<OrderSummary> out = new ArrayList<>();
        for (Order o : list) {
            out.add(new OrderSummary(o.getId(), o.getCustomerEmail(), o.getTotal(), o.getLines().size()));
        }
        return out;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }
}