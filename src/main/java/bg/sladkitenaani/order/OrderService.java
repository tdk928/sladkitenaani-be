package bg.sladkitenaani.order;

import bg.sladkitenaani.auth.AuthUser;
import bg.sladkitenaani.catalog.Product;
import bg.sladkitenaani.catalog.ProductRepository;
import bg.sladkitenaani.notify.OrderNotifier;
import bg.sladkitenaani.phone.PhoneNormalizer;
import bg.sladkitenaani.user.UserAccount;
import bg.sladkitenaani.user.UserRepository;
import bg.sladkitenaani.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final ProductRepository products;
	private final UserRepository users;
	private final OrderNotifier notifier;

	public OrderService(OrderRepository orders, ProductRepository products, UserRepository users, OrderNotifier notifier) {
		this.orders = orders;
		this.products = products;
		this.users = users;
		this.notifier = notifier;
	}

	@Transactional
	public OrderDtos.OrderView checkout(OrderDtos.CheckoutRequest request, AuthUser current) {
		if (request.deliveryMethod() != DeliveryMethod.ADDRESS && (request.officeName() == null || request.officeName().isBlank())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Изберете офис на куриера.");
		}
		String phone = PhoneNormalizer.canonicalize(request.phone());
		CustomerOrder order = new CustomerOrder();
		order.setOrderNumber("SA-" + orders.nextOrderNumber());
		order.setFirstName(request.firstName().trim());
		order.setMiddleName(blankToNull(request.middleName()));
		order.setLastName(request.lastName().trim());
		order.setPhone(phone);
		order.setEmail(blankToNull(request.email()));
		order.setCity(request.city().trim());
		order.setAddress(request.address().trim());
		order.setDeliveryMethod(request.deliveryMethod());
		order.setOfficeName(blankToNull(request.officeName()));
		order.setReadyOn(request.readyOn());
		order.setNote(blankToNull(request.note()));
		order.setStatus(OrderStatus.PENDING);

		if (current != null) {
			UserAccount user = users.findById(current.id())
					.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Профилът вече не съществува."));
			order.setUser(user);
			order.setPlacedAsGuest(false);
			if (request.email() == null || request.email().isBlank()) {
				order.setEmail(user.getEmail());
			}
			if (request.saveToProfile()) {
				users.findByPhoneFlexible(phone)
						.filter(other -> !other.getId().equals(user.getId()))
						.ifPresent(other -> {
							throw new ApiException(HttpStatus.CONFLICT, "Този телефон вече е регистриран.");
						});
				user.setFirstName(order.getFirstName());
				user.setMiddleName(order.getMiddleName());
				user.setLastName(order.getLastName());
				user.setPhone(phone);
				user.setCity(order.getCity());
				user.setAddress(order.getAddress());
			}
		}
		else {
			order.setPlacedAsGuest(true);
			users.findByPhoneFlexible(phone).ifPresent(order::setUser);
		}

		BigDecimal total = BigDecimal.ZERO;
		for (OrderDtos.CheckoutItem line : request.items()) {
			UUID productId = parseId(line.productId());
			Product product = products.findById(productId)
					.filter(Product::isActive)
					.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Някой от продуктите вече не е наличен."));
			OrderItem item = new OrderItem();
			item.setProduct(product);
			item.setProductName(product.getName());
			item.setUnitPrice(product.getPrice());
			item.setQuantity(line.quantity());
			order.addItem(item);
			total = total.add(product.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
		}
		order.setTotal(total);
		orders.save(order);
		notifier.orderPlaced(order);
		return OrderDtos.OrderView.from(order, customerCookies(order));
	}

	@Transactional(readOnly = true)
	public OrderDtos.HistoryResponse history(AuthUser current) {
		UserAccount user = users.findById(current.id())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Профилът вече не съществува."));
		List<CustomerOrder> found = orders.findHistory(user.getId(), user.getPhone());
		int total = (int) orders.sumQuantity(user.getId(), user.getPhone());
		List<OrderDtos.OrderView> views = found.stream()
				.map(order -> OrderDtos.OrderView.from(order, total))
				.toList();
		return new OrderDtos.HistoryResponse(total, views);
	}

	@Transactional(readOnly = true)
	public List<OrderDtos.OrderView> adminList() {
		Map<String, Integer> byPhone = new HashMap<>();
		for (Object[] row : orders.sumQuantityByPhone()) {
			byPhone.put((String) row[0], ((Number) row[1]).intValue());
		}
		return orders.findAllForAdmin().stream()
				.map(order -> OrderDtos.OrderView.from(order, byPhone.getOrDefault(order.getPhone(), 0)))
				.toList();
	}

	@Transactional
	public OrderDtos.OrderView updateStatus(UUID id, OrderStatus status) {
		CustomerOrder order = orders.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такава поръчка."));
		order.setStatus(status);
		notifier.orderStatusChanged(order);
		return OrderDtos.OrderView.from(order, customerCookies(order));
	}

	private int customerCookies(CustomerOrder order) {
		UUID userId = order.getUser() == null ? new UUID(0, 0) : order.getUser().getId();
		return (int) orders.sumQuantity(userId, order.getPhone());
	}

	private static UUID parseId(String raw) {
		try {
			return UUID.fromString(raw);
		}
		catch (IllegalArgumentException exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Невалиден продукт.");
		}
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
