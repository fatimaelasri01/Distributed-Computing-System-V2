package tasks.imagesTask;

import common.interfaces.JobCoordinator;
import tasks.imagesTask.utils.ImageUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class ImageCoordinator implements JobCoordinator {

    @Override
    public List<Object> split(Object data, int n) throws Exception {
        System.out.println("Splitting image into " + n + " parts.");
        
        byte[] imageBytes = (byte[]) data;
        BufferedImage image = ImageUtils.bytesToImage(imageBytes);

        List<Object> parts = new ArrayList<>();
        int height = image.getHeight();
        int width = image.getWidth();
        
        // Calcul de la hauteur de chaque bande
        int chunkHeight = height / n;
        int remainingHeight = height % n; // Le reste pour la dernière partie

        int currentY = 0;
        for (int i = 0; i < n; i++) {
            // La dernière partie prend le reste des pixels pour ne rien perdre
            int h = (i == n - 1) ? chunkHeight + remainingHeight : chunkHeight;

            // Découpage (crop)
            BufferedImage subImage = image.getSubimage(0, currentY, width, h);
            
            // Conversion en bytes pour l'envoi
            parts.add(ImageUtils.imageToBytes(subImage, "png"));
            
            currentY += h;
        }

        return parts;
    }

    @Override
    public Object merge(List<Object> results) throws Exception {
        System.out.println("Merging " + results.size() + " image parts.");

        List<BufferedImage> images = new ArrayList<>();
        int totalHeight = 0;
        int width = 0;

        // 1. Convertir tous les bytes reçus en Images et calculer la taille totale
        for (Object res : results) {
            byte[] partBytes = (byte[]) res;
            BufferedImage part = ImageUtils.bytesToImage(partBytes);
            images.add(part);
            
            totalHeight += part.getHeight();
            if (width == 0) width = part.getWidth(); // On suppose que toutes les parts ont la même largeur
        }

        // 2. Créer l'image finale vide
        BufferedImage finalImage = new BufferedImage(width, totalHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = finalImage.createGraphics();

        // 3. Dessiner chaque partie sur l'image finale
        int currentY = 0;
        for (BufferedImage img : images) {
            g2.drawImage(img, 0, currentY, null);
            currentY += img.getHeight();
        }
        g2.dispose();

        // 4. Retourner les bytes finaux
        return ImageUtils.imageToBytes(finalImage, "png");
    }
}