package bg.sladkitenaani.catalog;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Tag(name = "Продукти")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping("/products")
	@Operation(summary = "Активни сладки, по избор филтрирани по повод")
	public List<ProductDtos.ProductResponse> list(@RequestParam(required = false) Occasion occasion) {
		return productService.list(occasion);
	}

	@GetMapping("/products/{id}")
	@Operation(summary = "Една активна сладка")
	public ProductDtos.ProductResponse get(@PathVariable UUID id) {
		return productService.get(id);
	}

	@PostMapping(value = "/admin/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Нов продукт")
	public ProductDtos.ProductResponse create(
			@RequestParam String name,
			@RequestParam String description,
			@RequestParam BigDecimal price,
			@RequestParam(required = false) String unitLabel,
			@RequestParam Occasion occasion,
			@RequestParam List<String> ingredients,
			@RequestParam(required = false) List<MultipartFile> photos) {
		return productService.create(name, description, price, unitLabel, occasion, ingredients, photos);
	}

	@PatchMapping("/admin/products/{id}")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Променя полетата на продукт")
	public ProductDtos.ProductResponse update(@PathVariable UUID id, @RequestBody ProductDtos.ProductUpdate request) {
		return productService.update(
				id,
				request.name(),
				request.description(),
				request.price(),
				request.unitLabel(),
				request.occasion(),
				request.ingredients());
	}

	@PatchMapping(value = "/admin/products/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Сменя снимките на продукт")
	public ProductDtos.ProductResponse photos(
			@PathVariable UUID id,
			@RequestParam(required = false) List<String> keep,
			@RequestParam(required = false) List<MultipartFile> photos,
			@RequestParam(required = false) Integer focus) {
		return productService.replacePhotos(id, keep, photos, focus);
	}

	@DeleteMapping("/admin/products/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Изтрива продукта от витрината")
	public void softDelete(@PathVariable UUID id) {
		productService.softDelete(id);
	}
}
