package tower;

import enemy.Enemy;
import java.util.List;

public class Gunner extends Hero {
    private static final int COST = 200;
    private static final double SPLASH_RADIUS = 50;

    public Gunner(double x, double y) {
        super(x, y, 25, 120, 1.5, COST);
    }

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
