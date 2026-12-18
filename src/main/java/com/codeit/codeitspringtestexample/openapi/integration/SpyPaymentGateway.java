package com.codeit.codeitspringtestexample.openapi.integration;

import java.util.ArrayList;
import java.util.List;

/**
 * 호출 기록을 직접 남기는 수업용 Spy입니다. 실제 결제사와 통신하지 않습니다.
 * 같은 결제 흐름을 Mockito의 {@code verify}로 확인하는 방법과 비교해 보세요.
 */
public class SpyPaymentGateway implements PaymentGateway {

    /** 호출된 순서대로 메서드 이름과 전달받은 값을 기록합니다. */
    public final List<String> calls = new ArrayList<>();

    /** true로 설정하면 승인 요청이 실패하는 상황을 재현합니다. */
    public boolean failAuth = false;

    /**
     * 승인 요청을 기록한 다음 미리 정한 승인 번호를 돌려줍니다.
     *
     * @param userId 결제할 사용자 ID
     * @param amount 승인 요청 금액
     * @return 예시 승인 번호 AUTH-123
     * @throws RuntimeException 실패하도록 설정한 경우
     */
    @Override
    public String authorize(String userId, long amount) {
        // 실패한 요청도 호출된 사실은 남도록 먼저 기록합니다.
        calls.add("authorize: " + userId + " : " + amount);
        if (failAuth) {
            throw new RuntimeException("failAuth");
        }
        return "AUTH-123";
    }

    /**
     * 어떤 번호로 결제를 확정했는지 기록합니다.
     *
     * @param authId 서비스가 넘겨준 승인 번호
     */
    @Override
    public void capture(String authId) {
        calls.add("capture: " + authId);
    }
}
