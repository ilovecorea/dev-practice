package com.example.link.message;

/**
 * 3편 "필드와 레이아웃 정의"에서 만든다. 주석의 표기는 전문 규격서에서 쓰는 형식 표기다.
 * 9 는 숫자, X 는 문자, 괄호 안은 바이트 길이, V 는 전문에 넣지 않는 소수점의 위치다.
 */
// 전문 필드의 형식
public enum FieldType {
    NUMBER,   // 9(n)
    DECIMAL,  // 9(i)V9(f)
    DATETIME, // 9(14), yyyyMMddHHmmss
    TEXT      // X(n)
}
