package bg.sladkitenaani.order;

import bg.sladkitenaani.auth.AuthUser;
import bg.sladkitenaani.catalog.Product;
import bg.sladkitenaani.catalog.ProductRepository;
import bg.sladkitenaani.notify.OrderNotifier;
import bg.sladkitenaani.office.CityNames;
import bg.sladkitenaani.office.OfficeCatalog;
import bg.sladkitenaani.phone.PhoneNormalizer;
import bg.sladkitenaani.time.ShopDates;
import bg.sladkitenaani.user.UserAccount;
import bg.sladkitenaani.user.UserRepository;
import bg.sladkitenaani.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final ProductRepository products;
	private final UserRepository users;
	private final OrderNotifier notifier;
	private final OfficeCatalog offices;
	private final DeliveryFare fares;

	public OrderService(
			OrderRepository orders,
			ProductRepository products,
			UserRepository users,
			OrderNotifier notifier,
			OfficeCatalog offices,
			DeliveryFare fares) {
		this.orders = orders;
		this.products = products;
		this.users = users;
		this.notifier = notifier;
		this.offices = offices;
		this.fares = fares;
	}

	@Transactional
	public OrderDtos.OrderView checkout(OrderDtos.CheckoutRequest request, AuthUser current) {
		DeliveryMethod delivery = request.deliveryMethod();
		String city = request.city().trim().replaceAll("\\s+", " ");
		if (!CityNames.cyrillic(city)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Напишете населеното място на кирилица.");
		}
		if (delivery.toOffice() && (request.officeName() == null || request.officeName().isBlank())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Изберете офис на куриера.");
		}
		BigDecimal deliveryFee = fares.fee(delivery, city);
		String phone = PhoneNormalizer.canonicalize(request.phone());
		String address = request.address() == null ? "" : request.address().trim();
		if (delivery.toOffice()) {
			var office = offices.requireOffice(delivery, city, request.officeName());
			String officeAddress = office.getAddress() == null ? "" : office.getAddress().trim();
			address = officeAddress.isBlank()
					? office.getName()
					: office.getName() + ", " + officeAddress;
		}
		else if (address.isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Напишете адрес за доставка.");
		}
		CustomerOrder order = new CustomerOrder();
		order.setOrderNumber("SA-" + orders.nextOrderNumber());
		order.setFirstName(request.firstName().trim());
		order.setLastName(request.lastName().trim());
		order.setPhone(phone);
		order.setEmail(blankToNull(request.email()));
		order.setCity(city);
		order.setAddress(address);
		order.setDeliveryMethod(delivery);
		order.setOfficeName(delivery.toOffice() ? blankToNull(request.officeName()) : null);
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
				user.setLastName(order.getLastName());
				user.setPhone(phone);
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
					.filter(Product::isListed)
					.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Някой от продуктите вече не е наличен."));
			OrderItem item = new OrderItem();
			item.setProduct(product);
			item.setProductName(product.getName());
			item.setUnitPrice(product.getPrice());
			item.setQuantity(line.quantity());
			order.addItem(item);
			total = total.add(product.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
		}
		order.setDeliveryFee(deliveryFee);
		if (total.compareTo(new BigDecimal("10.00")) < 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Минималната поръчка е 10 €.");
		}
		order.setTotal(total.add(deliveryFee));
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

	@Transactional
	public OrderDtos.OrderView updateReadyOn(UUID id, LocalDate readyOn) {
		if (readyOn.isBefore(LocalDate.now(ShopDates.SOFIA))) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Датата не може да е в миналото.");
		}
		CustomerOrder order = orders.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такава поръчка."));
		order.setReadyOn(readyOn);
		return OrderDtos.OrderView.from(order, customerCookies(order));
	}

	@Transactional
	public OrderDtos.OrderView updateItems(UUID id, List<OrderDtos.ItemChange> changes) {
		if (changes.isEmpty()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Поръчката трябва да има поне един продукт.");
		}
		CustomerOrder order = orders.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Няма такава поръчка."));
		Map<UUID, OrderItem> byId = new HashMap<>();
		for (OrderItem item : order.getItems()) {
			byId.put(item.getId(), item);
		}
		Set<UUID> kept = new HashSet<>();
		Set<UUID> seenProducts = new HashSet<>();
		for (OrderDtos.ItemChange change : changes) {
			boolean hasItem = change.itemId() != null && !change.itemId().isBlank();
			if (hasItem) {
				OrderItem item = byId.get(parseId(change.itemId()));
				if (item == null) {
					throw new ApiException(HttpStatus.BAD_REQUEST, "Продуктът не е в тази поръчка.");
				}
				if (!kept.add(item.getId())) {
					throw new ApiException(HttpStatus.BAD_REQUEST, "Продуктът е повторен.");
				}
				if (item.getProduct() != null && !seenProducts.add(item.getProduct().getId())) {
					throw new ApiException(HttpStatus.BAD_REQUEST, "Продуктът е повторен.");
				}
				item.setQuantity(change.quantity());
				continue;
			}
			if (change.productId() == null || change.productId().isBlank()) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "Изберете продукт.");
			}
			Product product = products.findById(parseId(change.productId()))
					.filter(Product::isListed)
					.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Някой от продуктите вече не е наличен."));
			if (!seenProducts.add(product.getId())) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "Този продукт вече е в поръчката.");
			}
			OrderItem item = new OrderItem();
			item.setProduct(product);
			item.setProductName(product.getName());
			item.setUnitPrice(product.getPrice());
			item.setQuantity(change.quantity());
			order.addItem(item);
		}
		List<OrderItem> removed = new ArrayList<>();
		for (OrderItem item : order.getItems()) {
			if (item.getId() != null && !kept.contains(item.getId())) {
				removed.add(item);
			}
		}
		order.getItems().removeAll(removed);
		BigDecimal goods = BigDecimal.ZERO;
		for (OrderItem item : order.getItems()) {
			goods = goods.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
		}
		order.setTotal(goods.add(order.getDeliveryFee()));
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
