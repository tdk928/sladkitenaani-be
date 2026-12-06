package bg.sladkitenaani.order;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DeliveryController {

	private final DeliveryFare fares;

	public DeliveryController(DeliveryFare fares) {
		this.fares = fares;
	}

	@GetMapping("/api/delivery-quote")
	public DeliveryFare.QuoteView quote(@RequestParam(defaultValue = "") String city) {
		return fares.view(city);
	}
}
