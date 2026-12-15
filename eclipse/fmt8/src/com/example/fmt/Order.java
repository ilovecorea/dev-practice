package com.example.fmt;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class Order {
	private final List<String> items=new ArrayList<String>();

	public void add(String item){ if(item==null){throw new IllegalArgumentException("item");} items.add(item);}

	public int count() {
	return items.size();
	}

	public static void main(String[] args) {
		Order order = new Order(); order.add("pen"); order.add("note");
		System.out.println("count = " + order.count());
	}
}
