package bg.sladkitenaani.order;

import bg.sladkitenaani.user.UserAccount;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<CustomerOrder, UUID> {

	@EntityGraph(attributePaths = "items")
	@Query("""
			select distinct o from CustomerOrder o
			where o.user.id = :userId or o.phone = :phone
			order by o.createdAt desc, o.orderNumber desc
			""")
	List<CustomerOrder> findHistory(@Param("userId") UUID userId, @Param("phone") String phone);

	@EntityGraph(attributePaths = "items")
	@Query("select o from CustomerOrder o order by o.createdAt desc, o.orderNumber desc")
	List<CustomerOrder> findAllForAdmin();

	@Query("""
			select coalesce(sum(i.quantity), 0) from OrderItem i
			where i.order.user.id = :userId or i.order.phone = :phone
			""")
	long sumQuantity(@Param("userId") UUID userId, @Param("phone") String phone);

	@Query("select i.order.phone, coalesce(sum(i.quantity), 0) from OrderItem i group by i.order.phone")
	List<Object[]> sumQuantityByPhone();

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update CustomerOrder o set o.user = :user where o.user is null and o.phone = :phone")
	int attachUnassigned(@Param("user") UserAccount user, @Param("phone") String phone);

	@Query(value = "select nextval('order_number_seq')", nativeQuery = true)
	long nextOrderNumber();
}
