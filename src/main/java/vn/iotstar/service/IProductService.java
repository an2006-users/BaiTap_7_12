package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductInput;

public interface IProductService {
	List<Product> findAllOrderByPriceAsc();

	List<Product> findByCategory(Long categoryId);

	Optional<Product> findById(Long id);

	Page<Product> search(String keyword, Long categoryId, int page, int size, String sortBy, String direction);

	long countByCategory(Long categoryId);

	Product create(ProductInput input);

	Product update(Long id, ProductInput input);

	boolean delete(Long id);
}
