package logic;

/**
 * Tracks the time and position of a visual shot between two fixed points. Arrow and magic shots
 * follow a straight line and explosive shots follow a parabola. The controller applies combat
 * damage before creating the visual shot, and the view reads this model to render flight and
 * impact.
 */
public final class Projectile {
    /**
     * Kinds of visual shots, each with a fixed flight duration in seconds. The game screen maps
     * deployed hero types to these values.
     */
    public enum Type {
        /** Straight archer shot with a 0.15-second flight. */
        ARROW(0.15),
        /** Arcing gunner shot with a 0.35-second flight. */
        EXPLOSIVE(0.35),
        /** Straight mage shot with a 0.40-second flight. */
        MAGIC(0.40);

        /** Full flight time of this shot type in seconds. */
        private final double duration;

        /**
         * Stores the fixed flight time used to compute progress.
         *
         * @param duration total travel time in seconds
         */
        Type(double duration) {
            this.duration = duration;
        }
    }

    /** Maximum upward displacement of an explosive arc in map units. */
    private static final double MAX_ARC_HEIGHT = 32;
    /** Fraction of launch-to-impact distance used for the uncapped arc height. */
    private static final double ARC_HEIGHT_PER_DISTANCE = 0.25;

    /** Shot type that controls duration, effects and whether the path arcs. */
    private final Type type;
    /** Fixed horizontal launch coordinate. */
    private final double startX;
    /** Fixed vertical launch coordinate. */
    private final double startY;
    /** Fixed horizontal impact coordinate. */
    private final double targetX;
    /** Fixed vertical impact coordinate. */
    private final double targetY;
    /** Maximum upward displacement for this shot relative to the straight path. */
    private final double arcHeight;
    /** Elapsed flight time in seconds, capped at the duration. */
    private double elapsedTime;

    /**
     * Creates a shot at zero progress. An explosive shot rises by a distance-based amount capped at
     * the maximum arc height.
     *
     * @param type visual shot type
     * @param startX horizontal launch coordinate in map units
     * @param startY vertical launch coordinate in map units
     * @param targetX horizontal impact coordinate in map units
     * @param targetY vertical impact coordinate in map units
     */
    public Projectile(Type type, double startX, double startY, double targetX, double targetY) {
        this.type = type;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        double distance = Math.hypot(targetX - startX, targetY - startY);
        arcHeight = type == Type.EXPLOSIVE ? Math.min(MAX_ARC_HEIGHT, distance * ARC_HEIGHT_PER_DISTANCE) : 0;
    }

    /**
     * Advances elapsed flight time up to the type's duration.
     *
     * @param deltaTime elapsed seconds, with nonpositive or non-finite values ignored
     */
    public void update(double deltaTime) {
        if (Double.isFinite(deltaTime) && deltaTime > 0) {
            elapsedTime = Math.min(type.duration, elapsedTime + deltaTime);
        }
    }

    /**
     * Identifies the artwork and sound family used by the view and controller.
     *
     * @return visual shot type
     */
    public Type getType() {
        return type;
    }

    /**
     * Interpolates horizontally between the launch and impact points.
     *
     * @return current horizontal position in map units
     */
    public double getCurrentX() {
        return startX + (targetX - startX) * getProgress();
    }

    /**
     * Interpolates vertically and subtracts the arc height contribution for an explosive shot.
     *
     * @return current vertical position in map units
     */
    public double getCurrentY() {
        double t = getProgress();
        return startY + (targetY - startY) * t - 4 * arcHeight * t * (1 - t);
    }

    /**
     * Computes the angle of the path tangent at the current progress.
     *
     * @return rotation in degrees from the positive horizontal axis
     */
    public double getRotation() {
        double tangentY = targetY - startY - 4 * arcHeight * (1 - 2 * getProgress());
        return Math.toDegrees(Math.atan2(tangentY, targetX - startX));
    }

    /**
     * Checks whether the shot has reached the end of its timed flight.
     *
     * @return whether the elapsed time has reached the duration
     */
    public boolean isFinished() {
        return elapsedTime >= type.duration;
    }

    /**
     * Normalizes elapsed time for position and animation calculations.
     *
     * @return fraction of the flight completed, from zero to one
     */
    public double getProgress() {
        return elapsedTime / type.duration;
    }
}
