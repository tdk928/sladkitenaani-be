package bg.sladkitenaani.catalog;

import java.math.BigDecimal;
import java.util.List;

public final class ProductDtos {

	private ProductDtos() {
	}

	public record ProductUpdate(
			String name,
			String description,
			BigDecimal price,
			String unitLabel,
			Occasion occasion,
			List<String> ingredients
	) {
	}

	public record ProductResponse(
			String id,
			String name,
			String description,
			BigDecimal price,
			String imageUrl,
			List<String> images,
			List<Integer> focus,
			String unitLabel,
			Occasion occasion,
			String ingredients
	) {
		public static ProductResponse from(Product product) {
			List<String> images = product.getImages().stream().map(ProductImage::getUrl).toList();
			List<Integer> focus = product.getImages().stream().map(ProductImage::getFocusY).toList();
			if (images.isEmpty()) {
				images = List.of(product.getImageUrl());
				focus = List.of(50);
			}
			return new ProductResponse(
					product.getId().toString(),
					product.getName(),
					product.getDescription(),
					product.getPrice(),
					images.getFirst(),
					images,
					focus,
					product.getUnitLabel(),
					product.getOccasion(),
					product.getIngredients());
		}
	}
}
