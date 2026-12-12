package utils;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Provides classpath access to game assets. The UI shares cached {@link Image} objects through this
 * utility while creating separate {@link ImageView} nodes for each use. Sound loading uses the same
 * resource lookup.
 */
public final class AssetLoader {
    /** Classpath directory containing game resources. */
    private static final String ASSET_ROOT = "/assets/";
    /** Cache of successfully loaded images keyed by relative asset path. */
    private static final Map<String, Image> IMAGES = new HashMap<>();

    /**
     * Prevents creation of an instance of this static utility.
     */
    private AssetLoader() {
    }

    /**
     * Loads a required image or reuses an existing cached image.
     *
     * @param path path relative to the assets folder
     * @return the decoded image
     * @throws IllegalArgumentException if the resource is missing or cannot be decoded
     */
    public static Image loadImage(String path) { //	รูปที่ต้องมี เช่น ภาพแผนที่
        return loadImage(path, true);
    }

    /**
     * Loads optional artwork or reuses a cached image. Missing optional files can be handled by the
     * caller.
     *
     * @param path path relative to the assets folder
     * @return the decoded image, or {@code null} if the resource is absent
     * @throws IllegalArgumentException if a present resource cannot be decoded
     */
    public static Image loadOptionalImage(String path) { // รูปที่เกมแสดงผลต่อได้แม้ไม่มี เช่น ของตกแต่ง
        return loadImage(path, false);
    }

    /**
     * Creates a crisp image view that preserves the source aspect ratio and uses a shared required
     * image.
     *
     * @param path path relative to the assets folder
     * @param width requested fit width, or zero for no width constraint
     * @param height requested fit height, or zero for no height constraint
     * @return a new JavaFX view of the image
     * @throws IllegalArgumentException if the resource is missing or cannot be decoded
     */
    public static ImageView imageView(String path, double width, double height) {
        ImageView view = new ImageView(loadImage(path));
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        return view;
    }

    /**
     * Resolves a resource under the classpath assets folder.
     *
     * @param path relative asset path
     * @return the resource URL, or {@code null} if absent
     */
    static URL resource(String path) {
        return AssetLoader.class.getResource(ASSET_ROOT + path);
    }

    /**
     * Returns a cached image or decodes and caches a new one. Treats a missing image according to
     * the required flag.
     *
     * @param path path relative to the assets folder
     * @param required whether a missing file should raise an error
     * @return the decoded image, or {@code null} for a missing optional asset
     * @throws IllegalArgumentException if a required resource is missing or a present image cannot
     *     be decoded
     */
    private static Image loadImage(String path, boolean required) {
        //เช็ก cache ก่อน ถ้าเคยโหลด path นี้สำเร็จแล้ว ก็คืน Image ตัวเดิมทันที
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
