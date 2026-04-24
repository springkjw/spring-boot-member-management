package com.example.membermanagement.application.port.out;

import java.time.LocalDateTime;

/**
 * 시간을 포트로 감싸 두면 테스트에서 현재 시각을 쉽게 고정할 수 있다.
 */
public interface ClockPort {

    LocalDateTime now();
}
