package com.example.membermanagement.adapter.out.time;

import com.example.membermanagement.application.port.out.ClockPort;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

/**
 * 애플리케이션이 현재 시각을 필요로 할 때 시스템 시간을 공급하는 기본 어댑터다.
 *
 * <p>시간을 직접 호출하지 않고 포트로 감싸 두면 테스트에서는 고정 시계를 넣을 수 있다.</p>
 */
@Component
public class SystemClockAdapter implements ClockPort {

    @Override
    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}
