package com.example.paymentservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@RequestBody Map<String, Object> paymentDetails) {
        String orderId = String.valueOf(paymentDetails.get("orderId"));
        double amount = Double.parseDouble(String.valueOf(paymentDetails.get("amount")));
        
        // Mock processing logic
        Map<String, Object> response = new HashMap<>();
        response.put("transactionId", UUID.randomUUID().toString());
        response.put("orderId", orderId);
        response.put("amount", amount);
        response.put("status", "SUCCESS");
        response.put("message", "Payment processed successfully through mock provider");
        
        return ResponseEntity.ok(response);
    }
}
