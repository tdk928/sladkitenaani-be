package bg.sladkitenaani.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserAccount, UUID>, UserRepositoryCustom {

	Optional<UserAccount> findByEmailIgnoreCase(String email);

	Optional<UserAccount> findFirstByRole(Role role);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByPhone(String phone);
}
