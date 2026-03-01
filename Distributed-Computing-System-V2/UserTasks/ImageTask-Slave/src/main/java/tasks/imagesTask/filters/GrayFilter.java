package tasks.imagesTask.filters;

import java.awt.image.BufferedImage;
import java.awt.Color;

public class GrayFilter implements FilterInterface {
    @Override
    public BufferedImage apply(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, image.getType());

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                Color c = new Color(image.getRGB(i, j));
                // Formule de luminosité standard
                int gray = (int) (c.getRed() * 0.299 + c.getGreen() * 0.587 + c.getBlue() * 0.114);
                Color newColor = new Color(gray, gray, gray);
                result.setRGB(i, j, newColor.getRGB());
            }
        }
        return result;
    }
}