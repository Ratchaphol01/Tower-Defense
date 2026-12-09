package enemy;

import interfaces.Damageable;
import java.util.ArrayList;
import javafx.geometry.Point2D;
import logic.GameMap;

public abstract class Enemy implements Damageable {
    private double x;
    private double y;
    private int hp;
    private final int maxHp;
    private final double speed;
    private final int reward;
    private int currentWaypoint;
    private boolean reachedBase;
    private final ArrayList<Point2D> waypoints;

    protected Enemy(GameMap gameMap, int maxHp, double speed, int reward) {
        this.maxHp = maxHp;
        this.speed = speed;
        this.reward = reward;
        setHp(maxHp);

        waypoints = gameMap.getWaypoints();
        Point2D spawn = waypoints.get(0);
        x = spawn.getX();
        y = spawn.getY();
        currentWaypoint = 1;
    }

    public void move(double deltaTime) {
        if (!Double.isFinite(deltaTime) || deltaTime <= 0 || isDead() || reachedBase) {
            return;
        }

        double distanceRemaining = speed * deltaTime;
        while (distanceRemaining > 0 && !reachedBase) {
            Point2D target = waypoints.get(currentWaypoint);
            double distanceToTarget = target.distance(x, y);

            if (distanceRemaining >= distanceToTarget) {
                x = target.getX();
                y = target.getY();
                distanceRemaining -= distanceToTarget;

                if (currentWaypoint == waypoints.size() - 1) {
                    reachedBase = true;
                } else {
                    currentWaypoint++;
                }
            } else {
                double fraction = distanceRemaining / distanceToTarget;
                x += (target.getX() - x) * fraction;
                y += (target.getY() - y) * fraction;
                break;
            }
        }
    }

    @Override
    public void takeDamage(int damage) {
        if (damage > 0) {
            setHp(hp - damage);
        }
    }

    private void setHp(int hp) {
        this.hp = Math.max(0, Math.min(hp, maxHp));
    }

    @Override
    public boolean isDead() {
        return hp == 0;
    }

    public boolean hasReachedBase() {
        return reachedBase;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public double getSpeed() {
        return speed;
    }

    public int getReward() {
        return reward;
    }

    public int getCurrentWaypoint() {
        return currentWaypoint;
    }
}
