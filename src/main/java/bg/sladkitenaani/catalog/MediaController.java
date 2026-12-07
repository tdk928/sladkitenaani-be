package bg.sladkitenaani.catalog;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
public class MediaController {

	private static final CacheControl CACHE = CacheControl.maxAge(Duration.ofSeconds(864000)).cachePublic();

	private final PictureStore pictures;

	public MediaController(PictureStore pictures) {
		this.pictures = pictures;
	}

	@GetMapping("/api/media/default.svg")
	public ResponseEntity<Resource> fallback() {
		return ResponseEntity.ok()
				.cacheControl(CACHE)
				.contentType(MediaType.valueOf("image/svg+xml"))
				.body(new ClassPathResource("media/default.svg"));
	}

	@GetMapping("/api/media/{name}")
	public ResponseEntity<Resource> photo(@PathVariable String name) {
		return ResponseEntity.ok()
				.cacheControl(CACHE)
				.contentType(MediaType.IMAGE_JPEG)
				.body(new FileSystemResource(pictures.file(name)));
	}
}
