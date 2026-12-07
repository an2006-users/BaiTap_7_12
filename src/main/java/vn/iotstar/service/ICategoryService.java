package vn.iotstar.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import vn.iotstar.entity.Category;
import vn.iotstar.model.CategoryInput;

public interface ICategoryService {
	List<Category> findAll();

	List<Category> findAllById(Collection<Long> ids);

	Optional<Category> findById(Long id);

	Page<Category> search(String keyword, int page, int size);

	Category create(CategoryInput input);

	Category update(Long id, CategoryInput input);

	boolean delete(Long id);
}
