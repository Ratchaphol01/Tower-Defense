package tower;

/**
 * Long-range single-target hero that uses the standard {@link Hero} attack. Starts with 40 damage,
 * 180 range and a two-second interval. The game screen represents its attacks with magic bolts.
 */
public class Mage extends Hero {
    /** Gold required to deploy a mage. */
    private static final int COST = 150;

    /**
     * Creates a level-one mage with its standard attack statistics.
     *
     * @param x initial horizontal position in map units
     * @param y initial vertical position in map units
     */
    public Mage(double x, double y) {
        super(x, y, 40, 180, 2, COST);
    }
}
