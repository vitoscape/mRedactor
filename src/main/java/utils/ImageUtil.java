package utils;

import org.jaudiotagger.tag.images.Artwork;
import org.jaudiotagger.tag.images.ArtworkFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ImageUtil {
	
	/** Максимальный размер стороны изображения для обложки */
	private static final int MAX_IMAGE_DIMENSION = 500;
	
	private static final List<String> IMAGE_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png");
	
	/**
	 * Find image in {@code files} and create {@code Artwork} from this image.
	 *
	 * @param files			files to search for {@code Artwork} in
	 * @return				{@code Artwork} from image in {@code files}
	 * @throws IOException	if there is no image in {@code files}
	 */
	public static Artwork findAndCreateArtworkFromFiles(File[] files) throws IOException {
		for (File file : files) {
			if (!file.isFile()) {
				continue;
			}
			
			try {
				StringBuilder extension = new StringBuilder();
				if (isImage(file, extension)) {
					File resizedImage = new File(file.getParentFile() + File.separator + "artwork." + extension);
					resizeIfLarge(file, resizedImage, extension.toString());
					return ArtworkFactory.createArtworkFromFile(resizedImage);
				}
			} catch (IOException _) {}
		}
		
		throw new IOException("No images in files");
	}
	
	/**
	 * Check if the {@code file} is image.
	 *
	 * @param file file to check
	 * @param imageExtension the image extension will be written into this parameter if the {@code file} is
	 * 		  image instance. Should be empty before calling
	 * @return {@code true} if the file is image and {@code false} if it is not image
	 */
	private static boolean isImage(File file, StringBuilder imageExtension) {
		String name = file.getName().toLowerCase();
		int dotIndex = name.lastIndexOf(".");
		
		if (dotIndex == -1) {
			return false;
		}
		
		String extension = name.substring(dotIndex + 1);
		if (IMAGE_EXTENSIONS.contains(extension)) {
			imageExtension.append(extension);
			return true;
		} else {
			return false;
		}
	}
	
	/**
	 * Resizes an image if any of its dimensions is greater then {@code MAX_IMAGE_DIMENSION}
	 *
	 * @param in the original image file
	 * @param out the file for the resized image
	 * @param extension the extension of the image file (without dot)
	 * @throws IOException if {@code in} cannot be read as image
	 */
	private static void resizeIfLarge(File in, File out, String extension) throws IOException {
		BufferedImage original = ImageIO.read(in);
		if (original == null) {
			throw new IOException("Cannot read an image");
		}
		
		var width = original.getWidth();
		var height = original.getHeight();
		
		if (width <= MAX_IMAGE_DIMENSION && height <= MAX_IMAGE_DIMENSION) {
			ImageIO.write(original, extension, out);
			return;
		}
		
		double scale = Math.min(
				(double) MAX_IMAGE_DIMENSION / width,
				(double) MAX_IMAGE_DIMENSION / height
		);
		
		int newWidth = (int) Math.round(scale * width);
		int newHeight = (int) Math.round(scale * height);
		
		BufferedImage resized = new BufferedImage(
				newWidth,
				newHeight,
				original.getType() == BufferedImage.TYPE_CUSTOM
						? BufferedImage.TYPE_INT_ARGB
						: original.getType()
		);
		
		redrawImage(original, resized, newWidth, newHeight);
		
		ImageIO.write(resized, extension, out);
	}
	
	/**
	 * Draws an image with new dimensions
	 *
	 * @param original the original image
	 * @param resized the resized image
	 * @param newWidth the width of the resized image
	 * @param newHeight the height of the resized image
	 */
	private static void redrawImage(BufferedImage original, BufferedImage resized, int newWidth, int newHeight) {
		Graphics2D graphics = resized.createGraphics();
		graphics.setRenderingHint(
				RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_BILINEAR
		);
		graphics.setRenderingHint(
				RenderingHints.KEY_RENDERING,
				RenderingHints.VALUE_RENDER_QUALITY
		);
		graphics.setRenderingHint(
				RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON
		);
		graphics.drawImage(original, 0, 0, newWidth, newHeight, null);
		graphics.dispose();
	}
}
