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
        // สร้าง ARROW จาก (12, 34) ไป (100, 150) แล้วอ่านค่าก่อนเรียก update()
        // ลูกธนูต้องอยู่ที่จุดยิง มี progress เป็น 0 และยังบินไม่จบ
        @Test
        void constructorStartsProjectileAtLaunchPositionWithZeroProgress() {
            Projectile arrow = new Projectile(Type.ARROW, 12, 34, 100, 150);

            assertEquals(Type.ARROW, arrow.getType());
            assertEquals(12, arrow.getCurrentX(), EPSILON);
            assertEquals(34, arrow.getCurrentY(), EPSILON);
            assertEquals(0, arrow.getProgress(), EPSILON);
            assertFalse(arrow.isFinished());
        }

        // สร้าง EXPLOSIVE ที่ยิงจาก (25, 40) ไปจุดเดียวกัน แล้วเรียก update(0.175)
        // ตำแหน่งต้องคงเดิม มุมเป็น 0 องศา และยังบินไม่จบ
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
        // ยิง ARROW จาก (10, 20) ผ่านไป 0.075 วินาทีต้องอยู่ครึ่งทางที่ (50, 60) มุม 45 องศา
        // พอครบ 0.15 วินาทีต้องจบที่ (90, 100)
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

        // ยิง EXPLOSIVE จาก (0, 80) ด้วยมุมติดลบ ผ่านไป 0.175 วินาทีต้องอยู่ที่ (100, 48) มุม 0 องศา
        // พอครบ 0.35 วินาทีต้องตกที่ (200, 80) ด้วยมุมเป็นบวก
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

        // ยิง EXPLOSIVE ระยะสั้นจาก (10, 50) ไป (50, 50)
        // เรียก update(0.175) แล้วต้องอยู่ที่ (30, 40) หรือสูงขึ้นจากแนวยิง 10 หน่วย
        @Test
        void shortExplosiveShotUsesAnArcProportionalToDistance() {
            Projectile explosive = new Projectile(Type.EXPLOSIVE, 10, 50, 50, 50);

            explosive.update(0.175);

            assertPosition(explosive, 30, 40);
        }

        // ยิง MAGIC ไปทางซ้ายจาก (80, 40) ผ่านไป 0.2 วินาทีต้องอยู่ที่ (50, 40) มุม 180 องศา
        // พอครบ 0.4 วินาทีต้องจบที่ (20, 40)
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
        // ยิง EXPLOSIVE จาก (0, 0) แล้วเรียก update(100) สองครั้งให้เกินเวลาบิน
        // กระสุนต้องบินจบที่ (80, 40) และ progress หยุดที่ 1
        @Test
        void largeTimeStepAndLaterUpdatesCannotOvershootTheDestination() {
            Projectile shot = new Projectile(Type.EXPLOSIVE, 0, 0, 80, 40);

            shot.update(100);
            shot.update(100);

            assertTrue(shot.isFinished());
            assertEquals(1, shot.getProgress(), EPSILON);
            assertPosition(shot, 80, 40);
        }

        // สร้าง ARROW แล้วเรียก update() ด้วยเวลา 0, -1, NaN และบวกอนันต์
        // ลูกธนูต้องยังอยู่ที่จุดยิง (10, 20) และยังบินไม่จบ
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

        // ยิง ARROW ไปที่พิกัดของ NormalRobot แล้วทำให้ศัตรูตายตอนผ่านไป 0.075 วินาที
        // หลังบินต่ออีก 0.075 วินาที ศัตรูต้องตายและลูกธนูต้องจบที่พิกัดเดิมของเป้า
        @Test
        void projectileReachesTheOriginalCoordinatesEvenIfEnemyDiesInFlight() {
            Enemy enemy = new NormalRobot(new GameMap());
            // จำพิกัดตอนยิงไว้สำหรับตรวจปลายทางหลังศัตรูตาย
            double targetX = enemy.getX();
            double targetY = enemy.getY();
            Projectile arrow = new Projectile(Type.ARROW, 0, 0, targetX, targetY);
            arrow.update(0.075);

            // ให้ศัตรูตายตอนลูกธนูบินได้ครึ่งทาง แล้วบินต่ออีกครึ่งที่เหลือ
            enemy.takeDamage(enemy.getHp());
            arrow.update(0.075);

            assertTrue(enemy.isDead());
            assertTrue(arrow.isFinished());
            assertPosition(arrow, targetX, targetY);
        }
    }

    // เทียบพิกัดกระสุนทั้งสองแกน โดยเผื่อความคลาดเคลื่อนของทศนิยมไว้ EPSILON
    private void assertPosition(Projectile projectile, double x, double y) {
        assertEquals(x, projectile.getCurrentX(), EPSILON);
        assertEquals(y, projectile.getCurrentY(), EPSILON);
    }
}
