package tasks.imagesTask.filters;

import java.awt.image.BufferedImage;
import java.awt.Color;

public class BlueFilter implements FilterInterface {
    @Override
    public BufferedImage apply(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, image.getType());

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                Color c = new Color(image.getRGB(i, j));
                // On garde seulement le bleu, on met rouge et vert à 0
                Color newColor = new Color(0, 0, c.getBlue());
                result.setRGB(i, j, newColor.getRGB());
            }
        }
        return result;
    }
}