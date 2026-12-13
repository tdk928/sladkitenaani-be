package bg.sladkitenaani.notify;

import bg.sladkitenaani.config.AppProperties;
import bg.sladkitenaani.order.CustomerOrder;
import bg.sladkitenaani.order.DeliveryCopy;
import bg.sladkitenaani.order.OrderItem;
import bg.sladkitenaani.order.OrderStatus;
import bg.sladkitenaani.time.ShopDates;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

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
				Доставка с: %s
				За дата: %s
				Общо: %s €
				""".formatted(
				order.getOrderNumber(),
				order.getFirstName(),
				order.getLastName(),
				order.getPhone(),
				order.getCity(),
				order.getAddress(),
				DeliveryCopy.carrier(order.getDeliveryMethod()),
				ShopDates.format(order.getReadyOn()),
				money(order.getTotal()));
		log.info("Order placed {}\n{}", order.getOrderNumber(), body);
		sendText(properties.mail().adminTo(), "Нова поръчка " + order.getOrderNumber(), body);
	}

	public void orderStatusChanged(CustomerOrder order) {
		log.info("Order {} is now {}", order.getOrderNumber(), order.getStatus());
		if (order.getStatus() != OrderStatus.CONFIRMED || order.getEmail() == null || order.getEmail().isBlank()) {
			return;
		}
		order.getItems().size();
		sendHtml(
				order.getEmail(),
				"Поръчка " + order.getOrderNumber() + " е потвърдена",
				customerConfirmedHtml(order));
	}

	private String customerConfirmedHtml(CustomerOrder order) {
		Collator bulgarian = Collator.getInstance(Locale.forLanguageTag("bg"));
		StringBuilder rows = new StringBuilder();
		BigDecimal sweets = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		for (OrderItem item : order.getItems().stream()
				.sorted(Comparator
						.comparing(OrderItem::getProductName, bulgarian)
						.thenComparing(item -> item.getId() == null ? "" : item.getId().toString()))
				.toList()) {
			BigDecimal line = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP);
			sweets = sweets.add(line);
			rows.append("""
					<tr>
					  <td style="padding:10px 12px;border-bottom:1px solid #eadfce;">%s</td>
					  <td style="padding:10px 12px;border-bottom:1px solid #eadfce;text-align:center;">%d</td>
					  <td style="padding:10px 12px;border-bottom:1px solid #eadfce;text-align:right;">%s €</td>
					  <td style="padding:10px 12px;border-bottom:1px solid #eadfce;text-align:right;">%s €</td>
					</tr>
					""".formatted(
					esc(item.getProductName()),
					item.getQuantity(),
					money(item.getUnitPrice()),
					money(line)));
		}
		String how = DeliveryCopy.how(order.getDeliveryMethod());
		String howRow = how.isBlank()
				? ""
				: """
				<tr>
				  <td style="padding:8px 0;color:#6d5a45;">Как ще се достави</td>
				  <td style="padding:8px 0;text-align:right;font-weight:600;">%s</td>
				</tr>
				""".formatted(esc(how));
		return """
				<!DOCTYPE html>
				<html lang="bg">
				<body style="margin:0;padding:0;background:#f4efe6;font-family:Georgia,'Times New Roman',serif;color:#241910;">
				  <div style="max-width:560px;margin:24px auto;padding:28px 24px;background:#fffaf3;border:1px solid #e4d7c4;border-radius:18px;">
				    <p style="margin:0 0 6px;color:#1d3b32;font-size:13px;letter-spacing:0.08em;text-transform:uppercase;">Сладките на Ани</p>
				    <h1 style="margin:0 0 14px;font-size:28px;line-height:1.15;color:#1d3b32;">Поръчката е потвърдена</h1>
				    <p style="margin:0 0 18px;font-size:16px;line-height:1.5;">
				      Здравейте, %s! Това писмо идва от
				      <a href="https://sladkitenaani.com" style="color:#1d3b32;font-weight:600;">sladkitenaani.com</a>.
				      Поръчка <strong>%s</strong> е приета и ще бъде приготвена с грижа.
				    </p>
				    <table style="width:100%%;border-collapse:collapse;font-family:Arial,Helvetica,sans-serif;font-size:14px;">
				      <thead>
				        <tr style="background:#efe4d4;color:#5a4632;">
				          <th style="padding:10px 12px;text-align:left;">Сладка</th>
				          <th style="padding:10px 12px;text-align:center;">Брой</th>
				          <th style="padding:10px 12px;text-align:right;">Цена</th>
				          <th style="padding:10px 12px;text-align:right;">Сума</th>
				        </tr>
				      </thead>
				      <tbody>
				        %s
				      </tbody>
				    </table>
				    <table style="width:100%%;border-collapse:collapse;margin-top:14px;font-family:Arial,Helvetica,sans-serif;font-size:14px;">
				      <tr>
				        <td style="padding:6px 0;color:#6d5a45;">Сладки</td>
				        <td style="padding:6px 0;text-align:right;">%s €</td>
				      </tr>
				      <tr>
				        <td style="padding:6px 0;color:#6d5a45;">Доставка</td>
				        <td style="padding:6px 0;text-align:right;">%s €</td>
				      </tr>
				      <tr>
				        <td style="padding:10px 0 0;font-size:16px;font-weight:700;color:#1d3b32;">Общо</td>
				        <td style="padding:10px 0 0;text-align:right;font-size:16px;font-weight:700;color:#1d3b32;">%s €</td>
				      </tr>
				    </table>
				    <table style="width:100%%;border-collapse:collapse;margin-top:18px;padding-top:8px;border-top:1px solid #eadfce;font-family:Arial,Helvetica,sans-serif;font-size:14px;">
				      <tr>
				        <td style="padding:8px 0;color:#6d5a45;">Къде ще се остави</td>
				        <td style="padding:8px 0;text-align:right;font-weight:600;">%s</td>
				      </tr>
				      %s
				      <tr>
				        <td style="padding:8px 0;color:#6d5a45;">Кога ще се достави</td>
				        <td style="padding:8px 0;text-align:right;font-weight:600;">%s</td>
				      </tr>
				    </table>
				    <p style="margin:22px 0 0;font-size:13px;line-height:1.45;color:#6d5a45;">
				      Ако имаш въпрос, пиши ни през сайта или ни се обади от страницата Контакти.
				    </p>
				  </div>
				</body>
				</html>
				""".formatted(
				esc(order.getFirstName()),
				esc(order.getOrderNumber()),
				rows,
				money(sweets),
				money(order.getDeliveryFee()),
				money(order.getTotal()),
				esc(DeliveryCopy.destination(order)),
				howRow,
				esc(ShopDates.format(order.getReadyOn())));
	}

	private void sendText(String to, String subject, String body) {
		if (!ready(to)) {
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

	private void sendHtml(String to, String subject, String body) {
		if (!ready(to)) {
			return;
		}
		JavaMailSender sender = mailSender.getIfAvailable();
		if (sender == null) {
			log.warn("Mail is enabled but spring.mail.host is not set. Skipped: {}", subject);
			return;
		}
		try {
			MimeMessage message = sender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
			helper.setFrom(properties.mail().from());
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(body, true);
			sender.send(message);
		}
		catch (MessagingException | RuntimeException ex) {
			log.warn("Писмото не тръгна: {}", subject, ex);
		}
	}

	private boolean ready(String to) {
		return properties.mail().enabled() && to != null && !to.isBlank();
	}

	private static String money(BigDecimal value) {
		return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}

	private static String esc(String value) {
		if (value == null || value.isBlank()) {
			return "";
		}
		return value
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;");
	}
}
