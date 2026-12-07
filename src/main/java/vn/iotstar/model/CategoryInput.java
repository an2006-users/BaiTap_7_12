package vn.iotstar.model;

import jakarta.validation.constraints.NotBlank;

public record CategoryInput(@NotBlank String name, String images) {
}
