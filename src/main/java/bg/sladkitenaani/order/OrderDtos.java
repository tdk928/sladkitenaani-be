package bg.sladkitenaani.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class OrderDtos {

	private OrderDtos() {
	}

	public record CheckoutItem(
			@NotNull String productId,
			@Min(1) @Max(99) int quantity
	) {
	}

	public record CheckoutRequest(
			@NotBlank @Size(max = 80) String firstName,
			@Size(max = 80) String middleName,
			@NotBlank @Size(max = 80) String lastName,
			@NotBlank @Size(max = 40) String phone,
			@Size(max = 255) String email,
			@NotBlank @Size(max = 120) String city,
			@NotBlank @Size(max = 240) String address,
			@NotNull DeliveryMethod deliveryMethod,
			@Size(max = 160) String officeName,
			@NotNull @Future(message = "Изберете бъдеща дата") LocalDate readyOn,
			@Size(max = 500) String note,
			boolean saveToProfile,
			@NotEmpty List<@Valid CheckoutItem> items
	) {
	}

	public record StatusRequest(@NotNull OrderStatus status) {
	}

	public record ItemView(String productName, BigDecimal unitPrice, int quantity) {
	}

	public record OrderView(
			String id,
			String orderNumber,
			OrderStatus status,
			boolean placedAsGuest,
			String firstName,
			String middleName,
			String lastName,
			String phone,
			String email,
			String city,
			String address,
			DeliveryMethod deliveryMethod,
			String officeName,
			LocalDate readyOn,
			String note,
			BigDecimal total,
			int itemCount,
			int customerCookieCount,
			List<ItemView> items,
			Instant createdAt
	) {
		public static OrderView from(CustomerOrder order, int customerCookieCount) {
			List<ItemView> items = order.getItems().stream()
					.map(item -> new ItemView(item.getProductName(), item.getUnitPrice(), item.getQuantity()))
					.toList();
			int count = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
			return new OrderView(
					order.getId().toString(),
					order.getOrderNumber(),
					order.getStatus(),
					order.isPlacedAsGuest(),
					order.getFirstName(),
					order.getMiddleName(),
					order.getLastName(),
					order.getPhone(),
					order.getEmail(),
					order.getCity(),
					order.getAddress(),
					order.getDeliveryMethod(),
					order.getOfficeName(),
					order.getReadyOn(),
					order.getNote(),
					order.getTotal(),
					count,
					customerCookieCount,
					items,
					order.getCreatedAt());
		}
	}

	public record HistoryResponse(int totalCookies, List<OrderView> orders) {
	}
}
