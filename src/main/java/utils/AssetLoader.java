package utils;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public final class AssetLoader {
    private static final String ASSET_ROOT = "/assets/";
    private static final Map<String, Image> IMAGES = new HashMap<>();

    private AssetLoader() {
    }

    public static Image loadImage(String path) {
        return loadImage(path, true);
    }

    public static Image loadOptionalImage(String path) {
        return loadImage(path, false);
    }

    public static ImageView imageView(String path, double width, double height) {
        ImageView view = new ImageView(loadImage(path));
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        return view;
    }

    static URL resource(String path) {
        return AssetLoader.class.getResource(ASSET_ROOT + path);
    }

    private static Image loadImage(String path, boolean required) {
        Image cached = IMAGES.get(path);
        if (cached != null) {
            return cached;
        }

        URL resource = resource(path);
        if (resource == null) {
            if (!required) {
                return null;
            }
            throw new IllegalArgumentException("Missing image asset: " + path);
        }
        Image image = new Image(resource.toExternalForm());
        if (image.isError()) {
            throw new IllegalArgumentException("Cannot load image asset: " + path, image.getException());
        }
        IMAGES.put(path, image);
        return image;
    }
}
