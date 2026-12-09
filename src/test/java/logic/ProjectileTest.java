package logic;

import enemy.Enemy;
import enemy.NormalRobot;
import logic.Projectile.Type;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProjectileTest {
    private static final double EPSILON = 0.000001;

    @Nested
    @DisplayName("Constructor, launch position, and zero-distance shots")
    class Construction {
        @Test
        void constructorStartsProjectileAtLaunchPositionWithZeroProgress() {
            Projectile arrow = new Projectile(Type.ARROW, 12, 34, 100, 150);

            assertEquals(Type.ARROW, arrow.getType());
            assertEquals(12, arrow.getCurrentX(), EPSILON);
            assertEquals(34, arrow.getCurrentY(), EPSILON);
            assertEquals(0, arrow.getProgress(), EPSILON);
            assertFalse(arrow.isFinished());
        }

        @Test
        void constructorAcceptsTheSameLaunchAndTargetCoordinates() {
            Projectile shot = new Projectile(Type.EXPLOSIVE, 25, 40, 25, 40);

            shot.update(0.175);

            assertPosition(shot, 25, 40);
            assertEquals(0, shot.getRotation(), EPSILON);
            assertFalse(shot.isFinished());
        }
    }

    @Nested
    @DisplayName("Arrow, explosive, and magic trajectories")
    class Trajectory {
        @Test
        void arrowFollowsAStraightLineAndFinishesAfterPointOneFiveSeconds() {
            Projectile arrow = new Projectile(Type.ARROW, 10, 20, 90, 100);

            arrow.update(0.075);

            assertPosition(arrow, 50, 60);
            assertEquals(0.5, arrow.getProgress(), EPSILON);
            assertEquals(45, arrow.getRotation(), EPSILON);
            assertFalse(arrow.isFinished());

            arrow.update(0.075);

            assertTrue(arrow.isFinished());
            assertPosition(arrow, 90, 100);
        }

        @Test
        void explosiveTravelsOnAnArcAndFinishesAfterPointThreeFiveSeconds() {
            Projectile explosive = new Projectile(Type.EXPLOSIVE, 0, 80, 200, 80);
            assertEquals(Type.EXPLOSIVE, explosive.getType());
            assertTrue(explosive.getRotation() < 0);

            explosive.update(0.175);

            assertPosition(explosive, 100, 48);
            assertEquals(0, explosive.getRotation(), EPSILON);
            assertFalse(explosive.isFinished());

            explosive.update(0.175);

            assertTrue(explosive.isFinished());
            assertPosition(explosive, 200, 80);
            assertTrue(explosive.getRotation() > 0);
        }

        @Test
        void shortExplosiveShotUsesAnArcProportionalToDistance() {
            Projectile explosive = new Projectile(Type.EXPLOSIVE, 10, 50, 50, 50);

            explosive.update(0.175);

            assertPosition(explosive, 30, 40);
        }

        @Test
        void magicFollowsAStraightLineAndFinishesAfterPointFourSeconds() {
            Projectile magic = new Projectile(Type.MAGIC, 80, 40, 20, 40);
            assertEquals(Type.MAGIC, magic.getType());

            magic.update(0.20);

            assertPosition(magic, 50, 40);
            assertEquals(180, magic.getRotation(), EPSILON);
            assertFalse(magic.isFinished());

            magic.update(0.20);

            assertTrue(magic.isFinished());
            assertPosition(magic, 20, 40);
        }
    }

    @Nested
    @DisplayName("Impact, time-step boundaries, and dead targets")
    class Completion {
        @Test
        void largeTimeStepAndLaterUpdatesCannotOvershootTheDestination() {
            Projectile shot = new Projectile(Type.EXPLOSIVE, 0, 0, 80, 40);

            shot.update(100);
            shot.update(100);

            assertTrue(shot.isFinished());
            assertEquals(1, shot.getProgress(), EPSILON);
            assertPosition(shot, 80, 40);
        }

        @Test
        void invalidElapsedTimeDoesNotMoveAProjectile() {
            Projectile shot = new Projectile(Type.ARROW, 10, 20, 100, 200);

            shot.update(0);
            shot.update(-1);
            shot.update(Double.NaN);
            shot.update(Double.POSITIVE_INFINITY);

            assertPosition(shot, 10, 20);
            assertFalse(shot.isFinished());
        }

        @Test
        void projectileReachesTheOriginalCoordinatesEvenIfEnemyDiesInFlight() {
            Enemy enemy = new NormalRobot(new GameMap());
            double targetX = enemy.getX();
            double targetY = enemy.getY();
            Projectile arrow = new Projectile(Type.ARROW, 0, 0, targetX, targetY);
            arrow.update(0.075);

            enemy.takeDamage(enemy.getHp());
            arrow.update(0.075);

            assertTrue(enemy.isDead());
            assertTrue(arrow.isFinished());
            assertPosition(arrow, targetX, targetY);
        }
    }

    private void assertPosition(Projectile projectile, double x, double y) {
        assertEquals(x, projectile.getCurrentX(), EPSILON);
        assertEquals(y, projectile.getCurrentY(), EPSILON);
    }
}
