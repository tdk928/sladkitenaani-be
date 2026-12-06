package bg.sladkitenaani.catalog;

import bg.sladkitenaani.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

	private final ProductRepository products;

	public ProductService(ProductRepository products) {
		this.products = products;
	}

	@Transactional(readOnly = true)
	public List<ProductDtos.ProductResponse> list(Occasion occasion) {
		List<Product> found = occasion == null
				? products.findByActiveTrueOrderBySortOrderAscNameAsc()
				: products.findByActiveTrueAndOccasionOrderBySortOrderAscNameAsc(occasion);
		return found.stream().map(ProductDtos.ProductResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public ProductDtos.ProductResponse get(UUID id) {
		Product product = products.findById(id)
				.filter(Product::isActive)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такъв продукт."));
		return ProductDtos.ProductResponse.from(product);
	}

	@Transactional
	public ProductDtos.ProductResponse create(ProductDtos.ProductRequest request) {
		Product product = new Product();
		apply(product, request);
		product.setActive(true);
		product.setSortOrder(products.findAll().size() + 1);
		return ProductDtos.ProductResponse.from(products.save(product));
	}

	@Transactional
	public void deactivate(UUID id) {
		Product product = products.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такъв продукт."));
		product.setActive(false);
	}

	private static void apply(Product product, ProductDtos.ProductRequest request) {
		product.setName(request.name().trim());
		product.setDescription(request.description().trim());
		product.setPrice(request.price());
		product.setImageUrl(request.imageUrl().trim());
		product.setUnitLabel(request.unitLabel().trim());
		product.setOccasion(request.occasion());
		product.setIngredients(request.ingredients().trim());
	}
}
