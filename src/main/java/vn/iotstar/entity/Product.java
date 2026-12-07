package vn.iotstar.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "Products")
public class Product implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 500, columnDefinition = "nvarchar(500)")
	private String title;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false)
	private double price;

	@Column(length = 2000, columnDefinition = "nvarchar(2000)")
	private String description;

	@Column(length = 500)
	private String images;

	private LocalDateTime createDate;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "categoryId")
	private Category category;

	@PrePersist
	void onCreate() {
		if (createDate == null) {
			createDate = LocalDateTime.now();
		}
	}
}
