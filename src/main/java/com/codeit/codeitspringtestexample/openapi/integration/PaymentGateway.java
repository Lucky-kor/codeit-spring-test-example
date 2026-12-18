package com.codeit.codeitspringtestexample.openapi.integration;

public interface PaymentGateway {
    String authorize(String userId, long amount); // 승인요청 반환값은 승인 id 반환
    void capture(String authId);
}
