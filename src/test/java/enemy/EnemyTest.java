package enemy;

import interfaces.Damageable;
import javafx.geometry.Point2D;
import logic.GameMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnemyTest {
    private static final double EPSILON = 0.000001;

    private GameMap map;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        map = new GameMap();
        enemy = new NormalRobot(map);
    }

    @Nested
    @DisplayName("Constructor, spawn position, and robot stats")
    class Construction {
        @Test
        void normalRobotConstructorInitializesHealthSpeedAndReward() {
            Enemy normal = new NormalRobot(map);

            assertInitialStats(normal, 60, 90, 15);
        }

        @Test
        void tankRobotConstructorInitializesHealthSpeedAndReward() {
            Enemy tank = new TankRobot(map);

            assertInitialStats(tank, 150, 45, 30);
        }

        @Test
        void bossRobotConstructorInitializesHealthSpeedAndReward() {
            Enemy boss = new BossRobot(map);

            assertInitialStats(boss, 1000, 25, 200);
        }

        @Test
        void startsAtTheEntranceAimingForTheSecondWaypoint() {
            assertPosition(map.getWaypoints().getFirst());
            assertEquals(1, enemy.getCurrentWaypoint());
            assertFalse(enemy.hasReachedBase());
        }
    }

    @Nested
    @DisplayName("Health, damage, and death")
    class Health {
        @Test
        void damageableLosesHealthWithoutChangingMaximumHealth() {
            Damageable damageable = enemy;

            damageable.takeDamage(21);

            assertEquals(39, enemy.getHp());
            assertEquals(60, enemy.getMaxHp());
            assertFalse(damageable.isDead());
        }

        @Test
        void zeroAndNegativeDamageLeaveHealthUnchanged() {
            enemy.takeDamage(15);

            enemy.takeDamage(0);
            enemy.takeDamage(-20);

            assertEquals(45, enemy.getHp());
        }

        @Test
        void exactLethalDamageSetsHealthToZeroAndKillsEnemy() {
            Damageable damageable = enemy;
            damageable.takeDamage(59);
            assertFalse(damageable.isDead());

            damageable.takeDamage(1);

            assertEquals(0, enemy.getHp());
            assertTrue(damageable.isDead());
        }

        @Test
        void damageBeyondRemainingHealthCannotMakeHealthNegative() {
            enemy.takeDamage(1000);
            enemy.takeDamage(15);

            assertEquals(0, enemy.getHp());
            assertTrue(enemy.isDead());
        }
    }

    @Nested
    @DisplayName("Movement, waypoints, and reaching base")
    class Movement {
        @Test
        void movesTowardNextWaypointBySpeedTimesElapsedTime() {
            Point2D spawn = map.getWaypoints().getFirst();

            enemy.move(0.5);

            assertPosition(spawn.add(45, 0));
            assertEquals(1, enemy.getCurrentWaypoint());
        }

        @Test
        void reachesWaypointAndContinuesDownTheNextSegment() {
            Point2D spawn = map.getWaypoints().getFirst();
            Point2D firstTurn = map.getWaypoints().get(1);
            double timeToTurn = spawn.distance(firstTurn) / enemy.getSpeed();

            enemy.move(timeToTurn);
            assertPosition(firstTurn);
            assertEquals(2, enemy.getCurrentWaypoint());

            enemy.move(0.25);

            assertPosition(firstTurn.add(0, 22.5));
        }

        @Test
        void largeTimeStepReachesBaseAndCannotMovePastIt() {
            enemy.move(1000);

            assertTrue(enemy.hasReachedBase());
            assertFalse(enemy.isDead());
            assertPosition(map.getWaypoints().getLast());

            enemy.move(1);
            assertPosition(map.getWaypoints().getLast());
        }

        @Test
        void deadEnemyDoesNotMove() {
            enemy.takeDamage(60);

            enemy.move(1);

            assertPosition(map.getWaypoints().getFirst());
        }

        @Test
        void invalidElapsedTimeDoesNotMoveEnemy() {
            enemy.move(0);
            enemy.move(-1);
            enemy.move(Double.NaN);
            enemy.move(Double.POSITIVE_INFINITY);

            assertPosition(map.getWaypoints().getFirst());
        }
    }

    private void assertPosition(Point2D expected) {
        assertEquals(expected.getX(), enemy.getX(), EPSILON);
        assertEquals(expected.getY(), enemy.getY(), EPSILON);
    }

    private void assertInitialStats(Enemy robot, int hp, double speed, int reward) {
        assertEquals(hp, robot.getHp());
        assertEquals(hp, robot.getMaxHp());
        assertEquals(speed, robot.getSpeed(), EPSILON);
        assertEquals(reward, robot.getReward());
        assertFalse(robot.isDead());
    }
}
