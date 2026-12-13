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
        // สร้าง NormalRobot แล้วเช็กว่าเริ่มด้วย HP เต็ม 60 ความเร็ว 90 และรางวัล 15 Gold
        @Test
        void normalRobotConstructorInitializesHealthSpeedAndReward() {
            Enemy normal = new NormalRobot(map);

            assertInitialStats(normal, 60, 90, 15);
        }

        // สร้าง TankRobot แล้วเช็กว่าเริ่มด้วย HP เต็ม 150 ความเร็ว 45 และรางวัล 30 Gold
        @Test
        void tankRobotConstructorInitializesHealthSpeedAndReward() {
            Enemy tank = new TankRobot(map);

            assertInitialStats(tank, 150, 45, 30);
        }

        // สร้าง BossRobot แล้วเช็กว่าเริ่มด้วย HP เต็ม 1000 ความเร็ว 25 และรางวัล 200 Gold
        @Test
        void bossRobotConstructorInitializesHealthSpeedAndReward() {
            Enemy boss = new BossRobot(map);

            assertInitialStats(boss, 1000, 25, 200);
        }

        // ดูตำแหน่ง NormalRobot ตอนเกิด ต้องอยู่ที่จุดแรกและกำลังมุ่งไป waypoint ดัชนี 1
        // ตอนนี้ hasReachedBase() ต้องเป็น false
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
        // เรียก takeDamage(21) ผ่าน Damageable ตอนมี 60 HP
        // ศัตรูต้องยังมีชีวิต เหลือ 39 HP และ HP สูงสุดยังเป็น 60
        @Test
        void damageableLosesHealthWithoutChangingMaximumHealth() {
            Damageable damageable = enemy;

            damageable.takeDamage(21);

            assertEquals(39, enemy.getHp());
            assertEquals(60, enemy.getMaxHp());
            assertFalse(damageable.isDead());
        }

        // ลด HP จาก 60 เหลือ 45 แล้วลองส่ง 0 กับ -20 ให้ takeDamage() ค่า HP ต้องยังเป็น 45
        @Test
        void zeroAndNegativeDamageLeaveHealthUnchanged() {
            enemy.takeDamage(15);

            enemy.takeDamage(0);
            enemy.takeDamage(-20);

            assertEquals(45, enemy.getHp());
        }

        // ให้ศัตรูที่มี 60 HP รับดาเมจ 59 ก่อน ต้องยังมีชีวิต
        // พอโดนอีก 1 พอดี HP ต้องเหลือ 0 และ isDead() ต้องเป็น true
        @Test
        void exactLethalDamageSetsHealthToZeroAndKillsEnemy() {
            Damageable damageable = enemy;
            damageable.takeDamage(59);
            assertFalse(damageable.isDead());

            damageable.takeDamage(1);

            assertEquals(0, enemy.getHp());
            assertTrue(damageable.isDead());
        }

        // ให้ NormalRobot รับดาเมจ 1000 แล้วซ้ำอีก 15 ต้องตายและ HP หยุดที่ 0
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
        // ให้ NormalRobot ความเร็ว 90 เดิน 0.5 วินาทีจากจุดเกิด
        // ค่า X ต้องเพิ่ม 45 ค่า Y เท่าเดิม และยังมุ่งไป waypoint ดัชนี 1
        @Test
        void movesTowardNextWaypointBySpeedTimesElapsedTime() {
            Point2D spawn = map.getWaypoints().getFirst();

            enemy.move(0.5);

            assertPosition(spawn.add(45, 0));
            assertEquals(1, enemy.getCurrentWaypoint());
        }

        // คำนวณเวลาเดินถึงจุดเลี้ยวแรกแล้วเรียก move() ให้ถึงพอดี เป้าถัดไปต้องเป็นดัชนี 2
        // เดินต่ออีก 0.25 วินาที ค่า Y ต้องเพิ่ม 22.5 โดยค่า X คงที่
        @Test
        void reachesWaypointAndContinuesDownTheNextSegment() {
            Point2D spawn = map.getWaypoints().getFirst();
            Point2D firstTurn = map.getWaypoints().get(1);
            double timeToTurn = spawn.distance(firstTurn) / enemy.getSpeed();

            // เดินให้ถึงจุดเลี้ยวพอดี แล้วเช็กว่าเปลี่ยนเป้าหมายก่อนเดินต่อ
            enemy.move(timeToTurn);
            assertPosition(firstTurn);
            assertEquals(2, enemy.getCurrentWaypoint());

            enemy.move(0.25);

            assertPosition(firstTurn.add(0, 22.5));
        }

        // เรียก move(1000) ให้เดินถึงฐาน ศัตรูต้องยังมีชีวิตและอยู่ที่จุดสุดท้าย
        // ลองเดินต่ออีก 1 วินาทีก็ต้องหยุดอยู่ที่เดิม
        @Test
        void largeTimeStepReachesBaseAndCannotMovePastIt() {
            enemy.move(1000);

            assertTrue(enemy.hasReachedBase());
            assertFalse(enemy.isDead());
            assertPosition(map.getWaypoints().getLast());

            enemy.move(1);
            assertPosition(map.getWaypoints().getLast());
        }

        // ให้ NormalRobot รับดาเมจ 60 จนตายที่จุดเกิด แล้วเรียก move(1) ตำแหน่งต้องยังตรงกับจุดเกิด
        @Test
        void deadEnemyDoesNotMove() {
            enemy.takeDamage(60);

            enemy.move(1);

            assertPosition(map.getWaypoints().getFirst());
        }

        // ลองเรียก move() ด้วยเวลา 0, -1, NaN และบวกอนันต์ ศัตรูต้องยังอยู่ที่จุดเกิด
        @Test
        void invalidElapsedTimeDoesNotMoveEnemy() {
            enemy.move(0);
            enemy.move(-1);
            enemy.move(Double.NaN);
            enemy.move(Double.POSITIVE_INFINITY);

            assertPosition(map.getWaypoints().getFirst());
        }
    }

    // เทียบทั้ง X และ Y โดยยอมให้คลาดเคลื่อนได้ไม่เกิน EPSILON
    private void assertPosition(Point2D expected) {
        assertEquals(expected.getX(), enemy.getX(), EPSILON);
        assertEquals(expected.getY(), enemy.getY(), EPSILON);
    }

    // เช็กว่าเริ่มด้วย HP เต็ม ยังมีชีวิต และมีความเร็วกับรางวัลตรงตามชนิดหุ่น
    private void assertInitialStats(Enemy robot, int hp, double speed, int reward) {
        assertEquals(hp, robot.getHp());
        assertEquals(hp, robot.getMaxHp());
        assertEquals(speed, robot.getSpeed(), EPSILON);
        assertEquals(reward, robot.getReward());
        assertFalse(robot.isDead());
    }
}
