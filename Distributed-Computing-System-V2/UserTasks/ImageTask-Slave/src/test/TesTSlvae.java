package tasks.imagesTask;

import org.junit.jupiter.api.Test;
import tasks.imagesTask.utils.ImageUtils;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class FilterFactoryTest {

    @Test
    void testGrayFilter() throws Exception {
        // 1. Créer une image rouge (10x10 pixels)
        BufferedImage redImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        for(int x=0; x<10; x++) {
            for(int y=0; y<10; y++) {
                redImage.setRGB(x, y, Color.RED.getRGB());
            }
        }
        byte[] inputBytes = ImageUtils.imageToBytes(redImage, "png");

        // 2. Exécuter le filtre via la Factory
        FilterFactory factory = new FilterFactory();
        byte[] resultBytes = (byte[]) factory.execute(inputBytes, "gray");

        // 3. Vérifier le résultat
        BufferedImage resultImage = ImageUtils.bytesToImage(resultBytes);
        Color pixelColor = new Color(resultImage.getRGB(0, 0));

        // En gris, R=G=B. Un rouge pur (255,0,0) devient gris sombre.
        assertEquals(pixelColor.getRed(), pixelColor.getGreen());
        assertEquals(pixelColor.getGreen(), pixelColor.getBlue());
        assertTrue(pixelColor.getRed() > 0, "L'image ne doit pas être noire");
        
        System.out.println("Test Gray Filter : Succès !");
    }
}