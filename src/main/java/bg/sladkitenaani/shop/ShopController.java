package bg.sladkitenaani.shop;

import bg.sladkitenaani.config.AppProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

	private final AppProperties properties;

	public ShopController(AppProperties properties) {
		this.properties = properties;
	}

	@GetMapping
	public ShopView shop() {
		return new ShopView(properties.shop().phone());
	}

	public record ShopView(String phone) {
	}
}
