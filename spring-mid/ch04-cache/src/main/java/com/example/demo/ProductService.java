package com.example.demo;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

// @Cacheable 은 조회할 때, @CachePut 은 값을 바꾼 뒤 캐시를 새 값으로 덮어쓸 때, @CacheEvict 는 캐시를 지울 때 쓴다.
@Service
public class ProductService {

	private final ProductRepository repository;

	public ProductService(ProductRepository repository) {
		this.repository = repository;
	}

	@Cacheable(cacheNames = "product", key = "#id")
	public Product find(Long id) {
		return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	// sync = true 는 캐시에 값이 없을 때 동시에 들어온 조회를 하나만 DB 로 보내려는 설정이다.
	// Redis 캐시에서는 CacheConfig 의 잠금 RedisCacheWriter 와 함께 써야 효과가 있다.
	@Cacheable(cacheNames = "productSync", key = "#id", sync = true)
	public Product findSync(Long id) {
		return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	// 같은 클래스 안에서 this.find() 로 호출하면 프록시를 거치지 않으므로 캐시가 동작하지 않는다.
	public Product findInternally(Long id) {
		return find(id);
	}

	@CachePut(cacheNames = "product", key = "#id")
	public Product changePrice(Long id, int price) {
		repository.updatePrice(id, price);
		return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	@CacheEvict(cacheNames = "product", key = "#id")
	public void evict(Long id) {
	}
}
