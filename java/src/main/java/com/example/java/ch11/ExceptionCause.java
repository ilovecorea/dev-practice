package com.example.java.ch11;

/**
 * 11편 「예외 전환과 원인 예외」
 * 저수준 예외를 업무에 맞는 예외로 바꿔 던질 때는 원래 예외를 원인 예외로 넘긴다.
 * 그래야 스택 트레이스에 원래 예외가 함께 나온다.
 */
public class ExceptionCause {

    static class OrderException extends RuntimeException {
        OrderException(String message, Throwable cause) { super(message, cause); }
    }

    static int quantity(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new OrderException("invalid quantity: " + text, e);
        }
    }

    public static void main(String[] args) {
        try {
            quantity("ten");
        } catch (OrderException e) {
            System.out.println(e.getMessage());
            System.out.println("cause: " + e.getCause());
        }
    }
}
