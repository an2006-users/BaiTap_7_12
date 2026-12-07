package vn.iotstar.graphql;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.ProductInput;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@Controller
@RequiredArgsConstructor
public class ProductGraphQLController {

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final IProductService productService;
	private final ICategoryService categoryService;

	// ---------------- QUERY ----------------
	@QueryMapping
	public List<Product> productsSortedByPrice() {
		return productService.findAllOrderByPriceAsc();
	}

	@QueryMapping
	public List<Product> productsByCategory(@Argument Long categoryId) {
		return productService.findByCategory(categoryId);
	}

	@QueryMapping
	public Product productById(@Argument Long id) {
		return productService.findById(id).orElse(null);
	}

	@QueryMapping
	public PageResult<Product> searchProducts(@Argument String keyword, @Argument Long categoryId,
			@Argument int page, @Argument int size, @Argument String sortBy, @Argument String direction) {
		return PageResult.of(productService.search(keyword, categoryId, page, size, sortBy, direction));
	}

	// ---------------- MUTATION ----------------
	@MutationMapping
	public Product createProduct(@Argument @Valid ProductInput product) {
		return productService.create(product);
	}

	@MutationMapping
	public Product updateProduct(@Argument Long id, @Argument @Valid ProductInput product) {
		return productService.update(id, product);
	}

	@MutationMapping
	public boolean deleteProduct(@Argument Long id) {
		return productService.delete(id);
	}

	// ---------------- FIELD RESOLVERS ----------------
	/** Product.category: nạp category cho cả danh sách product trong 1 lần truy vấn (tránh N+1). */
	@BatchMapping
	public Map<Product, Category> category(List<Product> products) {
		List<Long> ids = products.stream().filter(p -> p.getCategory() != null)
				.map(p -> p.getCategory().getId()).distinct().toList();
		Map<Long, Category> byId = categoryService.findAllById(ids).stream()
				.collect(Collectors.toMap(Category::getId, Function.identity()));
		return products.stream().filter(p -> p.getCategory() != null)
				.collect(Collectors.toMap(Function.identity(), p -> byId.get(p.getCategory().getId())));
	}

	@SchemaMapping(typeName = "Product", field = "createDate")
	public String createDate(Product product) {
		return product.getCreateDate() == null ? null : product.getCreateDate().format(FMT);
	}
}
