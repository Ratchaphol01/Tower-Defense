package ui;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.transform.Scale;

final class SpriteAnimation extends ImageView {
    record Frame(Rectangle2D viewport, double feetX, double feetY) {
        Frame(int x, int y, int width, int height, double feetX) {
            this(new Rectangle2D(x, y, width, height), feetX, height);
        }

        Frame(int x, int y, int width, int height, double feetX, double feetY) {
            this(new Rectangle2D(x, y, width, height), feetX, feetY);
        }
    }

    private final Frame[] frames;
    private final int idleFrame;
    private final double frameSeconds;
    private final double pixelsToMapUnits;
    private final Scale facing = new Scale(1, 1, 0, 0);
    private double elapsed;
    private int firstFrame;
    private int currentFrame = -1;
    private boolean playing;
    private boolean looping;
    private int cueFrame;
    private Runnable releaseCue;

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

    void playAttack(int releaseFrame, Runnable onRelease) {
        play(1, false);
        if (getImage() == null || releaseFrame >= frames.length) {
            onRelease.run();
        } else {
            cueFrame = releaseFrame;
            releaseCue = onRelease;
        }
    }

    void stop() {
        releaseCue = null;
        playing = false;
        showFrame(idleFrame);
    }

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

    void faceRight(boolean right) {
        facing.setX(right ? 1 : -1);
    }

    boolean isFacingRight() {
        return facing.getX() > 0;
    }

    Point2D pointOnFrame(int index, Point2D point) {
        Frame frame = frames[index];
        return localToParent((point.getX() - frame.feetX()) * pixelsToMapUnits,
                (point.getY() - frame.feetY()) * pixelsToMapUnits);
    }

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
