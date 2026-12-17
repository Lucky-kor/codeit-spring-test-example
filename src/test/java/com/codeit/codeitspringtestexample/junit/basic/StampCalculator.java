package com.codeit.codeitspringtestexample.junit.basic;

import com.codeit.codeitspringtestexample.junit.basic.entity.Order;

/** 커피 한 잔당 스탬프 한 개를 적립합니다. 이번 적립량과 적립 후 총량을 구분해 보세요. */
public class StampCalculator {

    /**
     * 보유한 스탬프에 이번 적립량을 더합니다.
     *
     * @param nowCount 주문 전에 가지고 있던 개수
     * @param earned 이번 주문으로 적립한 개수
     * @return 적립 후 보유한 전체 개수
     */
    public static int calculateStampCount(int nowCount, int earned) {
        return nowCount + earned;
    }

    /**
     * 주문 항목별 수량을 모두 더합니다. 예를 들어 두 메뉴를 2잔, 3잔 주문하면 5개입니다.
     *
     * @param order 적립할 커피가 담긴 주문
     * @return 주문한 총 잔 수에 해당하는 적립량. 빈 주문이면 0입니다.
     */
    public static int calculateEarnedStampCount(Order order) {
        // 주문 목록에서 각 항목의 수량만 꺼내 합산합니다.
        return order.getOrderCoffees().stream()
                .mapToInt(orderCoffee -> orderCoffee.getQuantity())
                .sum();
    }
}
