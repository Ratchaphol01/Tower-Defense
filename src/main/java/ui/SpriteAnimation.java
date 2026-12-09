package ui;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.transform.Scale;

/**
 * Displays timed regions of a sprite sheet in an {@link ImageView}. Each frame is anchored at the
 * feet or effect origin, which keeps the sprite aligned as crops change. {@link GameScreen} and
 * {@link ProjectileEffects} advance it using the controller's frame time. An attack animation can
 * fire a single projectile-release callback.
 */
final class SpriteAnimation extends ImageView {
    /**
     * Defines a sprite sheet crop and the anchor used to align it while animating. An anchor can
     * represent a character's feet, a projectile tip or an effect origin.
     *
     * @param viewport rectangle in sprite sheet pixels
     * @param feetX horizontal anchor measured from the crop's left edge
     * @param feetY vertical anchor measured from the crop's top edge
     */
    record Frame(Rectangle2D viewport, double feetX, double feetY) {
        /**
         * Creates a crop with its vertical anchor at the bottom edge.
         *
         * @param x left edge in sheet pixels
         * @param y top edge in sheet pixels
         * @param width crop width in pixels
         * @param height crop height in pixels
         * @param feetX horizontal anchor inside the crop
         */
        Frame(int x, int y, int width, int height, double feetX) {
            this(new Rectangle2D(x, y, width, height), feetX, height);
        }

        /**
         * Creates a crop with an explicit anchor on both axes.
         *
         * @param x left edge in sheet pixels
         * @param y top edge in sheet pixels
         * @param width crop width in pixels
         * @param height crop height in pixels
         * @param feetX horizontal anchor inside the crop
         * @param feetY vertical anchor inside the crop
         */
        Frame(int x, int y, int width, int height, double feetX, double feetY) {
            this(new Rectangle2D(x, y, width, height), feetX, feetY);
        }
    }

    /** Crops and anchor points in playback order. */
    private final Frame[] frames;
    /** Index restored when a one-shot animation finishes or is stopped. */
    private final int idleFrame;
    /** Time each frame occupies in seconds. */
    private final double frameSeconds;
    /** Scale applied to the viewport and anchor offsets. */
    private final double pixelsToMapUnits;
    /** Transform that mirrors the sprite at its anchor. */
    private final Scale facing = new Scale(1, 1, 0, 0);
    /** Seconds since playback started, wrapped during looping playback. */
    private double elapsed;
    /** Index at which the current playback began. */
    private int firstFrame;
    /** Last crop applied to the image view, initially unset. */
    private int currentFrame = -1;
    /** Whether the animation should advance on a frame update. */
    private boolean playing;
    /** Whether playback wraps when it reaches the end. */
    private boolean looping;
    /** First frame index that triggers the pending release action. */
    private int cueFrame;
    /** Pending one-shot action consumed when the release frame is reached or skipped. */
    private Runnable releaseCue;

    /**
     * Creates the image node and displays its idle crop. It initially faces right and waits for
     * playback to start.
     *
     * @param sheet sprite sheet image, which may be absent
     * @param frames cropped frames in playback order
     * @param idleFrame index of the resting frame
     * @param bodyScale map units per source pixel
     * @param frameSeconds duration of each frame in seconds
     */
    SpriteAnimation(Image sheet, Frame[] frames, int idleFrame, double bodyScale, double frameSeconds) {
        super(sheet);
        this.frames = frames;
        this.idleFrame = idleFrame;
        this.pixelsToMapUnits = bodyScale;
        this.frameSeconds = frameSeconds;
        setPreserveRatio(true);
        setSmooth(false);
        setMouseTransparent(true);
        getTransforms().add(facing);
        showFrame(idleFrame);
    }

    /**
     * Clears the old release cue and starts playback from the specified frame when the sheet and
     * frame are available.
     *
     * @param startFrame zero-based index of the initial frame
     * @param loop whether the frame sequence wraps around
     */
    void play(int startFrame, boolean loop) {
        releaseCue = null;
        if (getImage() == null || startFrame >= frames.length) {
            return;
        }
        firstFrame = startFrame;
        elapsed = 0;
        looping = loop;
        playing = true;
        showFrame(startFrame);
    }

    /**
     * Starts a one-shot sequence at frame one and sets a release cue. Invokes the callback
     * immediately if the sheet or requested release frame is missing.
     *
     * @param releaseFrame index of the frame where the projectile should launch
     * @param onRelease action that creates and registers the visual projectile
     */
    void playAttack(int releaseFrame, Runnable onRelease) {
        play(1, false);
        if (getImage() == null || releaseFrame >= frames.length) {
            onRelease.run();
        } else {
            cueFrame = releaseFrame;
            releaseCue = onRelease;
        }
    }

    /**
     * Cancels any queued release and returns the sprite to its idle frame.
     */
    void stop() {
        releaseCue = null;
        playing = false;
        showFrame(idleFrame);
    }

    /**
     * Advances active playback using elapsed seconds. A pending release cue runs once when its
     * frame is reached or skipped. A finished one-shot sequence returns to idle.
     *
     * @param deltaTime elapsed seconds, with nonpositive or non-finite values ignored
     * @return whether this call finished a non-looping animation
     */
    boolean advance(double deltaTime) {
        if (!playing || deltaTime <= 0 || !Double.isFinite(deltaTime)) {
            return false;
        }
        elapsed += deltaTime;
        if (looping) {
            elapsed %= frames.length * frameSeconds;
        }
        int frame = firstFrame + (int) (elapsed / frameSeconds);
        // Fire once even when a long frame skips over the release pose.
        if (releaseCue != null && frame >= cueFrame) {
            Runnable cue = releaseCue;
            releaseCue = null;
            cue.run();
        }
        if (!looping && frame >= frames.length) {
            playing = false;
            showFrame(idleFrame);
            return true;
        }
        showFrame(frame % frames.length);
        return false;
    }

    /**
     * Mirrors the image around its anchor when facing left.
     *
     * @param right whether the sprite should face right
     */
    void faceRight(boolean right) {
        facing.setX(right ? 1 : -1);
    }

    /**
     * Reports the current sprite direction, which can be carried into another animation.
     *
     * @return whether the horizontal scale is positive
     */
    boolean isFacingRight() {
        return facing.getX() > 0;
    }

    /**
     * Converts a point relative to a cropped frame into parent coordinates, accounting for the
     * anchor, scale, facing and position.
     *
     * @param index index of the source crop
     * @param point point within that crop in source pixels
     * @return point in the parent coordinate system
     * @throws IndexOutOfBoundsException if the index is outside the frame array
     */
    Point2D pointOnFrame(int index, Point2D point) {
        Frame frame = frames[index];
        return localToParent((point.getX() - frame.feetX()) * pixelsToMapUnits,
                (point.getY() - frame.feetY()) * pixelsToMapUnits);
    }

    /**
     * Updates the viewport, size and anchor offsets when the crop changes.
     *
     * @param index zero-based crop index
     */
    private void showFrame(int index) {
        if (currentFrame == index) {
            return;
        }
        currentFrame = index;
        Frame frame = frames[index];
        setViewport(frame.viewport());
        setFitWidth(frame.viewport().getWidth() * pixelsToMapUnits);
        setFitHeight(frame.viewport().getHeight() * pixelsToMapUnits);
        setX(-frame.feetX() * pixelsToMapUnits);
        setY(-frame.feetY() * pixelsToMapUnits);
    }
}
