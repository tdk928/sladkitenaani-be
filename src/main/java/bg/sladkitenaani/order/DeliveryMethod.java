package bg.sladkitenaani.order;

public enum DeliveryMethod {
	ADDRESS,
	ECONT_ADDRESS,
	SPEEDY_ADDRESS,
	ECONT_OFFICE,
	SPEEDY_OFFICE;

	public boolean toOffice() {
		return this == ECONT_OFFICE || this == SPEEDY_OFFICE;
	}

	public boolean toDoor() {
		return this == ADDRESS || this == ECONT_ADDRESS || this == SPEEDY_ADDRESS;
	}

	public boolean courierToAddress() {
		return this == ECONT_ADDRESS || this == SPEEDY_ADDRESS;
	}
}
