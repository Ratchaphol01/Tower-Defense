package enemy;

import interfaces.Damageable;
import java.util.ArrayList;
import javafx.geometry.Point2D;
import logic.GameMap;

/**
 * Base class for robots that travel from the map entrance to the base. It implements
 * {@link Damageable} and keeps health and route progression private. Concrete robots supply health,
 * speed and reward values while sharing the same movement and damage handling.
 */
public abstract class Enemy implements Damageable {
    /** Horizontal position on the battlefield in map units. */
    private double x;
    /** Vertical position on the battlefield in map units. */
    private double y;
    /** Current hit points, clamped by the health setter. */
    private int hp;
    /** Maximum hit points for this robot type. */
    private final int maxHp;
    /** Distance travelled per second in map units. */
    private final double speed;
    /** Gold granted for a kill before base arrival. */
    private final int reward;
    /** Index of the waypoint being approached. Stays at the last index on arrival. */
    private int currentWaypoint;
    /** Whether the last waypoint has been reached. */
    private boolean reachedBase;
    /** Ordered copy of the route, starting at the entrance. */
    private final ArrayList<Point2D> waypoints;

    /**
     * Starts an enemy at the first waypoint with full health and the second waypoint as its next
     * destination. The route is copied from the map and should have at least two points.
     *
     * @param gameMap map containing the ordered route
     * @param maxHp starting and maximum hit points
     * @param speed travel speed in map units per second
     * @param reward gold paid for killing this enemy before it reaches the base
     * @throws IndexOutOfBoundsException if the supplied map has no spawn waypoint
     */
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

    /**
     * Moves along the route by speed times elapsed seconds. Extra distance carries across corners
     * within a frame and the enemy stops at the last waypoint. Dead enemies and enemies already at
     * the base stay in place.
     *
     * @param deltaTime elapsed seconds, with nonpositive or non-finite values ignored
     */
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

    /**
     * {@inheritDoc} Positive damage reduces HP, with a minimum of zero. Zero and negative values
     * have no effect.
     *
     * @param damage hit points to subtract when positive
     */
    @Override
    public void takeDamage(int damage) {
        if (damage > 0) {
            setHp(hp - damage);
        }
    }

    /**
     * Stores the requested health within zero and maximum HP.
     *
     * @param hp requested hit-point value
     */
    private void setHp(int hp) {
        this.hp = Math.max(0, Math.min(hp, maxHp));
    }

    /**
     * {@inheritDoc}
     *
     * @return whether HP is zero
     */
    @Override
    public boolean isDead() {
        return hp == 0;
    }

    /**
     * Reports arrival at the last waypoint independently of health.
     *
     * @return whether this enemy has completed the route
     */
    public boolean hasReachedBase() {
        return reachedBase;
    }

    /**
     * Provides the horizontal position used for rendering and range checks.
     *
     * @return current horizontal position in map units
     */
    public double getX() {
        return x;
    }

    /**
     * Provides the vertical position used for rendering and range checks.
     *
     * @return current vertical position in map units
     */
    public double getY() {
        return y;
    }

    /**
     * Provides the remaining health used by the health bar.
     *
     * @return current hit points
     */
    public int getHp() {
        return hp;
    }

    /**
     * Provides the full-health value used to scale the health bar.
     *
     * @return maximum hit points
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Provides the movement rate used along the route.
     *
     * @return speed in map units per second
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Provides the reward recorded by the controller on a kill.
     *
     * @return gold awarded for defeating this enemy before it reaches the base
     */
    public int getReward() {
        return reward;
    }

    /**
     * Exposes route progress for the current movement step.
     *
     * @return index of the next waypoint, or the final index after arrival
     */
    public int getCurrentWaypoint() {
        return currentWaypoint;
    }
}
