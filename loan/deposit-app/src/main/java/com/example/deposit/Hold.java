package com.example.deposit;

/** 상계에 앞서 설정한 지급정지. status는 ACTIVE(효력 있음), RELEASED(해제), EXECUTED(상계에 사용)다. */
public record Hold(long holdId, String accountNo, String reason, String refNo, String status) {
}
