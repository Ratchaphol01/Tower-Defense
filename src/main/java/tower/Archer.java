package tower;

public class Archer extends Hero {
    private static final int COST = 100;

    public Archer(double x, double y) {
        super(x, y, 10, 150, 0.5, COST);
    }
}
