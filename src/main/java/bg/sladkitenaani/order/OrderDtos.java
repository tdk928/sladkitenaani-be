package bg.sladkitenaani.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import bg.sladkitenaani.time.ShopDates;

import java.math.BigDecimal;
import java.text.Collator;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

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
			@NotBlank @Size(max = 80) String lastName,
			@NotBlank @Size(max = 40) String phone,
			@Size(max = 255) String email,
			@NotBlank @Size(max = 120) String city,
			@Size(max = 1000) String address,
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

	public record ReadyOnRequest(@NotNull LocalDate readyOn) {
	}

	public record ItemChange(
			@Size(max = 40) String itemId,
			@Size(max = 40) String productId,
			@Min(1) @Max(99) int quantity
	) {
	}

	public record ItemsRequest(@NotEmpty List<@Valid ItemChange> items) {
	}

	public record ItemView(String id, String productId, String productName, BigDecimal unitPrice, int quantity) {
	}

	public record OrderView(
			String id,
			String orderNumber,
			OrderStatus status,
			boolean placedAsGuest,
			String firstName,
			String lastName,
			String phone,
			String email,
			String city,
			String address,
			DeliveryMethod deliveryMethod,
			String officeName,
			String readyOn,
			String note,
			BigDecimal total,
			BigDecimal deliveryFee,
			int itemCount,
			int customerCookieCount,
			List<ItemView> items,
			String createdAt
	) {
		public static OrderView from(CustomerOrder order, int customerCookieCount) {
			Collator bulgarian = Collator.getInstance(Locale.forLanguageTag("bg"));
			List<ItemView> items = order.getItems().stream()
					.sorted(Comparator
							.comparing(OrderItem::getProductName, bulgarian)
							.thenComparing(item -> item.getId() == null ? "" : item.getId().toString()))
					.map(item -> new ItemView(
							item.getId().toString(),
							item.getProduct() == null ? null : item.getProduct().getId().toString(),
							item.getProductName(),
							item.getUnitPrice(),
							item.getQuantity()))
					.toList();
			int count = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
			return new OrderView(
					order.getId().toString(),
					order.getOrderNumber(),
					order.getStatus(),
					order.isPlacedAsGuest(),
					order.getFirstName(),
					order.getLastName(),
					order.getPhone(),
					order.getEmail(),
					order.getCity(),
					order.getAddress(),
					order.getDeliveryMethod(),
					order.getOfficeName(),
					ShopDates.format(order.getReadyOn()),
					order.getNote(),
					order.getTotal(),
					order.getDeliveryFee(),
					count,
					customerCookieCount,
					items,
					ShopDates.format(order.getCreatedAt()));
		}
	}

	public record HistoryResponse(int totalCookies, List<OrderView> orders) {
	}
}
