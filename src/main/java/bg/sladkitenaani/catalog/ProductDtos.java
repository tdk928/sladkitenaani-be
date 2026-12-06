package bg.sladkitenaani.catalog;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class ProductDtos {

	private ProductDtos() {
	}

	public record ProductResponse(
			String id,
			String name,
			String description,
			BigDecimal price,
			String imageUrl,
			String unitLabel,
			Occasion occasion,
			String ingredients
	) {
		public static ProductResponse from(Product product) {
			return new ProductResponse(
					product.getId().toString(),
					product.getName(),
					product.getDescription(),
					product.getPrice(),
					product.getImageUrl(),
					product.getUnitLabel(),
					product.getOccasion(),
					product.getIngredients());
		}
	}

	public record ProductRequest(
			@NotBlank @Size(max = 120) String name,
			@NotBlank @Size(max = 500) String description,
			@NotNull @DecimalMin("0.01") BigDecimal price,
			@NotBlank @Size(max = 500) String imageUrl,
			@NotBlank @Size(max = 80) String unitLabel,
			@NotNull Occasion occasion,
			@NotBlank @Size(max = 500) String ingredients
	) {
	}
}
