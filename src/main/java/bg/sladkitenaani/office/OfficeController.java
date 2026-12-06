package bg.sladkitenaani.office;

import bg.sladkitenaani.order.DeliveryMethod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OfficeController {

	private final OfficeCatalog offices;

	public OfficeController(OfficeCatalog offices) {
		this.offices = offices;
	}

	@GetMapping("/offices")
	public List<OfficeView> offices(@RequestParam DeliveryMethod courier, @RequestParam String city) {
		return offices.list(courier, city).stream().map(OfficeView::from).toList();
	}

	public record OfficeView(String name, String city, String address) {
		static OfficeView from(CourierOffice office) {
			return new OfficeView(office.getName(), office.getCity(), office.getAddress());
		}
	}
}
