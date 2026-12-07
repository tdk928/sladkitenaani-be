package bg.sladkitenaani.catalog;

import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

public final class PictureShrink {

	static final int MAX_EDGE = 1600;
	static final int MAX_BYTES = 200 * 1024;

	private PictureShrink() {
	}

	public static byte[] jpeg(InputStream source) throws IOException {
		BufferedImage read = Thumbnails.of(source).scale(1).useExifOrientation(true).asBufferedImage();
		BufferedImage fitted = fitEdge(read, MAX_EDGE);
		byte[] bytes = encode(fitted, 0.82f);
		float quality = 0.82f;
		while (bytes.length > MAX_BYTES && quality > 0.46f) {
			quality -= 0.08f;
			bytes = encode(fitted, quality);
		}
		while (bytes.length > MAX_BYTES && Math.max(fitted.getWidth(), fitted.getHeight()) > 720) {
			fitted = fitEdge(fitted, (int) Math.round(Math.max(fitted.getWidth(), fitted.getHeight()) * 0.85));
			bytes = encode(fitted, 0.7f);
		}
		return bytes;
	}

	private static BufferedImage fitEdge(BufferedImage source, int edge) {
		int longest = Math.max(source.getWidth(), source.getHeight());
		if (longest <= edge) {
			return opaque(source);
		}
		double scale = edge / (double) longest;
		try {
			return opaque(Thumbnails.of(source).scale(scale).asBufferedImage());
		}
		catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}

	private static BufferedImage opaque(BufferedImage source) {
		if (source.getType() == BufferedImage.TYPE_INT_RGB) {
			return source;
		}
		BufferedImage rgb = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = rgb.createGraphics();
		graphics.setColor(Color.WHITE);
		graphics.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
		graphics.drawImage(source, 0, 0, null);
		graphics.dispose();
		return rgb;
	}

	private static byte[] encode(BufferedImage image, float quality) throws IOException {
		ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
		ImageWriteParam param = writer.getDefaultWriteParam();
		param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
		param.setCompressionQuality(quality);
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		try (MemoryCacheImageOutputStream stream = new MemoryCacheImageOutputStream(output)) {
			writer.setOutput(stream);
			writer.write(null, new IIOImage(image, null, null), param);
		}
		finally {
			writer.dispose();
		}
		return output.toByteArray();
	}
}
