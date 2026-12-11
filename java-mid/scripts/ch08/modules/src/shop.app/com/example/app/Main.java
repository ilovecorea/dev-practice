package com.example.app;

import com.example.discount.Discount;

public class Main {
    public static void main(String[] args) {
        System.out.println("VIP 10000원 -> " + Discount.apply(10_000, "VIP") + "원");
    }
}
