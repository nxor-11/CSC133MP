package pkgSlUtils;

public class SlGoLArray extends SlPingPongArray {

    private static final int ALIVE_VALUE = 1;

    public SlGoLArray(final int numRows, final int numCols) {
        super(numRows, numCols);
    } // public SlGoLArray(final int numRows, final int numCols)

    public SlGoLArray(
            final int numRows,
            final int numCols,
            final int minRand,
            final int maxRand
    ) {
        super(numRows, numCols, minRand, maxRand);
    } // public SlGoLArray(...)

    public SlGoLArray() {
        super(0, 0);
    } // public SlGoLArray()

    public boolean isCellAlive(final int row, final int col) {
        return getCellValue(row, col) == ALIVE_VALUE;
    } // public boolean isCellAlive(final int row, final int col)

    public void onTickUpdate() {
    } // public void onTickUpdate()

} // public class SlGoLArray

