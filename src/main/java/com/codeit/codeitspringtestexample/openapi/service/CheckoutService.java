package com.codeit.codeitspringtestexample.openapi.service;

import com.codeit.codeitspringtestexample.openapi.integration.PaymentGateway;
import lombok.AllArgsConstructor;

import java.util.NoSuchElementException;

@AllArgsConstructor
public class CheckoutService {
    private final PaymentGateway paymentGateway;

    public String pay(String userId, long amount) {
        if(amount <= 0) {
            throw new IllegalArgumentException("0원 이상만 결제할 수 있어요");
        }
        String authId;
        try {
            authId = paymentGateway.authorize(userId, amount);
        } catch (RuntimeException e) {
            throw new NoSuchElementException("EXT-001 payment auth failed");
        }
        paymentGateway.capture(authId);
        return authId;
    }
}
