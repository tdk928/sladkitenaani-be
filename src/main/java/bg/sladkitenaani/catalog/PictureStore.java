package bg.sladkitenaani.catalog;

import bg.sladkitenaani.config.AppProperties;
import bg.sladkitenaani.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class PictureStore {

	static final String DEFAULT_URL = "/api/media/default.svg";

	private final Path directory;

	public PictureStore(AppProperties properties) throws IOException {
		this.directory = Path.of(properties.media().directory()).toAbsolutePath().normalize();
		Files.createDirectories(directory);
	}

	public String store(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Снимката е празна.");
		}
		try (InputStream input = file.getInputStream()) {
			byte[] jpeg = PictureShrink.jpeg(input);
			String name = sha256(jpeg) + ".jpg";
			Path target = directory.resolve(name);
			if (!Files.exists(target)) {
				Files.write(target, jpeg);
			}
			return "/api/media/" + name;
		}
		catch (IOException | UncheckedIOException exception) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Снимката не се прочете.");
		}
	}

	public Path file(String name) {
		if (!name.matches("[a-f0-9]{64}\\.jpg")) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Няма такава снимка.");
		}
		Path file = directory.resolve(name).normalize();
		if (!file.startsWith(directory) || !Files.isRegularFile(file)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Няма такава снимка.");
		}
		return file;
	}

	private static String sha256(byte[] bytes) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
		}
		catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException(exception);
		}
	}
}
