package bg.sladkitenaani.user;

import bg.sladkitenaani.phone.PhoneNormalizer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;

public class UserRepositoryImpl implements UserRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public Optional<UserAccount> findByPhoneFlexible(String rawPhone) {
		return entityManager.createQuery("""
						select u from UserAccount u
						where u.phone in :keys
						""", UserAccount.class)
				.setParameter("keys", PhoneNormalizer.lookupKeys(rawPhone))
				.getResultStream()
				.findFirst();
	}
}
