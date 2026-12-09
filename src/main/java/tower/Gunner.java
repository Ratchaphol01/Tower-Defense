package tower;

import enemy.Enemy;
import java.util.List;

/**
 * Hero that overrides {@link Hero#attack} to damage enemies around its main target. Starts with 25
 * damage, 120 range and a 1.5-second interval. The view uses an explosive projectile for its
 * attacks.
 */
public class Gunner extends Hero {
    /** Gold required to deploy a gunner. */
    private static final int COST = 200;
    /** Maximum distance in map units from the main target for splash damage. */
    private static final double SPLASH_RADIUS = 50;

    /**
     * Creates a level-one gunner with its standard attack statistics.
     *
     * @param x initial horizontal position in map units
     * @param y initial vertical position in map units
     */
    public Gunner(double x, double y) {
        super(x, y, 25, 120, 1.5, COST);
    }

    /**
     * Hits the primary target through the base attack, then deals the same damage to every other
     * living enemy within the splash radius of that target. Enemies that reached the base are
     * skipped. Splash uses distance from the target instead of distance from the gunner.
     *
     * @param target primary target and center of the splash area
     * @param enemies active enemies to check for splash damage
     */
    @Override
    public void attack(Enemy target, List<Enemy> enemies) {
        super.attack(target, enemies);
        for (Enemy enemy : enemies) {
            if (enemy == target || enemy.isDead() || enemy.hasReachedBase()) {
                continue;
            }

            double distance = Math.hypot(enemy.getX() - target.getX(), enemy.getY() - target.getY());
            if (distance <= SPLASH_RADIUS) {
                enemy.takeDamage(getDamage());
            }
        }
    }
}
