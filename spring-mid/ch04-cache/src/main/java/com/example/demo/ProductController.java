package com.example.demo;

import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// /stats 는 앱이 시작된 뒤의 DB 조회 횟수를 돌려준다.
@RestController
public class ProductController {

	private final ProductService service;
	private final ProductRepository repository;

	public ProductController(ProductService service, ProductRepository repository) {
		this.service = service;
		this.repository = repository;
	}

	@GetMapping("/products/{id}")
	public Product find(@PathVariable Long id) {
		return service.find(id);
	}

	@GetMapping("/products/{id}/sync")
	public Product findSync(@PathVariable Long id) {
		return service.findSync(id);
	}

	@GetMapping("/products/{id}/internal")
	public Product findInternally(@PathVariable Long id) {
		return service.findInternally(id);
	}

	@PutMapping("/products/{id}")
	public Product changePrice(@PathVariable Long id, @RequestParam int price) {
		return service.changePrice(id, price);
	}

	@DeleteMapping("/products/{id}/cache")
	public void evict(@PathVariable Long id) {
		service.evict(id);
	}

	@GetMapping("/stats")
	public Map<String, Integer> stats() {
		return Map.of("dbQueries", repository.queryCount());
	}
}
