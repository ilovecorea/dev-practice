package com.example.deposit;

/** 예금에 설정한 질권. status는 ACTIVE(설정 중), RELEASED(해제), EXECUTED(실행)이다. */
public record Pledge(long pledgeId, String accountNo, String loanNo, long amount, String status) {
}
