package vn.iotstar.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductInput(
		@NotBlank String title,
		@PositiveOrZero int quantity,
		@NotNull @PositiveOrZero Double price,
		String description,
		String images,
		@NotNull Long categoryId) {
}
