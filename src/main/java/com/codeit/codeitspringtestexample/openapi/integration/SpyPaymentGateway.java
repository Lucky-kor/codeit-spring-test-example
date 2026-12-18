// 결제 예시를 위한 코드
// 어짜피 Mocking된 객체를 사용할거라 해당 코드는 필요하지 않습니다.

//package com.codeit.codeitspringtestexample.openapi.integration;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class SpyPaymentGateway implements PaymentGateway {
//    public final List<String> calls = new ArrayList<>();
//    public boolean failAuth = false;
//
//    @Override
//    public String authorize(String userId, long amount) {
//        calls.add("authorize: " + userId + " : " + amount);
//        if(failAuth) {
//            throw new RuntimeException("failAuth");
//        }
//        return "AUTH-123";
//    }
//
//    @Override
//    public void capture(String authId) {
//        calls.add("capture: " + authId);
//    }
//}
