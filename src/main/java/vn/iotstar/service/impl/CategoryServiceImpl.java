package vn.iotstar.service.impl;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.service.ICategoryService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements ICategoryService {

	private final CategoryRepository categoryRepository;

	@Override
	public List<Category> findAll() {
		return categoryRepository.findAll(Sort.by("name"));
	}

	@Override
	public List<Category> findAllById(Collection<Long> ids) {
		return categoryRepository.findAllById(ids);
	}

	@Override
	public Optional<Category> findById(Long id) {
		return categoryRepository.findById(id);
	}

	@Override
	public Page<Category> search(String keyword, int page, int size) {
		PageRequest pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 5 : size, Sort.by("id").descending());
		String kw = StringUtils.hasText(keyword) ? keyword.trim() : "";
		return categoryRepository.findByNameContainingIgnoreCase(kw, pageable);
	}

	@Override
	@Transactional
	public Category create(CategoryInput input) {
		String name = input.name().trim();
		if (categoryRepository.findByNameIgnoreCase(name).isPresent()) {
			throw new IllegalArgumentException("Category '" + name + "' đã tồn tại");
		}
		Category c = Category.builder().name(name).images(input.images()).build();
		return categoryRepository.save(c);
	}

	@Override
	@Transactional
	public Category update(Long id, CategoryInput input) {
		Category c = categoryRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy category id = " + id));
		String name = input.name().trim();
		categoryRepository.findByNameIgnoreCase(name).filter(o -> !o.getId().equals(id)).ifPresent(o -> {
			throw new IllegalArgumentException("Category '" + name + "' đã tồn tại");
		});
		c.setName(name);
		// giữ ảnh cũ nếu không truyền ảnh mới
		if (StringUtils.hasText(input.images())) {
			c.setImages(input.images());
		}
		return categoryRepository.save(c);
	}

	@Override
	@Transactional
	public boolean delete(Long id) {
		if (!categoryRepository.existsById(id)) {
			return false;
		}
		// cascade = ALL: xóa luôn các product thuộc category
		categoryRepository.deleteById(id);
		return true;
	}
}
