package bg.sladkitenaani.notify;

import bg.sladkitenaani.config.AppProperties;
import bg.sladkitenaani.order.CustomerOrder;
import bg.sladkitenaani.order.OrderStatus;
import bg.sladkitenaani.time.ShopDates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class OrderNotifier {

	private static final Logger log = LoggerFactory.getLogger(OrderNotifier.class);

	private final AppProperties properties;
	private final ObjectProvider<JavaMailSender> mailSender;

	public OrderNotifier(AppProperties properties, ObjectProvider<JavaMailSender> mailSender) {
		this.properties = properties;
		this.mailSender = mailSender;
	}

	public void orderPlaced(CustomerOrder order) {
		String body = """
				Нова поръчка %s
				Клиент: %s %s
				Телефон: %s
				Град: %s
				Адрес: %s
				За дата: %s
				Общо: %s €
				""".formatted(
				order.getOrderNumber(),
				order.getFirstName(),
				order.getLastName(),
				order.getPhone(),
				order.getCity(),
				order.getAddress(),
				ShopDates.format(order.getReadyOn()),
				order.getTotal());
		log.info("Order placed {}\n{}", order.getOrderNumber(), body);
		send(properties.mail().adminTo(), "Нова поръчка " + order.getOrderNumber(), body);
	}

	public void orderStatusChanged(CustomerOrder order) {
		log.info("Order {} is now {}", order.getOrderNumber(), order.getStatus());
		if (order.getStatus() != OrderStatus.CONFIRMED || order.getEmail() == null) {
			return;
		}
		send(order.getEmail(), "Поръчка " + order.getOrderNumber() + " е потвърдена", """
				Здравейте, %s,
				поръчка %s е потвърдена и ще бъде приготвена за %s.
				""".formatted(order.getFirstName(), order.getOrderNumber(), ShopDates.format(order.getReadyOn())));
	}

	private void send(String to, String subject, String body) {
		if (!properties.mail().enabled() || to == null || to.isBlank()) {
			return;
		}
		JavaMailSender sender = mailSender.getIfAvailable();
		if (sender == null) {
			log.warn("Mail is enabled but spring.mail.host is not set. Skipped: {}", subject);
			return;
		}
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(properties.mail().from());
		message.setTo(to);
		message.setSubject(subject);
		message.setText(body);
		try {
			sender.send(message);
		}
		catch (RuntimeException ex) {
			log.warn("Писмото не тръгна: {}", subject, ex);
		}
	}
}
