package logic;

public final class Projectile {
    public enum Type {
        ARROW(0.15), EXPLOSIVE(0.35), MAGIC(0.40);

        private final double duration;

        Type(double duration) {
            this.duration = duration;
        }
    }

    private static final double MAX_ARC_HEIGHT = 32;
    private static final double ARC_HEIGHT_PER_DISTANCE = 0.25;

    private final Type type;
    private final double startX;
    private final double startY;
    private final double targetX;
    private final double targetY;
    private final double arcHeight;
    private double elapsedTime;

    public Projectile(Type type, double startX, double startY, double targetX, double targetY) {
        this.type = type;
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        double distance = Math.hypot(targetX - startX, targetY - startY);
        arcHeight = type == Type.EXPLOSIVE ? Math.min(MAX_ARC_HEIGHT, distance * ARC_HEIGHT_PER_DISTANCE) : 0;
    }

    public void update(double deltaTime) {
        if (Double.isFinite(deltaTime) && deltaTime > 0) {
            elapsedTime = Math.min(type.duration, elapsedTime + deltaTime);
        }
    }

    public Type getType() {
        return type;
    }

    public double getCurrentX() {
        return startX + (targetX - startX) * getProgress();
    }

    public double getCurrentY() {
        double t = getProgress();
        return startY + (targetY - startY) * t - 4 * arcHeight * t * (1 - t);
    }

    public double getRotation() {
        double tangentY = targetY - startY - 4 * arcHeight * (1 - 2 * getProgress());
        return Math.toDegrees(Math.atan2(tangentY, targetX - startX));
    }

    public boolean isFinished() {
        return elapsedTime >= type.duration;
    }

    public double getProgress() {
        return elapsedTime / type.duration;
    }
}
