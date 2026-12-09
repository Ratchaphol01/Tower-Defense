package tower;

import enemy.Enemy;
import java.util.List;

/**
 * Base class for deployable heroes. It encapsulates position, range, damage, cooldown and level so
 * the controller can handle each hero through the same API. {@link Archer} and {@link Mage} use the
 * default single-target attack, while {@link Gunner} overrides it to add splash damage.
 */
public abstract class Hero {
    /** Highest level permitted for a hero. */
    private static final int MAX_LEVEL = 3;
    /** Gold multiplier applied to the current level when pricing an upgrade. */
    private static final int UPGRADE_COST_PER_LEVEL = 75;
    /** Additional hit damage gained per upgrade. */
    private static final int DAMAGE_PER_UPGRADE = 5;
    /** Additional attack radius in map units gained per upgrade. */
    private static final double RANGE_PER_UPGRADE = 10;

    /** Horizontal hero position in map units. */
    private double x;
    /** Vertical hero position in map units. */
    private double y;
    /** Damage per hit at the current level. */
    private int damage;
    /** Attack radius at the current level in map units. */
    private double range;
    /** Fixed cooldown duration in seconds for this hero type. */
    private final double attackInterval;
    /** Seconds remaining until the next attack can occur. */
    private double attackTimer;
    /** Gold required to deploy this hero. */
    private final int cost;
    /** Current upgrade level, starting at one. */
    private int level = 1;

    /**
     * Initializes an undeployed level-one hero whose first attack is ready.
     *
     * @param x initial horizontal position in map units
     * @param y initial vertical position in map units
     * @param damage starting damage per hit
     * @param range starting attack radius in map units
     * @param attackInterval seconds between attacks
     * @param cost purchase price in gold
     */
    protected Hero(double x, double y, int damage, double range, double attackInterval, int cost) {
        setPosition(x, y);
        this.damage = damage;
        this.range = range;
        this.attackInterval = attackInterval;
        this.cost = cost;
    }

    /**
     * Compares straight-line distance from the hero to the enemy against the current attack radius.
     *
     * @param enemy enemy whose position is tested
     * @return whether the enemy is on or inside the radius
     */
    public boolean isInRange(Enemy enemy) {
        return Math.hypot(enemy.getX() - x, enemy.getY() - y) <= range;
    }

    /**
     * Scans enemies in the order supplied by the controller. Ignores dead enemies and enemies that
     * have reached the base.
     *
     * @param enemies active enemies in the order to check
     * @return the first eligible enemy in range, or {@code null} if none qualifies
     */
    public Enemy findTarget(List<Enemy> enemies) {
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && !enemy.hasReachedBase() && isInRange(enemy)) {
                return enemy;
            }
        }
        return null;
    }

    /**
     * Counts down the remaining attack time to a minimum of zero.
     *
     * @param deltaTime elapsed seconds, with nonpositive or non-finite values ignored
     */
    public void updateCooldown(double deltaTime) {
        if (Double.isFinite(deltaTime) && deltaTime > 0) {
            attackTimer = Math.max(0, attackTimer - deltaTime);
        }
    }

    /**
     * Checks cooldown readiness before target selection.
     *
     * @return whether the remaining cooldown is zero
     */
    public boolean canAttack() {
        return attackTimer == 0;
    }

    /**
     * Restores the full attack interval after a successful attack. Called by the controller.
     */
    public void resetCooldown() {
        attackTimer = attackInterval;
    }

    /**
     * Applies damage immediately to the selected enemy. The controller checks cooldown and range
     * before calling this method and resets the cooldown afterward. The base implementation hits a
     * single target.
     *
     * @param target enemy selected to receive the hit
     * @param enemies active enemies available to an overriding attack
     */
    public void attack(Enemy target, List<Enemy> enemies) {
        target.takeDamage(getDamage());
    }

    /**
     * Checks the level cap independently of the player's gold balance.
     *
     * @return whether the hero is below level three
     */
    public boolean canUpgrade() {
        return level < MAX_LEVEL;
    }

    /**
     * Calculates the price using the current level times the per-level cost. Callers check
     * eligibility separately.
     *
     * @return upgrade price in gold at the current level
     */
    public int getUpgradeCost() {
        return level * UPGRADE_COST_PER_LEVEL;
    }

    /**
     * Increases level, damage and range when below the cap. The attack interval stays constant, and
     * the controller handles charging gold.
     */
    public void upgrade() {
        if (canUpgrade()) {
            level++;
            damage += DAMAGE_PER_UPGRADE;
            range += RANGE_PER_UPGRADE;
        }
    }

    /**
     * Updates the coordinates used for rendering and range checks. The controller uses this to
     * place the hero at a platform center.
     *
     * @param x horizontal position in map units
     * @param y vertical position in map units
     */
    public final void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Provides the hero's horizontal map position.
     *
     * @return horizontal coordinate in map units
     */
    public double getX() {
        return x;
    }

    /**
     * Provides the hero's vertical map position.
     *
     * @return vertical coordinate in map units
     */
    public double getY() {
        return y;
    }

    /**
     * Provides damage for a direct or splash hit at the current level.
     *
     * @return damage per hit in hit points
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Provides the radius used by targeting and the range preview.
     *
     * @return current attack radius in map units
     */
    public double getRange() {
        return range;
    }

    /**
     * Provides the fixed delay used when resetting the cooldown.
     *
     * @return seconds between attacks when targets are available
     */
    public double getAttackInterval() {
        return attackInterval;
    }

    /**
     * Provides the deployment price used by the shop and controller.
     *
     * @return purchase price in gold
     */
    public int getCost() {
        return cost;
    }

    /**
     * Provides the current upgrade level for the hero info panel.
     *
     * @return level from one to three
     */
    public int getLevel() {
        return level;
    }
}
