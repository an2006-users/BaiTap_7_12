package vn.iotstar.graphql;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.PageResult;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@Controller
@RequiredArgsConstructor
public class CategoryGraphQLController {

	private final ICategoryService categoryService;
	private final IProductService productService;

	// ---------------- QUERY ----------------
	@QueryMapping
	public List<Category> categories() {
		return categoryService.findAll();
	}

	@QueryMapping
	public Category categoryById(@Argument Long id) {
		return categoryService.findById(id).orElse(null);
	}

	@QueryMapping
	public PageResult<Category> searchCategories(@Argument String keyword, @Argument int page, @Argument int size) {
		return PageResult.of(categoryService.search(keyword, page, size));
	}

	// ---------------- MUTATION ----------------
	@MutationMapping
	public Category createCategory(@Argument @Valid CategoryInput category) {
		return categoryService.create(category);
	}

	@MutationMapping
	public Category updateCategory(@Argument Long id, @Argument @Valid CategoryInput category) {
		return categoryService.update(id, category);
	}

	@MutationMapping
	public boolean deleteCategory(@Argument Long id) {
		return categoryService.delete(id);
	}

	// ---------------- FIELD RESOLVERS ----------------
	@SchemaMapping(typeName = "Category", field = "products")
	public List<Product> products(Category category) {
		return productService.findByCategory(category.getId());
	}

	@SchemaMapping(typeName = "Category", field = "productCount")
	public int productCount(Category category) {
		return (int) productService.countByCategory(category.getId());
	}
}
