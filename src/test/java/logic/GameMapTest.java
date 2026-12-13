package logic;

import java.util.List;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameMapTest {
    private static final double EPSILON = 0.000001;
    private static final double UNITS_PER_PIXEL = 1232.0 / 2752;

    private GameMap map;

    @BeforeEach
    void setUp() {
        map = new GameMap();
    }

    @Nested
    @DisplayName("Constructor, platform centers, and road waypoints")
    class Construction {
        // อ่านตำแหน่งและขอบเขตของทั้ง 18 แท่นใน GameMap ใหม่ ทุกแท่นต้องอยู่ในแผนที่และวางฮีโร่ได้
        // เช็กว่าจุดวางอยู่กึ่งกลางแต่ละแท่น และเทียบแท่นแรกกับแท่นสุดท้ายกับพิกัดบนภาพ
        @Test
        void allEighteenPlatformsHaveBuildableCentersInsideTheMap() {
            List<Point2D> positions = map.getTowerPositions();
            List<Rectangle2D> platforms = map.getTowerPlatforms();

            assertEquals(18, positions.size());
            assertEquals(18, platforms.size());
            for (int i = 0; i < positions.size(); i++) {
                Rectangle2D platform = platforms.get(i);
                Point2D center = map.getTowerPosition(i);
                assertEquals(positions.get(i), center);
                assertEquals(platform.getMinX() + platform.getWidth() / 2, center.getX(), EPSILON);
                assertEquals(platform.getMinY() + platform.getHeight() / 2, center.getY(), EPSILON);
                assertTrue(platform.getMinX() >= 0 && platform.getMaxX() <= GameMap.WIDTH);
                assertTrue(platform.getMinY() >= 0 && platform.getMaxY() <= GameMap.HEIGHT);
                assertTrue(map.canPlaceTower(i));
            }
            assertImagePosition(258.5, 400, positions.getFirst());
            assertImagePosition(2150.5, 1437.5, positions.getLast());
        }

        // เรียก getWaypoints() แล้วเทียบทั้ง 6 จุดตามลำดับกับพิกัดบนภาพ
        // เส้นทางต้องเริ่มที่ (86, 249) ผ่านจุดเลี้ยว 4 จุด แล้วจบที่ฐาน (2665, 1288)
        @Test
        void constructorInitializesEntranceTurnsAndBaseInPathOrder() {
            List<Point2D> waypoints = map.getWaypoints();

            assertEquals(6, waypoints.size());
            assertImagePosition(86, 249, waypoints.get(0));
            assertImagePosition(776, 249, waypoints.get(1));
            assertImagePosition(776, 770, waypoints.get(2));
            assertImagePosition(1634, 770, waypoints.get(3));
            assertImagePosition(1634, 1288, waypoints.get(4));
            assertImagePosition(2665, 1288, waypoints.get(5));
        }
    }

    @Nested
    @DisplayName("Placement validation and occupancy reset")
    class Placement {
        // ลองเช็กและจองแท่น -1 กับ 18 ต้องได้ false ทั้งคู่
        // ถ้าขอพิกัดแท่น 18 ด้วย getTowerPosition() ต้องเกิด IndexOutOfBoundsException
        @Test
        void invalidPlatformIndicesCannotBeOccupied() {
            assertFalse(map.canPlaceTower(-1));
            assertFalse(map.canPlaceTower(18));
            assertFalse(map.occupyTowerPosition(-1));
            assertFalse(map.occupyTowerPosition(18));
            assertThrows(IndexOutOfBoundsException.class, () -> map.getTowerPosition(18));
        }

        // จองแท่น 0 สำเร็จแล้วลองจองซ้ำ ต้องวางและจองซ้ำไม่ได้ ส่วนแท่น 1 ยังว่าง
        @Test
        void occupiedPlatformRejectsAnotherPlacement() {
            assertTrue(map.occupyTowerPosition(0));

            assertFalse(map.canPlaceTower(0));
            assertFalse(map.occupyTowerPosition(0));
            assertTrue(map.canPlaceTower(1));
        }

        // จองแท่น 0 กับ 17 แล้วสร้าง GameMap ใหม่ ทั้งสองแท่นในแผนที่ใหม่ต้องว่าง
        // แผนที่เดิมยังจองแท่น 0 อยู่ และพิกัดแท่นทั้งสองแผนที่ต้องตรงกัน
        @Test
        void freshMapClearsOccupancyForTheNextGame() {
            map.occupyTowerPosition(0);
            map.occupyTowerPosition(17);

            GameMap freshMap = new GameMap();

            assertTrue(freshMap.canPlaceTower(0));
            assertTrue(freshMap.canPlaceTower(17));
            assertFalse(map.canPlaceTower(0));
            assertEquals(map.getTowerPositions(), freshMap.getTowerPositions());
        }
    }

    @Nested
    @DisplayName("Protection of map data")
    class MapData {
        // เรียก clear() กับลิสต์ที่อ่านจากแผนที่ทั้งสามชุด แล้วขอข้อมูลใหม่
        // ต้องยังมี waypoint 6 จุด แท่น 18 แท่น และจุดวาง 18 จุด
        @Test
        void clearingReturnedListsDoesNotChangeMapData() {
            map.getWaypoints().clear();
            map.getTowerPlatforms().clear();
            map.getTowerPositions().clear();

            assertEquals(6, map.getWaypoints().size());
            assertEquals(18, map.getTowerPlatforms().size());
            assertEquals(18, map.getTowerPositions().size());
        }
    }

    // แปลงพิกัดพิกเซลบนภาพเป็นหน่วยในเกมก่อนเทียบค่า X และ Y
    private void assertImagePosition(double x, double y, Point2D actual) {
        assertEquals(x * UNITS_PER_PIXEL, actual.getX(), EPSILON);
        assertEquals(y * UNITS_PER_PIXEL, actual.getY(), EPSILON);
    }
}
