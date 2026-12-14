package bg.sladkitenaani.order;

public final class DeliveryCopy {

	private DeliveryCopy() {
	}

	public static String carrier(DeliveryMethod method) {
		return switch (method) {
			case ADDRESS -> "лично вземане от адрес в Ямбол";
			case ECONT_ADDRESS, ECONT_OFFICE -> "Еконт";
			case SPEEDY_ADDRESS, SPEEDY_OFFICE -> "Спиди";
		};
	}

	public static String destination(CustomerOrder order) {
		if (order.getDeliveryMethod() == DeliveryMethod.ADDRESS) {
			return "лично вземане от адрес в Ямбол";
		}
		return order.getAddress() == null ? "" : order.getAddress();
	}

	public static String how(DeliveryMethod method) {
		if (method == DeliveryMethod.ADDRESS) {
			return "";
		}
		return carrier(method);
	}
}
