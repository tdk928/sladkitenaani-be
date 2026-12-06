package bg.sladkitenaani.office;

import bg.sladkitenaani.order.DeliveryMethod;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "courier_office")
public class CourierOffice {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private DeliveryMethod courier;

	@Column(name = "external_id", nullable = false, length = 40)
	private String externalId;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false, length = 120)
	private String city;

	@Column(name = "city_key", nullable = false, length = 120)
	private String cityKey;

	@Column(nullable = false, length = 400)
	private String address;

	public Long getId() {
		return id;
	}

	public DeliveryMethod getCourier() {
		return courier;
	}

	public void setCourier(DeliveryMethod courier) {
		this.courier = courier;
	}

	public String getExternalId() {
		return externalId;
	}

	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getCityKey() {
		return cityKey;
	}

	public void setCityKey(String cityKey) {
		this.cityKey = cityKey;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}
}
