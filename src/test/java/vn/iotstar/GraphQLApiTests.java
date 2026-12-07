package vn.iotstar;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MSSQLServer;DB_CLOSE_DELAY=-1")
@AutoConfigureGraphQlTester
class GraphQLApiTests {

	@Autowired
	GraphQlTester tester;

	@Test
	void productsSortedByPriceAscending() {
		List<Double> prices = tester.document("{ productsSortedByPrice { price category { name } } }")
				.execute().path("productsSortedByPrice[*].price").entityList(Double.class).get();
		assertThat(prices).isNotEmpty().isSorted();
	}

	@Test
	void productsByCategoryOnlyReturnsThatCategory() {
		String catId = tester.document("{ categories { id name } }").execute()
				.path("categories[0].id").entity(String.class).get();
		List<String> catIds = tester.document("query($id: ID!) { productsByCategory(categoryId: $id) { category { id } } }")
				.variable("id", catId).execute().path("productsByCategory[*].category.id").entityList(String.class).get();
		assertThat(catIds).isNotEmpty().allMatch(catId::equals);
	}

	@Test
	void productCrudAndSearchWithPaging() {
		String catId = tester.document("{ categories { id } }").execute().path("categories[0].id").entity(String.class).get();
		Map<String, Object> input = Map.of("title", "Test SP Zeta", "quantity", 3, "price", 1234.0, "categoryId", catId);

		String id = tester.document("mutation($p: ProductInput!) { createProduct(product: $p) { id title } }")
				.variable("p", input).execute().path("createProduct.id").entity(String.class).get();

		tester.document("query { searchProducts(keyword: \"zeta\", page: 0, size: 5) { totalElements content { id } } }")
				.execute().path("searchProducts.totalElements").entity(Integer.class).isEqualTo(1);

		tester.document("mutation($id: ID!, $p: ProductInput!) { updateProduct(id: $id, product: $p) { title } }")
				.variable("id", id).variable("p", Map.of("title", "Test SP Zeta 2", "quantity", 1, "price", 99.0, "categoryId", catId))
				.execute().path("updateProduct.title").entity(String.class).isEqualTo("Test SP Zeta 2");

		tester.document("mutation($id: ID!) { deleteProduct(id: $id) }").variable("id", id)
				.execute().path("deleteProduct").entity(Boolean.class).isEqualTo(true);

		tester.document("query { searchProducts(page: 0, size: 5) { size totalPages content { id } } }")
				.execute().path("searchProducts.content").entityList(Object.class).hasSize(5);
	}

	@Test
	void categoryCrudAndDuplicateNameError() {
		String id = tester.document("mutation { createCategory(category: {name: \"Máy ảnh\"}) { id } }")
				.execute().path("createCategory.id").entity(String.class).get();

		tester.document("mutation { createCategory(category: {name: \"máy ảnh\"}) { id } }")
				.execute().errors().expect(e -> e.getMessage().contains("đã tồn tại")).verify();

		tester.document("query { searchCategories(keyword: \"ảnh\", page: 0, size: 2) { totalElements } }")
				.execute().path("searchCategories.totalElements").entity(Integer.class).isEqualTo(1);

		tester.document("mutation($id: ID!) { updateCategory(id: $id, category: {name: \"Camera\"}) { name } }")
				.variable("id", id).execute().path("updateCategory.name").entity(String.class).isEqualTo("Camera");

		tester.document("mutation($id: ID!) { deleteCategory(id: $id) }").variable("id", id)
				.execute().path("deleteCategory").entity(Boolean.class).isEqualTo(true);
	}
}
