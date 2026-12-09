package tower;

/**
 * Fast single-target hero that uses the standard {@link Hero} attack. Starts with 10 damage, 150
 * range and a 0.5-second interval. The game screen represents its attacks with arrows.
 */
public class Archer extends Hero {
    /** Gold required to deploy an archer. */
    private static final int COST = 100;

    /**
     * Creates a level-one archer with its standard attack statistics.
     *
     * @param x initial horizontal position in map units
     * @param y initial vertical position in map units
     */
    public Archer(double x, double y) {
        super(x, y, 10, 150, 0.5, COST);
    }
}
