package tasks.imagesTask;

import common.interfaces.ExecutableTask;
import tasks.imagesTask.filters.*;
import tasks.imagesTask.utils.ImageUtils;

import java.awt.image.BufferedImage;

public class FilterFactory implements ExecutableTask {

    @Override
    public Object execute(Object data, String option) throws Exception {
        System.out.println("Processing image filter with option: " + option);

        // 1. Conversion bytes -> Image
        byte[] imageBytes = (byte[]) data;
        BufferedImage inputImage = ImageUtils.bytesToImage(imageBytes);
        
        if (inputImage == null) {
            throw new Exception("Failed to convert bytes to image. Data might be corrupted.");
        }

        // 2. Choix du filtre via l'option (Factory Pattern)
        FilterInterface filter;
        switch (option.toLowerCase()) {
            case "gray":
                filter = new GrayFilter();
                break;
            case "blue":
                filter = new BlueFilter();
                break;
            case "sepia":
                filter = new SepiaFilter();
                break;
            default:
                throw new IllegalArgumentException("Unknown filter option: " + option);
        }

        // 3. Application du filtre
        BufferedImage outputImage = filter.apply(inputImage);

        // 4. Conversion Image -> bytes
        return ImageUtils.imageToBytes(outputImage, "png");
    }
}