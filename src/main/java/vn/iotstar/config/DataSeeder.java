package vn.iotstar.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

/** Thêm dữ liệu mẫu khi CSDL còn trống. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;

	@Override
	@Transactional
	public void run(String... args) {
		if (categoryRepository.count() > 0) {
			return;
		}
		Category laptop = categoryRepository.save(Category.builder().name("Laptop").images("https://picsum.photos/seed/laptop/300/200").build());
		Category phone = categoryRepository.save(Category.builder().name("Điện thoại").images("https://picsum.photos/seed/phone/300/200").build());
		Category acc = categoryRepository.save(Category.builder().name("Phụ kiện").images("https://picsum.photos/seed/acc/300/200").build());

		productRepository.saveAll(List.of(
				p("Laptop IBM W540", 10, 15_500_000, "Laptop 1", "laptop1", laptop),
				p("Laptop Dell XPS 13", 5, 32_990_000, "Ultrabook mỏng nhẹ", "laptop2", laptop),
				p("MacBook Air M3", 8, 27_490_000, "Chip Apple M3", "laptop3", laptop),
				p("Lenovo ThinkPad E14", 12, 18_900_000, "Laptop doanh nhân", "laptop4", laptop),
				p("iPhone 15", 20, 19_990_000, "Apple iPhone 15 128GB", "phone1", phone),
				p("Samsung Galaxy S24", 15, 17_490_000, "Samsung flagship", "phone2", phone),
				p("Xiaomi Redmi Note 13", 30, 4_890_000, "Giá rẻ cấu hình tốt", "phone3", phone),
				p("Chuột Logitech M331", 50, 350_000, "Chuột không dây yên tĩnh", "acc1", acc),
				p("Bàn phím cơ Akko 3068", 25, 1_290_000, "Bàn phím cơ 68 phím", "acc2", acc),
				p("Tai nghe Sony WH-1000XM5", 7, 7_990_000, "Chống ồn chủ động", "acc3", acc),
				p("Sạc Anker 65W", 40, 890_000, "Sạc nhanh GaN", "acc4", acc),
				p("Ốp lưng iPhone 15", 100, 150_000, "Ốp silicon", "acc5", acc)));
	}

	private Product p(String title, int qty, double price, String desc, String seed, Category c) {
		return Product.builder().title(title).quantity(qty).price(price).description(desc)
				.images("https://picsum.photos/seed/" + seed + "/300/200").category(c).build();
	}
}
