package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Chỉ trả về view Thymeleaf; toàn bộ dữ liệu được nạp bằng AJAX gọi tới /graphql. */
@Controller
public class WebController {

	@GetMapping({ "/", "/home" })
	public String home() {
		return "home";
	}

	@GetMapping("/admin/products")
	public String products() {
		return "admin/products";
	}

	@GetMapping("/admin/categories")
	public String categories() {
		return "admin/categories";
	}
}
