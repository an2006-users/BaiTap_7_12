package vn.iotstar.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iotstar.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	// Tất cả product, giá từ thấp đến cao
	List<Product> findAllByOrderByPriceAsc();

	// Tất cả product của 1 category (giá tăng dần)
	List<Product> findByCategoryIdOrderByPriceAsc(Long categoryId);

	// Tìm kiếm theo tên (và category nếu có) + phân trang
	@Query("""
			SELECT p FROM Product p
			WHERE (:keyword IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
			  AND (:categoryId IS NULL OR p.category.id = :categoryId)
			""")
	Page<Product> search(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, Pageable pageable);

	long countByCategoryId(Long categoryId);
}
