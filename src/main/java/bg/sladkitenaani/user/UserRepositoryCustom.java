package bg.sladkitenaani.user;

import java.util.Optional;

public interface UserRepositoryCustom {

	Optional<UserAccount> findByPhoneFlexible(String rawPhone);
}
