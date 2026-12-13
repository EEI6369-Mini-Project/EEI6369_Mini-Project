package com.luxeretail.paymentservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@SpringBootApplication
@RestController
@RequestMapping("/api/payments")
public class PaymentServiceApplication {

    @Value("${ORDER_SERVICE_URL:http://localhost:8083}")
    private String orderServiceUrl;

    @Value("${ORDER_SERVICE_INTERNAL_TOKEN:}")
    private String internalApiToken;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }

    @PostMapping("/process")
    public Map<String, String> processPayment(
            @RequestParam String orderId,
            @RequestParam double amount) {

        if (orderId == null || orderId.isBlank()
                || !Double.isFinite(amount) || amount <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order ID or payment amount"
            );
        }

        try {
            UUID.fromString(orderId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order ID format"
            );
        }

        if (internalApiToken == null || internalApiToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment service authentication is not configured"
            );
        }

        String url = orderServiceUrl.replaceAll("/+$", "")
                + "/internal/orders/"
                + orderId
                + "/paid";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("X-Internal-Token", internalApiToken)
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                );
            }

            if (response.statusCode() == 409) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Order cannot be paid in its current status"
                );
            }

            if (response.statusCode() != 200) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Order Service could not update the order"
                );
            }

            return Map.of(
                    "orderId", orderId,
                    "status", "APPROVED",
                    "orderStatus", "PAID",
                    "amount", "$" + amount
            );

        } catch (java.net.http.HttpTimeoutException exception) {
            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "Order Service request timed out"
            );

        } catch (java.io.IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not communicate with Order Service"
            );

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment processing was interrupted"
            );
        }
    }
}
