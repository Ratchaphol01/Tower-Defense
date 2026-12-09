package tower;

import enemy.Enemy;
import enemy.NormalRobot;
import java.util.List;
import javafx.geometry.Point2D;
import logic.GameMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TowerTest {
    private static final double EPSILON = 0.000001;

    private GameMap map;
    private Point2D spawn;

    @BeforeEach
    void setUp() {
        map = new GameMap();
        spawn = map.getWaypoints().getFirst();
    }

    @Nested
    @DisplayName("Constructor and initial hero stats")
    class Construction {
        @Test
        void archerConstructorInitializesPositionAndStats() {
            Hero archer = new Archer(12, 34);

            assertInitialStats(archer, 12, 34, 10, 150, 0.5, 100);
        }

        @Test
        void gunnerConstructorInitializesPositionAndStats() {
            Hero gunner = new Gunner(25.5, 40);

            assertInitialStats(gunner, 25.5, 40, 25, 120, 1.5, 200);
        }

        @Test
        void mageConstructorInitializesPositionAndStats() {
            Hero mage = new Mage(90, 30.5);

            assertInitialStats(mage, 90, 30.5, 40, 180, 2.0, 150);
        }
    }

    @Nested
    @DisplayName("Target selection and attack range")
    class TargetSelection {
        @Test
        void eachHeroCanTargetAnEnemyExactlyAtItsRangeBoundary() {
            Enemy enemy = new NormalRobot(map);
            // Offset along a single axis so the distance is the full attack range.
            Hero[] heroes = {new Archer(spawn.getX(), spawn.getY() + 150),
                    new Gunner(spawn.getX(), spawn.getY() + 120),
                    new Mage(spawn.getX(), spawn.getY() + 180)};

            for (Hero hero : heroes) {
                assertTrue(hero.isInRange(enemy), hero.getClass().getSimpleName());
                assertSame(enemy, hero.findTarget(List.of(enemy)));
            }
        }

        @Test
        void targetSelectionRejectsEnemiesOutsideAttackRange() {
            Enemy enemy = new NormalRobot(map);
            Hero[] heroes = {new Archer(spawn.getX() + 151, spawn.getY()),
                    new Gunner(spawn.getX() + 121, spawn.getY()),
                    new Mage(spawn.getX() + 181, spawn.getY())};

            for (Hero hero : heroes) {
                assertFalse(hero.isInRange(enemy));
                assertNull(hero.findTarget(List.of(enemy)));
            }
            assertEquals(60, enemy.getHp());
        }

        @Test
        void choosesFirstEligibleEnemyInListOrder() {
            Hero archer = new Archer(spawn.getX() + 50, spawn.getY());
            Enemy dead = new NormalRobot(map);
            dead.takeDamage(60);
            Enemy escaped = new NormalRobot(map);
            escaped.move(1000);
            Enemy outOfRange = new NormalRobot(map);
            outOfRange.move(3);
            Enemy first = new NormalRobot(map);
            Enemy closer = new NormalRobot(map);
            closer.move(0.5);

            Enemy selected = archer.findTarget(List.of(dead, escaped, outOfRange, first, closer));

            assertSame(first, selected);
        }

        @Test
        void returnsNoTargetForAnEmptyEnemyList() {
            Hero mage = new Mage(spawn.getX(), spawn.getY());

            assertNull(mage.findTarget(List.of()));
        }
    }

    @Nested
    @DisplayName("Attack cooldown")
    class Cooldown {
        @Test
        void cooldownBlocksEachHeroUntilItsOwnIntervalHasElapsed() {
            Hero[] heroes = {new Archer(0, 0), new Gunner(0, 0), new Mage(0, 0)};

            for (Hero hero : heroes) {
                assertTrue(hero.canAttack());
                hero.resetCooldown();
                assertFalse(hero.canAttack());

                double halfInterval = hero.getAttackInterval() / 2;
                hero.updateCooldown(halfInterval);
                assertFalse(hero.canAttack());
                hero.updateCooldown(halfInterval);
                assertTrue(hero.canAttack());
            }
        }

        @Test
        void invalidElapsedTimeDoesNotAdvanceCooldown() {
            Hero archer = new Archer(0, 0);
            archer.resetCooldown();

            archer.updateCooldown(-1);
            archer.updateCooldown(0);
            archer.updateCooldown(Double.NaN);
            archer.updateCooldown(Double.POSITIVE_INFINITY);

            assertFalse(archer.canAttack());
            archer.updateCooldown(10);
            assertTrue(archer.canAttack());
        }
    }

    @Nested
    @DisplayName("Single-target damage and splash damage")
    class AttackDamage {
        @Test
        void archerDamagesOnlyTheSelectedEnemy() {
            Hero archer = new Archer(spawn.getX(), spawn.getY());
            Enemy target = new NormalRobot(map);
            Enemy nearby = new NormalRobot(map);
            List<Enemy> enemies = List.of(target, nearby);

            archer.attack(archer.findTarget(enemies), enemies);

            assertEquals(50, target.getHp());
            assertEquals(60, nearby.getHp());
        }

        @Test
        void mageDamagesOnlyTheSelectedEnemy() {
            Hero mage = new Mage(spawn.getX(), spawn.getY());
            Enemy target = new NormalRobot(map);
            Enemy nearby = new NormalRobot(map);
            List<Enemy> enemies = List.of(target, nearby);

            mage.attack(mage.findTarget(enemies), enemies);

            assertEquals(20, target.getHp());
            assertEquals(60, nearby.getHp());
        }

        @Test
        void gunnerSplashIsCenteredOnTargetAndHitsItOnlyOnce() {
            Hero gunner = new Gunner(spawn.getX(), spawn.getY());
            Enemy target = new NormalRobot(map);
            target.move(1);
            Enemy nearby = new NormalRobot(map);
            nearby.move(1.5);
            Enemy tooFarFromTarget = new NormalRobot(map);
            List<Enemy> enemies = List.of(target, nearby, tooFarFromTarget);

            gunner.attack(gunner.findTarget(enemies), enemies);

            assertFalse(gunner.isInRange(nearby));
            assertTrue(gunner.isInRange(tooFarFromTarget));
            assertEquals(35, target.getHp());
            assertEquals(35, nearby.getHp());
            assertEquals(60, tooFarFromTarget.getHp());
        }

        @Test
        void gunnerHitsTheSplashBoundaryButSkipsAnEnemyThatReachedBase() {
            Point2D base = map.getWaypoints().getLast();
            Hero gunner = new Gunner(base.getX() - 25, base.getY());
            Enemy target = new NormalRobot(map);
            Enemy boundary = new NormalRobot(map);
            Enemy escaped = new NormalRobot(map);
            target.move(timeToBase(target) - 25 / target.getSpeed());
            boundary.move(timeToBase(boundary) - 75 / boundary.getSpeed());
            escaped.move(1000);

            gunner.attack(target, List.of(target, boundary, escaped));

            assertEquals(50, target.getX() - boundary.getX(), EPSILON);
            assertEquals(35, boundary.getHp());
            assertEquals(60, escaped.getHp());
        }
    }

    @Nested
    @DisplayName("Hero upgrades and level cap")
    class Upgrades {
        @Test
        void upgradeAddsDamageAndRangeAndRaisesTheNextUpgradeCost() {
            Hero[] heroes = {new Archer(0, 0), new Gunner(0, 0), new Mage(0, 0)};

            for (Hero hero : heroes) {
                int initialDamage = hero.getDamage();
                int purchaseCost = hero.getCost();
                double initialRange = hero.getRange();
                double interval = hero.getAttackInterval();
                assertEquals(75, hero.getUpgradeCost());

                hero.upgrade();

                assertEquals(2, hero.getLevel());
                assertEquals(initialDamage + 5, hero.getDamage());
                assertEquals(initialRange + 10, hero.getRange(), EPSILON);
                assertEquals(150, hero.getUpgradeCost());
                assertEquals(interval, hero.getAttackInterval(), EPSILON);
                assertEquals(purchaseCost, hero.getCost());
            }
        }

        @Test
        void heroesCannotUpgradePastLevelThree() {
            Hero[] heroes = {new Archer(0, 0), new Gunner(0, 0), new Mage(0, 0)};

            for (Hero hero : heroes) {
                hero.upgrade();
                hero.upgrade();
                assertEquals(3, hero.getLevel());
                assertFalse(hero.canUpgrade());
                int maxDamage = hero.getDamage();
                double maxRange = hero.getRange();

                hero.upgrade();

                assertEquals(3, hero.getLevel());
                assertEquals(maxDamage, hero.getDamage());
                assertEquals(maxRange, hero.getRange(), EPSILON);
            }
        }
    }

    private void assertInitialStats(Hero hero, double x, double y, int damage, double range,
                                    double interval, int cost) {
        assertEquals(x, hero.getX(), EPSILON);
        assertEquals(y, hero.getY(), EPSILON);
        assertEquals(1, hero.getLevel());
        assertEquals(damage, hero.getDamage());
        assertEquals(range, hero.getRange(), EPSILON);
        assertEquals(interval, hero.getAttackInterval(), EPSILON);
        assertEquals(cost, hero.getCost());
        assertTrue(hero.canAttack());
    }

    private double timeToBase(Enemy enemy) {
        List<Point2D> waypoints = map.getWaypoints();
        double distance = 0;
        for (int i = 1; i < waypoints.size(); i++) {
            distance += waypoints.get(i - 1).distance(waypoints.get(i));
        }
        return distance / enemy.getSpeed();
    }
}
