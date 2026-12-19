package bg.sladkitenaani.order;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliveryCopyTest {

	@Test
	void yambolUsesHandDelivery() {
		CustomerOrder order = new CustomerOrder();
		order.setDeliveryMethod(DeliveryMethod.ADDRESS);
		order.setAddress("ул. Марица 1");
		assertEquals("лично вземане от адрес в Ямбол", DeliveryCopy.carrier(DeliveryMethod.ADDRESS));
		assertEquals("лично вземане от адрес в Ямбол", DeliveryCopy.destination(order));
		assertEquals("", DeliveryCopy.how(DeliveryMethod.ADDRESS));
	}

	@Test
	void econtOfficeUsesCourierNameAndAddress() {
		CustomerOrder order = new CustomerOrder();
		order.setDeliveryMethod(DeliveryMethod.ECONT_OFFICE);
		order.setAddress("Офис Център, бул. България 12");
		assertEquals("Еконт", DeliveryCopy.carrier(DeliveryMethod.ECONT_OFFICE));
		assertEquals("Офис Център, бул. България 12", DeliveryCopy.destination(order));
		assertEquals("Еконт", DeliveryCopy.how(DeliveryMethod.ECONT_OFFICE));
	}
}
