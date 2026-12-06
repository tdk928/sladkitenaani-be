package bg.sladkitenaani.office;

import bg.sladkitenaani.order.DeliveryMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CourierOfficeRepository extends JpaRepository<CourierOffice, Long> {

	List<CourierOffice> findByCourier(DeliveryMethod courier);

	long countByCourier(DeliveryMethod courier);

	List<CourierOffice> findByCourierAndCityKeyOrderByNameAsc(DeliveryMethod courier, String cityKey);

	long countByCourierAndCityKey(DeliveryMethod courier, String cityKey);

	long countByCourierAndCityKeyStartingWith(DeliveryMethod courier, String cityKey);

	List<CourierOffice> findByCourierAndCityKeyStartingWithOrderByNameAsc(DeliveryMethod courier, String cityKey);

	@Modifying
	@Query("delete from CourierOffice office where office.courier = :courier and office.externalId not in :ids")
	void deleteByCourierAndExternalIdNotIn(@Param("courier") DeliveryMethod courier, @Param("ids") Collection<String> ids);
}
