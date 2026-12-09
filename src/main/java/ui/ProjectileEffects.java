package ui;

import java.util.List;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Rotate;
import logic.Projectile;
import logic.Projectile.Type;
import ui.SpriteAnimation.Frame;
import utils.AssetLoader;

/**
 * Renders visual shots and their impact animations in a JavaFX pane. The controller and
 * {@link GameScreen} keep its shot nodes in projectile-list order. Flight appearance comes from
 * {@link Projectile} progress, and localized impact animation uses {@link SpriteAnimation}.
 */
final class ProjectileEffects extends Pane {
    /**
     * Groups sprite sheet data and scaling for one projectile type. This record is used by the
     * projectile view to reuse its flight and impact settings.
     *
     * @param sheet optional sprite sheet used for both phases
     * @param flight ordered flight frames
     * @param impact ordered impact frames
     * @param flightScale source pixel to map unit scale for flight
     * @param impactScale source pixel to map unit scale for impact
     * @param impactFrameSeconds duration of each impact frame in seconds
     */
    private record Clip(Image sheet, Frame[] flight, Frame[] impact, double flightScale, double impactScale,
                        double impactFrameSeconds) {
    }

    // Cropped sheet frames in source order, with the projectile tip or effect origin as the anchor.
    /** Arrow flight and impact artwork settings. */
    private static final Clip ARROW = new Clip(AssetLoader.loadOptionalImage("projectiles/arrow_projectile.png"),
            new Frame[]{
                    new Frame(12, 32, 329, 141, 328, 71),
                    new Frame(377, 49, 305, 107, 304, 53),
                    new Frame(723, 61, 318, 82, 317, 42)
            }, new Frame[]{
                    new Frame(46, 229, 260, 156, 251, 131),
                    new Frame(385, 217, 288, 181, 200, 91),
                    new Frame(750, 226, 265, 162, 145, 102)
            }, 0.11, 0.11, 0.08);

    /** Explosive shot and explosion artwork settings. */
    private static final Clip CANNON = new Clip(AssetLoader.loadOptionalImage("projectiles/cannon_projectile.png"),
            new Frame[]{
                    new Frame(49, 161, 566, 215, 562, 120),
                    new Frame(677, 142, 641, 253, 638, 136)
            }, new Frame[]{
                    new Frame(1384, 75, 557, 387, 283, 205),
                    new Frame(75, 584, 515, 446, 260, 244),
                    new Frame(693, 550, 608, 514, 299, 300),
                    new Frame(1414, 566, 496, 482, 248, 245)
            }, 0.065, 0.16, 0.075);

    /** Magic bolt and impact artwork settings. */
    private static final Clip MAGIC = new Clip(AssetLoader.loadOptionalImage("projectiles/magic_projectile.png"),
            new Frame[]{
                    new Frame(86, 52, 190, 184, 99, 91),
                    new Frame(434, 32, 220, 225, 112, 114),
                    new Frame(786, 23, 243, 242, 127, 120),
                    new Frame(31, 344, 301, 179, 254, 84)
            }, new Frame[]{
                    new Frame(375, 301, 339, 265, 267, 132),
                    new Frame(775, 343, 264, 180, 221, 90)
            }, 0.13, 0.13, 0.12);

    /** Flight nodes in the same order as the controller's projectiles. */
    private final Pane shots = new Pane();
    /** Temporary impact nodes retained until their animation ends. */
    private final Pane impacts = new Pane();

    /**
     * Creates separate layers for travelling shots and impact animations, with shots drawn on top.
     */
    ProjectileEffects() {
        getChildren().addAll(impacts, shots);
    }

    /**
     * Appends a shot view, initializes it from the projectile and gives it a rotation transform.
     *
     * @param projectile visual shot to add in controller list order
     */
    void addShot(Projectile projectile) {
        ImageView view = new ImageView(clip(projectile.getType()).sheet());
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.getTransforms().add(new Rotate());
        positionShot(view, projectile);
        shots.getChildren().add(view);
    }

    /**
     * Removes the shot view at the specified index. Starts a one-shot impact animation if the
     * sprite sheet is available.
     *
     * @param index index shared by the shot view and the projectile before removal
     * @param projectile finished shot supplying impact position and angle
     */
    void finishShot(int index, Projectile projectile) {
        shots.getChildren().remove(index);
        Clip clip = clip(projectile.getType());
        if (clip.sheet() == null) {
            return;
        }

        SpriteAnimation view = new SpriteAnimation(clip.sheet(), clip.impact(), 0,
                clip.impactScale(), clip.impactFrameSeconds());
        view.setTranslateX(projectile.getCurrentX());
        view.setTranslateY(projectile.getCurrentY());
        view.getTransforms().add(new Rotate(projectile.getRotation()));
        view.play(0, false);
        impacts.getChildren().add(view);
    }

    /**
     * Updates every flight view from the corresponding projectile in list order.
     *
     * @param projectiles active visual shots in the same order as the child nodes
     */
    void updateShots(List<Projectile> projectiles) {
        for (int i = 0; i < projectiles.size(); i++) {
            positionShot((ImageView) shots.getChildren().get(i), projectiles.get(i));
        }
    }

    /**
     * Advances impact animations and removes any that have completed.
     *
     * @param deltaTime elapsed seconds for impact animation
     */
    void updateImpacts(double deltaTime) {
        for (int i = impacts.getChildren().size() - 1; i >= 0; i--) {
            SpriteAnimation effect = (SpriteAnimation) impacts.getChildren().get(i);
            if (effect.advance(deltaTime)) {
                impacts.getChildren().remove(i);
            }
        }
    }

    /**
     * Removes all flight and impact nodes during session cleanup or a final outcome.
     */
    void clear() {
        shots.getChildren().clear();
        impacts.getChildren().clear();
    }

    /**
     * Selects a flight frame based on progress, sets its anchor and scale, then positions and
     * rotates the image using the current path tangent.
     *
     * @param view flight image node to update
     * @param projectile shot supplying its progress, coordinates and angle
     */
    private void positionShot(ImageView view, Projectile projectile) {
        Clip clip = clip(projectile.getType());
        Frame[] frames = clip.flight();
        int index = Math.min((int) (projectile.getProgress() * frames.length), frames.length - 1);
        Frame frame = frames[index];
        if (view.getViewport() != frame.viewport()) {
            double scale = clip.flightScale();
            view.setViewport(frame.viewport());
            view.setFitWidth(frame.viewport().getWidth() * scale);
            view.setFitHeight(frame.viewport().getHeight() * scale);
            view.setX(-frame.feetX() * scale);
            view.setY(-frame.feetY() * scale);
        }
        view.setTranslateX(projectile.getCurrentX());
        view.setTranslateY(projectile.getCurrentY());
        ((Rotate) view.getTransforms().getFirst()).setAngle(projectile.getRotation());
    }

    /**
     * Selects the artwork and animation settings for a shot type.
     *
     * @param type projectile type
     * @return the matching sprite clip
     */
    private Clip clip(Type type) {
        return switch (type) {
            case ARROW -> ARROW;
            case EXPLOSIVE -> CANNON;
            case MAGIC -> MAGIC;
        };
    }
}
