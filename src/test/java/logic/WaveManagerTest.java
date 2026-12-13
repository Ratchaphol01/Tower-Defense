package logic;

import enemy.BossRobot;
import enemy.Enemy;
import enemy.NormalRobot;
import enemy.TankRobot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaveManagerTest {
    private static final double SPAWN_DELAY = 0.8;

    private WaveManager waves;

    @BeforeEach
    void setUp() {
        waves = new WaveManager(new GameMap());
    }

    @Nested
    @DisplayName("Constructor and initial wave state")
    class Construction {
        // สร้าง WaveManager แล้วเช็กว่าอยู่เวฟ 0 จาก 5 คิวว่าง ยังไม่เริ่มและยังไม่จบเกม
        // ลองเรียก update(10) ก็ต้องไม่มีศัตรูออกมา
        @Test
        void constructorStartsIdleWithNoQueuedEnemies() {
            assertEquals(0, waves.getCurrentWave());
            assertEquals(5, WaveManager.getTotalWaves());
            assertEquals(0, waves.getRemainingToSpawn());
            assertFalse(waves.isWaveActive());
            assertFalse(waves.hasCompletedAllWaves());
            assertNull(waves.update(10));
        }
    }

    @Nested
    @DisplayName("Wave start, spawn timing, and robot composition")
    class Spawning {
        // เรียก startNextWave() ครั้งแรกต้องสำเร็จ เวฟ 1 ต้องเริ่มทำงานและมีศัตรูรอเกิด 8 ตัว
        @Test
        void startingFirstWaveQueuesEightEnemies() {
            assertTrue(waves.startNextWave());

            assertEquals(1, waves.getCurrentWave());
            assertEquals(8, waves.getRemainingToSpawn());
            assertTrue(waves.isWaveActive());
        }

        // เริ่มเวฟแรกแล้วเรียก update(0) ต้องได้ตัวแรกทันที รอ 0.75 วินาทียังไม่ได้ตัวถัดไป
        // เพิ่มอีก 0.05 ให้ครบ 0.8 วินาที ต้องได้ตัวที่สองและเหลือในคิว 6 ตัว
        @Test
        void firstEnemySpawnsImmediatelyAndNextWaitsForSpawnDelay() {
            waves.startNextWave();

            assertNotNull(waves.update(0));
            assertNull(waves.update(0.75));
            assertNotNull(waves.update(0.05));
            assertEquals(6, waves.getRemainingToSpawn());
        }

        // เริ่มเวฟแล้วส่ง -1, NaN และบวกอนันต์ให้ update() ต้องไม่มีศัตรูออกมาและคิวยังครบ 8 ตัว
        // พอเรียก update(0) ต้องปล่อยตัวแรกได้ตามปกติ
        @Test
        void invalidElapsedTimeDoesNotSpawnOrConsumeAnEnemy() {
            waves.startNextWave();

            assertNull(waves.update(-1));
            assertNull(waves.update(Double.NaN));
            assertNull(waves.update(Double.POSITIVE_INFINITY));

            assertEquals(8, waves.getRemainingToSpawn());
            assertNotNull(waves.update(0));
        }

        // เริ่มเวฟ 1 แล้วเรียก startNextWave() ซ้ำ ต้องได้ false เลขเวฟยังเป็น 1 และคิวยังมี 8 ตัว
        @Test
        void activeWaveCannotBeStartedTwice() {
            waves.startNextWave();

            assertFalse(waves.startNextWave());
            assertEquals(1, waves.getCurrentWave());
            assertEquals(8, waves.getRemainingToSpawn());
        }

        // เริ่มทีละเวฟจนครบ 5 เวฟ แล้วปล่อยศัตรูทุก 0.8 วินาทีเพื่อตรวจจำนวนและลำดับตามอาร์เรย์
        // NormalRobot ต้องมาก่อน TankRobot และมี BossRobot 1 ตัวท้ายเวฟ 5 แต่ละเวฟต้องเคลียร์ได้เมื่อคิวหมด
        @Test
        void wavesProgressWithTheirConfiguredRobotComposition() {
            int[] normalCounts = {8, 12, 15, 20, 15};
            int[] tankCounts = {0, 2, 5, 8, 10};
            int[] bossCounts = {0, 0, 0, 0, 1};

            // ใช้ดัชนีเดียวกันอ่านจำนวนหุ่นแต่ละชนิดของเวฟนี้
            for (int i = 0; i < normalCounts.length; i++) {
                assertTrue(waves.startNextWave());
                assertEquals(i + 1, waves.getCurrentWave());
                int total = normalCounts[i] + tankCounts[i] + bossCounts[i];
                assertEquals(total, waves.getRemainingToSpawn());
                // ดูว่าศัตรูแต่ละตัวออกมาตามลำดับ NormalRobot ตามด้วย TankRobot แล้วจึงเป็น BossRobot
                for (int n = 0; n < total; n++) {
                    Enemy enemy = waves.update(SPAWN_DELAY);
                    if (n < normalCounts[i]) {
                        assertInstanceOf(NormalRobot.class, enemy);
                    } else if (n < normalCounts[i] + tankCounts[i]) {
                        assertInstanceOf(TankRobot.class, enemy);
                    } else {
                        assertInstanceOf(BossRobot.class, enemy);
                    }
                }
                assertEquals(0, waves.getRemainingToSpawn());
                assertTrue(waves.completeWaveIfCleared(0));
            }
        }
    }

    @Nested
    @DisplayName("Wave completion, final wave, and reset")
    class Progression {
        // เริ่มเวฟ 1 แล้วลองจบเวฟทั้งตอนยังมีคิวและตอนปล่อยครบ 8 ตัวแต่เหลือในสนาม 1 ตัว
        // ต้องจบได้ครั้งเดียวเมื่อทั้งคิวและสนามว่าง และยังไม่ถือว่าผ่านครบทุกเวฟ
        @Test
        void waveCompletesOnlyWhenQueueAndBattlefieldAreEmpty() {
            waves.startNextWave();
            assertFalse(waves.completeWaveIfCleared(0));
            for (int i = 0; i < 8; i++) {
                assertNotNull(waves.update(SPAWN_DELAY));
            }

            assertNull(waves.update(SPAWN_DELAY));
            // คิวหมดแล้ว แต่ยังเหลือศัตรูในสนาม 1 ตัว เวฟจึงต้องทำงานต่อ
            assertFalse(waves.completeWaveIfCleared(1));
            assertTrue(waves.isWaveActive());
            assertTrue(waves.completeWaveIfCleared(0));
            assertFalse(waves.isWaveActive());
            assertFalse(waves.hasCompletedAllWaves());
            assertFalse(waves.completeWaveIfCleared(0));
        }

        // จำลอง 5 เวฟโดยปล่อยศัตรูจนหมดคิวแล้วเรียก completeWaveIfCleared(0) ทุกเวฟ
        // หลังเคลียร์เวฟ 5 ต้องถือว่าผ่านครบ ไม่มีเวฟทำงานอยู่ และเริ่มเวฟ 6 ไม่ได้
        @Test
        void clearingFinalWaveMarksGameCompleteAndRejectsAnotherWave() {
            // เริ่มทีละเวฟแล้วปล่อยศัตรูให้ครบตามจำนวนในคิวก่อนแจ้งว่าสนามว่าง
            for (int wave = 1; wave <= 5; wave++) {
                assertTrue(waves.startNextWave());
                int total = waves.getRemainingToSpawn();
                for (int i = 0; i < total; i++) {
                    assertNotNull(waves.update(SPAWN_DELAY));
                }
                assertFalse(waves.hasCompletedAllWaves());
                assertTrue(waves.completeWaveIfCleared(0));
            }

            // เคลียร์เวฟสุดท้ายแล้ว ลองเริ่มอีกครั้งเพื่อเช็กว่าเกมหยุดที่เวฟ 5
            assertEquals(5, waves.getCurrentWave());
            assertTrue(waves.hasCompletedAllWaves());
            assertFalse(waves.isWaveActive());
            assertFalse(waves.startNextWave());
        }

        // ปล่อยตัวแรกแล้วเรียก cancelWave() คิวต้องว่าง เวฟ 1 หยุดปล่อยศัตรูและยังไม่ถือว่าจบเกม
        // สร้าง WaveManager ใหม่แล้วเริ่มอีกครั้ง ต้องได้เวฟ 1 พร้อมคิว 8 ตัว
        @Test
        void cancelClearsSpawnQueueAndFreshManagerRestartsProgression() {
            waves.startNextWave();
            waves.update(0);

            waves.cancelWave();

            assertEquals(0, waves.getRemainingToSpawn());
            assertEquals(1, waves.getCurrentWave());
            assertFalse(waves.isWaveActive());
            assertFalse(waves.hasCompletedAllWaves());
            assertNull(waves.update(SPAWN_DELAY));

            // ลองเริ่มเกมด้วยตัวจัดการคนละตัวกับที่เพิ่งยกเลิกเวฟ
            WaveManager freshWaves = new WaveManager(new GameMap());
            assertTrue(freshWaves.startNextWave());
            assertEquals(1, freshWaves.getCurrentWave());
            assertEquals(8, freshWaves.getRemainingToSpawn());
        }
    }
}
