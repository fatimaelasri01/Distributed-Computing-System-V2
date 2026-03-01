package tasks.imagesTask.filters;

import java.awt.image.BufferedImage;
import java.awt.Color;

public class SepiaFilter implements FilterInterface {
    @Override
    public BufferedImage apply(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, image.getType());

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                Color c = new Color(image.getRGB(i, j));
                int r = c.getRed();
                int g = c.getGreen();
                int b = c.getBlue();

                // Formule Sépia standard
                int tr = (int)(0.393*r + 0.769*g + 0.189*b);
                int tg = (int)(0.349*r + 0.686*g + 0.168*b);
                int tb = (int)(0.272*r + 0.534*g + 0.131*b);

                // Vérifier que ça ne dépasse pas 255
                if(tr > 255) tr = 255;
                if(tg > 255) tg = 255;
                if(tb > 255) tb = 255;

                result.setRGB(i, j, new Color(tr, tg, tb).getRGB());
            }
        }
        return result;
    }
}