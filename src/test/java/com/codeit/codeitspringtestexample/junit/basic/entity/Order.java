package com.codeit.codeitspringtestexample.junit.basic.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 한 번의 주문에 여러 커피 항목을 담습니다.
 * Lombok이 기본 생성자, 모든 필드를 받는 생성자와 필드 접근 메서드를 만들어 줍니다.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Order {
    /** 주문을 구별하는 번호입니다. 수량만 계산할 때는 생략할 수 있습니다. */
    private UUID orderId;

    /** 처음부터 빈 목록을 준비해 두면 주문 직후에도 바로 커피를 추가할 수 있습니다. */
    private List<OrderCoffee> orderCoffees = new ArrayList<>();

    /**
     * 커피를 목록에 넣고 커피 쪽에서도 이 주문을 찾을 수 있게 합니다.
     *
     * @param orderCoffee 새로 추가할 주문 항목
     */
    public void addOrderCoffee(OrderCoffee orderCoffee) {
        orderCoffees.add(orderCoffee);
        // 커피 쪽에서 이미 이 주문을 지정했다면 다시 연결할 필요가 없습니다.
        if (orderCoffee.getOrder() != this) {
            orderCoffee.addOrder(this);
        }
    }
}
