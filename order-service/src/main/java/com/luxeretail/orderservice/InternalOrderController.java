package com.luxeretail.orderservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/internal/orders")
public class InternalOrderController {

    private final OrderRepository orderRepository;

    @Value("${INTERNAL_API_TOKEN:}")
    private String internalApiToken;

    public InternalOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @PutMapping("/{orderId}/paid")
    @Transactional
    public Map<String, String> markOrderAsPaid(
            @PathVariable String orderId,
            @RequestHeader(value = "X-Internal-Token",
                           required = false) String requestToken) {

        if (internalApiToken == null || internalApiToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Internal authentication is not configured"
            );
        }

        if (requestToken == null ||
                !MessageDigest.isEqual(
                        requestToken.getBytes(StandardCharsets.UTF_8),
                        internalApiToken.getBytes(StandardCharsets.UTF_8))) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid internal authentication"
            );
        }

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        if ("PAID".equals(order.getStatus())) {
            return Map.of(
                    "orderId", orderId,
                    "status", "PAID",
                    "message", "Order is already paid"
            );
        }

        if (!"CREATED".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order cannot be paid in its current status"
            );
        }

        order.markAsPaid();
        orderRepository.save(order);

        return Map.of(
                "orderId", orderId,
                "status", "PAID",
                "message", "Order payment updated successfully"
        );
    }
}
