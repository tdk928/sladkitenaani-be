package bg.sladkitenaani.office;

import bg.sladkitenaani.config.AppProperties;
import bg.sladkitenaani.order.DeliveryMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OfficeSync {

	private static final Logger log = LoggerFactory.getLogger(OfficeSync.class);

	private final AppProperties properties;
	private final CourierClients clients;
	private final OfficeCatalog catalog;

	public OfficeSync(AppProperties properties, CourierClients clients, OfficeCatalog catalog) {
		this.properties = properties;
		this.clients = clients;
		this.catalog = catalog;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void refreshAfterStartup() {
		if (!properties.offices().syncOnStartup()) {
			return;
		}
		Thread.startVirtualThread(this::refresh);
	}

	private void refresh() {
		load(DeliveryMethod.ECONT_OFFICE, clients::econt);
		load(DeliveryMethod.SPEEDY_OFFICE, clients::speedy);
	}

	private void load(DeliveryMethod courier, Source source) {
		try {
			catalog.replace(courier, source.fetch());
		}
		catch (RuntimeException exception) {
			log.warn("{} offices were not refreshed: {}", courier, exception.getMessage());
		}
	}

	@FunctionalInterface
	private interface Source {
		java.util.List<OfficeDraft> fetch();
	}
}
