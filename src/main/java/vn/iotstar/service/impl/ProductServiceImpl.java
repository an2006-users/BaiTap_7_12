package vn.iotstar.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductInput;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.IProductService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements IProductService {

	private static final Set<String> SORT_FIELDS = Set.of("id", "title", "price", "quantity", "createDate");

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;

	@Override
	public List<Product> findAllOrderByPriceAsc() {
		return productRepository.findAllByOrderByPriceAsc();
	}

	@Override
	public List<Product> findByCategory(Long categoryId) {
		return productRepository.findByCategoryIdOrderByPriceAsc(categoryId);
	}

	@Override
	public Optional<Product> findById(Long id) {
		return productRepository.findById(id);
	}

	@Override
	public Page<Product> search(String keyword, Long categoryId, int page, int size, String sortBy, String direction) {
		String field = SORT_FIELDS.contains(sortBy) ? sortBy : "id";
		Sort.Direction dir = "ASC".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
		PageRequest pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 5 : size, Sort.by(dir, field));
		String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
		return productRepository.search(kw, categoryId, pageable);
	}

	@Override
	public long countByCategory(Long categoryId) {
		return productRepository.countByCategoryId(categoryId);
	}

	@Override
	@Transactional
	public Product create(ProductInput input) {
		Product p = new Product();
		apply(p, input);
		return productRepository.save(p);
	}

	@Override
	@Transactional
	public Product update(Long id, ProductInput input) {
		Product p = productRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy product id = " + id));
		String oldImages = p.getImages();
		apply(p, input);
		if (!StringUtils.hasText(input.images())) {
			p.setImages(oldImages); // giữ ảnh cũ
		}
		return productRepository.save(p);
	}

	@Override
	@Transactional
	public boolean delete(Long id) {
		if (!productRepository.existsById(id)) {
			return false;
		}
		productRepository.deleteById(id);
		return true;
	}

	private void apply(Product p, ProductInput in) {
		Category c = categoryRepository.findById(in.categoryId())
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy category id = " + in.categoryId()));
		p.setTitle(in.title().trim());
		p.setQuantity(in.quantity());
		p.setPrice(in.price());
		p.setDescription(in.description());
		p.setImages(in.images());
		p.setCategory(c);
	}
}
