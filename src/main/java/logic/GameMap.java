package logic;

import java.util.ArrayList;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;

/**
 * Defines the battlefield dimensions, route and placement platforms shared by the simulation and
 * view. It converts source image pixels into map units and keeps occupancy private. One map is
 * created per game session.
 */
public class GameMap {
    /** Battlefield width in logical map units before view scaling. */
    public static final double WIDTH = 1232;
    /** Scale from source artwork pixels to logical map units. */
    private static final double UNITS_PER_PIXEL = WIDTH / 2752;
    /** Battlefield height in map units, preserving the source image's aspect ratio. */
    public static final double HEIGHT = 1536 * UNITS_PER_PIXEL;

    /** Route points in traversal order, from entrance to base. */
    private final ArrayList<Point2D> waypoints = new ArrayList<>();
    /** Platform face bounds in map units. */
    private final ArrayList<Rectangle2D> towerPlatforms = new ArrayList<>();
    /** Centers stored in the same order as the platform bounds. */
    private final ArrayList<Point2D> towerPositions = new ArrayList<>();
    /** One occupancy flag per platform index. */
    private final boolean[] occupiedPositions;

    /**
     * Builds the entrance-to-base route and platform geometry from source image coordinates, with
     * all platforms initially empty.
     */
    public GameMap() {
        // Source image pixels, measured along the center of the brick road.
        addWaypoint(86, 249); // Red entrance
        addWaypoint(776, 249);
        addWaypoint(776, 770);
        addWaypoint(1634, 770);
        addWaypoint(1634, 1288);
        addWaypoint(2665, 1288); // Blue base

        // Platform face edges in source pixels: left, top, right, bottom.
        // The right and bottom edges are just beyond the last platform pixel.
        addPlatform(183, 324, 334, 476);
        addPlatform(354, 323, 505, 476);
        addPlatform(871, 325, 1021, 476);

        addPlatform(528, 499, 678, 651);
        addPlatform(871, 499, 1021, 651);
        addPlatform(1043, 499, 1193, 651);
        addPlatform(1215, 499, 1365, 651);

        addPlatform(1043, 843, 1194, 996);
        addPlatform(1215, 845, 1365, 996);
        addPlatform(1385, 845, 1538, 996);
        addPlatform(1732, 846, 1881, 996);

        addPlatform(1387, 1020, 1537, 1169);
        addPlatform(1731, 1020, 1881, 1169);
        addPlatform(1903, 1020, 2054, 1169);
        addPlatform(2076, 1020, 2226, 1169);
        addPlatform(2418, 1020, 2569, 1169);

        addPlatform(1903, 1362, 2054, 1513);
        addPlatform(2075, 1362, 2226, 1513);

        occupiedPositions = new boolean[towerPositions.size()];
    }

    /**
     * Converts a road center point from image pixels to map units and appends it to the route.
     *
     * @param x horizontal source pixel coordinate
     * @param y vertical source pixel coordinate
     */
    private void addWaypoint(int x, int y) {
        waypoints.add(new Point2D(x * UNITS_PER_PIXEL, y * UNITS_PER_PIXEL));
    }

    /**
     * Stores a scaled platform rectangle and its center under the same index.
     *
     * @param left left edge in source pixels
     * @param top top edge in source pixels
     * @param right exclusive right edge in source pixels
     * @param bottom exclusive bottom edge in source pixels
     */
    private void addPlatform(int left, int top, int right, int bottom) {
        Rectangle2D platform = new Rectangle2D(left * UNITS_PER_PIXEL, top * UNITS_PER_PIXEL,
                (right - left) * UNITS_PER_PIXEL, (bottom - top) * UNITS_PER_PIXEL);
        towerPlatforms.add(platform);
        towerPositions.add(new Point2D(platform.getMinX() + platform.getWidth() / 2,
                platform.getMinY() + platform.getHeight() / 2));
    }

    /**
     * Provides the route used by new enemies and the debug view.
     *
     * @return a new list ordered from entrance to base
     */
    public ArrayList<Point2D> getWaypoints() {
        return new ArrayList<>(waypoints);
    }

    /**
     * Provides the bounds used to create the clickable platforms.
     *
     * @return a new list of platform bounds in map units
     */
    public ArrayList<Rectangle2D> getTowerPlatforms() {
        return new ArrayList<>(towerPlatforms);
    }

    /**
     * Provides the center coordinates corresponding to the platform bounds.
     *
     * @return a new list of platform centers in index order
     */
    public ArrayList<Point2D> getTowerPositions() {
        return new ArrayList<>(towerPositions);
    }

    /**
     * Looks up the center used to deploy or inspect a hero.
     *
     * @param index zero-based platform index
     * @return platform center in map units
     * @throws IndexOutOfBoundsException if the index is outside the platform list
     */
    public Point2D getTowerPosition(int index) {
        return towerPositions.get(index);
    }

    /**
     * Checks the index and whether its platform is empty.
     *
     * @param positionIndex zero-based platform index
     * @return whether the index is valid and unused
     */
    public boolean canPlaceTower(int positionIndex) {
        return positionIndex >= 0 && positionIndex < occupiedPositions.length
                && !occupiedPositions[positionIndex];
    }

    /**
     * Reserves an available platform for the rest of this map's session.
     *
     * @param positionIndex zero-based platform index
     * @return whether the platform was successfully reserved
     */
    public boolean occupyTowerPosition(int positionIndex) {
        if (!canPlaceTower(positionIndex)) {
            return false;
        }

        occupiedPositions[positionIndex] = true;
        return true;
    }
}
