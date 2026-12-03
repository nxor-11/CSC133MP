package pkgSlUtils;

public class SlGoLArray extends SlPingPongArray {

    private static final int ALIVE_VALUE = 1;
    private static final int DEAD_VALUE = 0;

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
        final int[] dimensions = getNumRowsCols();
        final int numRows = dimensions[0];
        final int numCols = dimensions[1];

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                final int neighborSum = getN2NeighborsSum(row, col);
                final boolean currentlyAlive = isCellAlive(row, col);

                final int nextValue;

                if (neighborSum < 2 || neighborSum > 3) {
                    nextValue = DEAD_VALUE;
                } else if (neighborSum == 3) {
                    nextValue = ALIVE_VALUE;
                } else {
                    nextValue = currentlyAlive
                            ? ALIVE_VALUE
                            : DEAD_VALUE;
                }

                setCellValue(row, col, nextValue);
            }
        }

        swapLiveAndNext();
    }

} // public class SlGoLArray

