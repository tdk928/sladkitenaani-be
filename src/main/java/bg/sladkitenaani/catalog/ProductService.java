package bg.sladkitenaani.catalog;

import bg.sladkitenaani.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductService {

	private final ProductRepository products;
	private final PictureStore pictures;

	public ProductService(ProductRepository products, PictureStore pictures) {
		this.products = products;
		this.pictures = pictures;
	}

	@Transactional(readOnly = true)
	public List<ProductDtos.ProductResponse> list(Occasion occasion) {
		List<Product> found = occasion == null
				? products.findByDeletedOnIsNullOrderBySortOrderAscNameAsc()
				: products.findByDeletedOnIsNullAndOccasionOrderBySortOrderAscNameAsc(occasion);
		return found.stream().map(ProductDtos.ProductResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public ProductDtos.ProductResponse get(UUID id) {
		Product product = products.findById(id)
				.filter(Product::isListed)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такъв продукт."));
		return ProductDtos.ProductResponse.from(product);
	}

	@Transactional
	public ProductDtos.ProductResponse create(
			String name,
			String description,
			BigDecimal price,
			String unitLabel,
			Occasion occasion,
			List<String> ingredients,
			List<MultipartFile> photos) {
		Details details = details(name, description, price, unitLabel, occasion, ingredients);
		List<MultipartFile> files = photos == null ? List.of() : photos.stream().filter(file -> file != null && !file.isEmpty()).toList();
		if (files.size() > 8) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Най-много 8 снимки.");
		}
		List<String> urls = new ArrayList<>();
		for (MultipartFile file : files) {
			urls.add(pictures.store(file));
		}
		if (urls.isEmpty()) {
			urls.add(PictureStore.DEFAULT_URL);
		}
		Product product = new Product();
		apply(product, details);
		product.setImageUrl(urls.getFirst());
		product.setActive(true);
		product.setSortOrder(products.findAll().size() + 1);
		for (int index = 0; index < urls.size(); index++) {
			ProductImage image = new ProductImage();
			image.setUrl(urls.get(index));
			image.setPosition(index);
			image.setFocusY(50);
			product.addImage(image);
		}
		return ProductDtos.ProductResponse.from(products.save(product));
	}

	@Transactional
	public ProductDtos.ProductResponse update(
			UUID id,
			String name,
			String description,
			BigDecimal price,
			String unitLabel,
			Occasion occasion,
			List<String> ingredients) {
		Product product = products.findById(id)
				.filter(Product::isListed)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такъв продукт."));
		apply(product, details(name, description, price, unitLabel, occasion, ingredients));
		return ProductDtos.ProductResponse.from(products.save(product));
	}

	@Transactional
	public ProductDtos.ProductResponse replacePhotos(UUID id, List<String> keep, List<MultipartFile> photos, Integer focus) {
		Product product = products.findById(id)
				.filter(Product::isListed)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такъв продукт."));
		Map<String, Integer> previousFocus = new HashMap<>();
		for (ProductImage image : product.getImages()) {
			previousFocus.putIfAbsent(image.getUrl(), image.getFocusY());
		}
		List<String> owned = product.getImages().stream().map(ProductImage::getUrl).toList();
		List<String> urls = new ArrayList<>();
		if (keep != null) {
			for (String url : keep) {
				if (url == null || url.isBlank() || PictureStore.DEFAULT_URL.equals(url)) {
					continue;
				}
				if (!owned.contains(url)) {
					throw new ApiException(HttpStatus.BAD_REQUEST, "Снимката не е на този продукт.");
				}
				if (!urls.contains(url)) {
					urls.add(url);
				}
			}
		}
		List<MultipartFile> files = photos == null ? List.of() : photos.stream().filter(file -> file != null && !file.isEmpty()).toList();
		if (urls.size() + files.size() > 8) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Най-много 8 снимки.");
		}
		for (MultipartFile file : files) {
			urls.add(pictures.store(file));
		}
		if (urls.isEmpty()) {
			urls.add(PictureStore.DEFAULT_URL);
		}
		product.getImages().clear();
		products.saveAndFlush(product);
		int coverFocus = focus == null
				? previousFocus.getOrDefault(urls.getFirst(), 50)
				: Math.max(0, Math.min(100, focus));
		for (int index = 0; index < urls.size(); index++) {
			ProductImage image = new ProductImage();
			image.setUrl(urls.get(index));
			image.setPosition(index);
			image.setFocusY(index == 0 ? coverFocus : previousFocus.getOrDefault(urls.get(index), 50));
			product.addImage(image);
		}
		product.setImageUrl(urls.getFirst());
		return ProductDtos.ProductResponse.from(products.save(product));
	}

	@Transactional
	public void softDelete(UUID id) {
		Product product = products.findById(id)
				.filter(Product::isListed)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такъв продукт."));
		product.setDeletedOn(Instant.now());
		product.setActive(false);
	}

	private void apply(Product product, Details details) {
		product.setName(details.name());
		product.setDescription(details.description());
		product.setPrice(details.price());
		product.setUnitLabel(details.unitLabel());
		product.setOccasion(details.occasion());
		product.setIngredients(details.ingredients());
	}

	private static Details details(
			String name,
			String description,
			BigDecimal price,
			String unitLabel,
			Occasion occasion,
			List<String> ingredients) {
		String cleanName = required(name, 120, "Напишете име.");
		String cleanDescription = required(description, 500, "Напишете описание.");
		if (price == null || price.compareTo(new BigDecimal("0.01")) < 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Напишете цена.");
		}
		if (occasion == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Изберете повод.");
		}
		String label = unitLabel == null ? "" : unitLabel.trim();
		if (label.length() > 80) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Второто описание е твърде дълго.");
		}
		List<String> words = new ArrayList<>();
		if (ingredients != null) {
			for (String ingredient : ingredients) {
				if (ingredient != null && !ingredient.isBlank()) {
					words.add(ingredient.trim());
				}
			}
		}
		if (words.isEmpty()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Добавете поне едно нещо в състава.");
		}
		String composition = String.join(", ", words);
		if (composition.length() > 500) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Съставът е твърде дълъг.");
		}
		return new Details(cleanName, cleanDescription, price, label, occasion, composition);
	}

	private record Details(
			String name,
			String description,
			BigDecimal price,
			String unitLabel,
			Occasion occasion,
			String ingredients) {
	}

	private static String required(String value, int max, String message) {
		if (value == null || value.isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, message);
		}
		String trimmed = value.trim();
		if (trimmed.length() > max) {
			throw new ApiException(HttpStatus.BAD_REQUEST, message);
		}
		return trimmed;
	}
}
