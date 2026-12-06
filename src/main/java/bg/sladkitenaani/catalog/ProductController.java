package bg.sladkitenaani.catalog;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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

	@PostMapping("/admin/products")
	@ResponseStatus(HttpStatus.CREATED)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Нов продукт")
	public ProductDtos.ProductResponse create(@Valid @RequestBody ProductDtos.ProductRequest request) {
		return productService.create(request);
	}

	@DeleteMapping("/admin/products/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Скрива продукта от витрината")
	public void deactivate(@PathVariable UUID id) {
		productService.deactivate(id);
	}
}
