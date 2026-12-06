package bg.sladkitenaani.order;

import bg.sladkitenaani.auth.AuthUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Tag(name = "Поръчки")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping("/orders")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Поръчка като гост или от логнат профил. Гост със същия телефон се закача към профила.")
	public OrderDtos.OrderView checkout(
			@AuthenticationPrincipal AuthUser current,
			@Valid @RequestBody OrderDtos.CheckoutRequest request) {
		return orderService.checkout(request, current);
	}

	@GetMapping("/orders/mine")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "История на поръчките, включително гост поръчки със същия телефон")
	public OrderDtos.HistoryResponse mine(@AuthenticationPrincipal AuthUser current) {
		return orderService.history(current);
	}

	@GetMapping("/admin/orders")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Всички поръчки за админа")
	public List<OrderDtos.OrderView> adminList() {
		return orderService.adminList();
	}

	@PatchMapping("/admin/orders/{id}/status")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Смяна на статус: PENDING, CONFIRMED, PREPARING, SHIPPED, COMPLETED, CANCELLED")
	public OrderDtos.OrderView updateStatus(@PathVariable UUID id, @Valid @RequestBody OrderDtos.StatusRequest request) {
		return orderService.updateStatus(id, request.status());
	}

	@PatchMapping("/admin/orders/{id}/ready-on")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Смяна на датата, за която сладките ще са готови")
	public OrderDtos.OrderView updateReadyOn(@PathVariable UUID id, @Valid @RequestBody OrderDtos.ReadyOnRequest request) {
		return orderService.updateReadyOn(id, request.readyOn());
	}

	@PatchMapping("/admin/orders/{id}/items")
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Смяна на продуктите и бройките в поръчката")
	public OrderDtos.OrderView updateItems(@PathVariable UUID id, @Valid @RequestBody OrderDtos.ItemsRequest request) {
		return orderService.updateItems(id, request.items());
	}
}
