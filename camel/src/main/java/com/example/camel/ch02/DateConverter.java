package com.example.camel.ch02;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.apache.camel.Converter;
import org.apache.camel.TypeConverters;

// 전문의 날짜(yyyyMMdd)를 LocalDate로 바꾸는 타입 변환기
public class DateConverter implements TypeConverters {

    @Converter
    public static LocalDate toLocalDate(String text) {
        return LocalDate.parse(text, DateTimeFormatter.BASIC_ISO_DATE);
    }
}
