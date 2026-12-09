package tower;

import enemy.Enemy;
import java.util.List;

public abstract class Hero {
    private static final int MAX_LEVEL = 3;
    private static final int UPGRADE_COST_PER_LEVEL = 75;
    private static final int DAMAGE_PER_UPGRADE = 5;
    private static final double RANGE_PER_UPGRADE = 10;

    private double x;
    private double y;
    private int damage;
    private double range;
    private final double attackInterval;
    private double attackTimer;
    private final int cost;
    private int level = 1;

    protected Hero(double x, double y, int damage, double range, double attackInterval, int cost) {
        setPosition(x, y);
        this.damage = damage;
        this.range = range;
        this.attackInterval = attackInterval;
        this.cost = cost;
    }

    public boolean isInRange(Enemy enemy) {
        return Math.hypot(enemy.getX() - x, enemy.getY() - y) <= range;
    }

    public Enemy findTarget(List<Enemy> enemies) {
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && !enemy.hasReachedBase() && isInRange(enemy)) {
                return enemy;
            }
        }
        return null;
    }

    public void updateCooldown(double deltaTime) {
        if (Double.isFinite(deltaTime) && deltaTime > 0) {
            attackTimer = Math.max(0, attackTimer - deltaTime);
        }
    }

    public boolean canAttack() {
        return attackTimer == 0;
    }

    public void resetCooldown() {
        attackTimer = attackInterval;
    }

    public void attack(Enemy target, List<Enemy> enemies) {
        target.takeDamage(getDamage());
    }

    public boolean canUpgrade() {
        return level < MAX_LEVEL;
    }

    public int getUpgradeCost() {
        return level * UPGRADE_COST_PER_LEVEL;
    }

    public void upgrade() {
        if (canUpgrade()) {
            level++;
            damage += DAMAGE_PER_UPGRADE;
            range += RANGE_PER_UPGRADE;
        }
    }

    public final void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getDamage() {
        return damage;
    }

    public double getRange() {
        return range;
    }

    public double getAttackInterval() {
        return attackInterval;
    }

    public int getCost() {
        return cost;
    }

    public int getLevel() {
        return level;
    }
}
