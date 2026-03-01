package tasks.imagesTask;

import org.junit.jupiter.api.Test;
import tasks.imagesTask.utils.ImageUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImageCoordinatorTest {

    @Test
    void testSplitAndMerge() throws Exception {
        // 1. Charger une image de test (créée à la volée pour l'exemple)
        BufferedImage original = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        // Dessiner un truc dessus pour qu'elle ne soit pas vide
        original.getGraphics().fillRect(10, 10, 50, 50); 
        
        byte[] originalBytes = ImageUtils.imageToBytes(original, "png");

        // 2. Tester le SPLIT
        ImageCoordinator coordinator = new ImageCoordinator();
        int numParts = 4;
        List<Object> parts = coordinator.split(originalBytes, numParts);

        assertEquals(numParts, parts.size(), "Doit être découpé en 4 parties");

        // 3. Tester le MERGE
        byte[] mergedBytes = (byte[]) coordinator.merge(parts);
        BufferedImage mergedImage = ImageUtils.bytesToImage(mergedBytes);

        // 4. Vérifier que l'image reconstruite a la même taille
        assertEquals(original.getWidth(), mergedImage.getWidth());
        assertEquals(original.getHeight(), mergedImage.getHeight());
        
        // (Optionnel) Vérifier pixel par pixel si c'est identique
    }
}