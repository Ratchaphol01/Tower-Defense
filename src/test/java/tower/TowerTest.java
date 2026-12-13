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
        // สร้าง Archer ที่ (12, 34) ต้องเริ่มเลเวล 1 พร้อมยิง ราคา 100 Gold
        // เช็กดาเมจ 10 ระยะ 150 และช่วงห่างระหว่างการยิง 0.5 วินาที
        @Test
        void archerConstructorInitializesPositionAndStats() {
            Hero archer = new Archer(12, 34);

            assertInitialStats(archer, 12, 34, 10, 150, 0.5, 100);
        }

        // สร้าง Gunner ที่ (25.5, 40) ต้องเริ่มเลเวล 1 พร้อมยิง ราคา 200 Gold
        // เช็กดาเมจ 25 ระยะ 120 และช่วงห่างระหว่างการยิง 1.5 วินาที
        @Test
        void gunnerConstructorInitializesPositionAndStats() {
            Hero gunner = new Gunner(25.5, 40);

            assertInitialStats(gunner, 25.5, 40, 25, 120, 1.5, 200);
        }

        // สร้าง Mage ที่ (90, 30.5) ต้องเริ่มเลเวล 1 พร้อมยิง ราคา 150 Gold
        // เช็กดาเมจ 40 ระยะ 180 และช่วงห่างระหว่างการยิง 2 วินาที
        @Test
        void mageConstructorInitializesPositionAndStats() {
            Hero mage = new Mage(90, 30.5);

            assertInitialStats(mage, 90, 30.5, 40, 180, 2.0, 150);
        }
    }

    @Nested
    @DisplayName("Target selection and attack range")
    class TargetSelection {
        // วาง Archer, Gunner และ Mage ห่างจากศัตรูพอดีระยะ 150, 120 และ 180 ตามลำดับ
        // ทุกตัวต้องเช็ก isInRange() ผ่าน และ findTarget() ต้องคืนศัตรูตัวนั้น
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

        // วางฮีโร่ทั้งสามไกลเกินระยะของตัวเอง 1 หน่วย แล้วลองหาเป้า
        // isInRange() ต้องได้ false และ findTarget() ต้องได้ null ศัตรูยังมี 60 HP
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

        // ให้ Archer เลือกจากลิสต์ที่ขึ้นต้นด้วยศัตรูที่ตาย ถึงฐาน และอยู่นอกระยะ
        // findTarget() ต้องเลือก first ซึ่งยิงได้ก่อนในลิสต์ แม้ closer จะอยู่ใกล้กว่า
        @Test
        void choosesFirstEligibleEnemyInListOrder() {
            Hero archer = new Archer(spawn.getX() + 50, spawn.getY());
            Enemy dead = new NormalRobot(map);
            dead.takeDamage(60);
            Enemy escaped = new NormalRobot(map);
            escaped.move(1000);
            Enemy outOfRange = new NormalRobot(map);
            outOfRange.move(3);
            // เตรียมสองตัวที่ยิงได้ โดยให้ตัวที่มาทีหลังอยู่ใกล้ Archer มากกว่า
            Enemy first = new NormalRobot(map);
            Enemy closer = new NormalRobot(map);
            closer.move(0.5);

            Enemy selected = archer.findTarget(List.of(dead, escaped, outOfRange, first, closer));

            assertSame(first, selected);
        }

        // วาง Mage ที่จุดเกิดแล้วส่งลิสต์ว่างให้ findTarget() ต้องได้ null
        @Test
        void returnsNoTargetForAnEmptyEnemyList() {
            Hero mage = new Mage(spawn.getX(), spawn.getY());

            assertNull(mage.findTarget(List.of()));
        }
    }

    @Nested
    @DisplayName("Attack cooldown")
    class Cooldown {
        // เช็กว่าฮีโร่ทั้งสามเริ่มพร้อมยิง พอเรียก resetCooldown() ต้องยิงไม่ได้
        // เดินเวลาไปครึ่งรอบยังยิงไม่ได้ ต้องครบช่วงโจมตีของแต่ละตัวจึงยิงได้อีกครั้ง
        @Test
        void cooldownBlocksEachHeroUntilItsOwnIntervalHasElapsed() {
            Hero[] heroes = {new Archer(0, 0), new Gunner(0, 0), new Mage(0, 0)};

            for (Hero hero : heroes) {
                assertTrue(hero.canAttack());
                hero.resetCooldown();
                assertFalse(hero.canAttack());

                // แบ่งเวลารอเป็นสองช่วงเท่ากันเพื่อเช็กทั้งก่อนครบและตอนครบคูลดาวน์
                double halfInterval = hero.getAttackInterval() / 2;
                hero.updateCooldown(halfInterval);
                assertFalse(hero.canAttack());
                hero.updateCooldown(halfInterval);
                assertTrue(hero.canAttack());
            }
        }

        // เริ่มคูลดาวน์ของ Archer แล้วส่ง -1, 0, NaN และบวกอนันต์ให้ updateCooldown()
        // ต้องยังยิงไม่ได้ พอเดินเวลาด้วยค่า 10 วินาทีจึงกลับมายิงได้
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
        // ให้ Archer เลือกเป้าจาก NormalRobot สองตัวที่จุดเกิดแล้วโจมตี
        // target ต้องเหลือ 50 HP ส่วน nearby ยังมี 60 HP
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

        // ให้ Mage เลือกเป้าจาก NormalRobot สองตัวที่จุดเกิดแล้วโจมตี
        // target ต้องเหลือ 20 HP ส่วน nearby ยังมี 60 HP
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

        // ให้ Gunner ยิง target ที่เดินไป 1 วินาที ทั้ง target และ nearby ต้องเหลือ 35 HP
        // แม้ nearby อยู่นอกระยะยิงก็โดนระเบิด ส่วน tooFarFromTarget อยู่ในระยะยิงแต่ไกลจากจุดระเบิดจึงยังมี 60 HP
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

        // ให้ Gunner ยิง target ที่ห่างฐาน 25 หน่วย โดยมี boundary อยู่ห่างจากเป้า 50 หน่วยพอดี
        // boundary ต้องโดนระเบิดเหลือ 35 HP ส่วน escaped ที่ถึงฐานแล้วต้องยังมี 60 HP
        @Test
        void gunnerHitsTheSplashBoundaryButSkipsAnEnemyThatReachedBase() {
            Point2D base = map.getWaypoints().getLast();
            Hero gunner = new Gunner(base.getX() - 25, base.getY());
            Enemy target = new NormalRobot(map);
            Enemy boundary = new NormalRobot(map);
            Enemy escaped = new NormalRobot(map);
            // จัดให้ target กับ boundary อยู่ก่อนถึงฐาน 25 และ 75 หน่วยบนทางตรงช่วงสุดท้าย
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
        // เรียก upgrade() กับฮีโร่ทั้งสามจากเลเวล 1 ต้องขึ้นเลเวล 2 ดาเมจเพิ่ม 5 ระยะเพิ่ม 10
        // ค่าอัปเกรดต้องเพิ่มจาก 75 เป็น 150 Gold ส่วนราคาซื้อและช่วงห่างระหว่างการยิงคงเดิม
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

        // อัปเกรดฮีโร่ทั้งสามคนละสองครั้งจนถึงเลเวล 3 แล้วเช็กว่า canUpgrade() เป็น false
        // ลองเรียก upgrade() อีกครั้ง เลเวล ดาเมจ และระยะต้องคงเดิม
        @Test
        void heroesCannotUpgradePastLevelThree() {
            Hero[] heroes = {new Archer(0, 0), new Gunner(0, 0), new Mage(0, 0)};

            for (Hero hero : heroes) {
                hero.upgrade();
                hero.upgrade();
                assertEquals(3, hero.getLevel());
                assertFalse(hero.canUpgrade());
                // เก็บค่าตอนเลเวลเต็มไว้เทียบหลังลองอัปเกรดเกินเพดาน
                int maxDamage = hero.getDamage();
                double maxRange = hero.getRange();

                hero.upgrade();

                assertEquals(3, hero.getLevel());
                assertEquals(maxDamage, hero.getDamage());
                assertEquals(maxRange, hero.getRange(), EPSILON);
            }
        }
    }

    // เทียบตำแหน่งและค่าสถานะเริ่มต้น พร้อมเช็กว่าเลเวล 1 ยิงได้ทันที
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

    // รวมระยะทางทุกช่วงระหว่าง waypoint แล้วหารด้วยความเร็วเพื่อหาเวลาเดินถึงฐาน
    private double timeToBase(Enemy enemy) {
        List<Point2D> waypoints = map.getWaypoints();
        double distance = 0;
        for (int i = 1; i < waypoints.size(); i++) {
            distance += waypoints.get(i - 1).distance(waypoints.get(i));
        }
        return distance / enemy.getSpeed();
    }
}
