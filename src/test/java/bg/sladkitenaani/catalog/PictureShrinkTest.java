package bg.sladkitenaani.catalog;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PictureShrinkTest {

	@Test
	void largePhotoBecomesWebpUnderTheLimit() throws Exception {
		BufferedImage image = new BufferedImage(2400, 1800, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < image.getHeight(); y += 3) {
			for (int x = 0; x < image.getWidth(); x += 3) {
				image.setRGB(x, y, Color.HSBtoRGB((x * 0.001f + y * 0.002f) % 1f, 0.7f, 0.8f));
			}
		}
		ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
		ImageIO.write(image, "jpeg", jpeg);

		byte[] shrunk = PictureShrink.jpeg(new ByteArrayInputStream(jpeg.toByteArray()));

		assertTrue(shrunk.length <= PictureShrink.MAX_BYTES);
		assertTrue(shrunk.length > 8);
		assertTrue((shrunk[0] & 0xff) == 0xff && (shrunk[1] & 0xff) == 0xd8);
	}
}