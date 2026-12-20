package pkgSlUtils;

import java.util.Random;

public class SlPingPongArray extends Sl2DIntArray {
    public static final String DEFAULT_OUTPUT_FILE =
            "SlPingPongArrayOutput.txt";

    private static final int MAX_VALUE = 1;
    private int[][] nextCellArray;
    private static final int MIN_VALUE = 0;
    protected static final int DEFAULT_VALUE = 0;

    public SlPingPongArray(
            final int numRows,
            final int numCols,
            final int randMin,
            final int randMax
    ) {
        super(numRows, numCols);
        initArrays(numRows, numCols);

        final Random random = new Random();

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                final int value =
                        randMin
                                + random.nextInt(
                                randMax - randMin + 1
                        );

                setCellValue(row, col, value);
            }
        }

        swapLiveAndNext();
    }

    public SlPingPongArray(
            final int numRows,
            final int numCols
    ) {
        super(numRows, numCols);
        initArrays(numRows, numCols);
    }

    private void initArrays(
            final int numRows,
            final int numCols
    ) {
        nextCellArray = new int[numRows][numCols];
    }

    protected void swapLiveAndNext() {
        final int[][] oldLiveArray =
                swapDataArray(nextCellArray);

        nextCellArray = oldLiveArray;
    }

    public int getCellValue(
            final int row,
            final int col
    ) {
        return getData(row, col);
    }

    protected void setCellValue(
            final int row,
            final int col,
            final int newVal
    ) {
        nextCellArray[row][col] = newVal;
    }

    public void loadFile(final String dataFilePath) {
        super.loadFile(dataFilePath);

        final int[] dimensions = getNumRowsCols();

        nextCellArray =
                new int[dimensions[0]][dimensions[1]];
    }

    protected int getN2NeighborsSum(
            final int row,
            final int col
    ) {
        final SlRCPair[] neighbors =
                getN2NeighborsArray(row, col);

        int sum = 0;

        for (final SlRCPair neighbor : neighbors) {
            sum += getCellValue(
                    neighbor.row(),
                    neighbor.col()
            );
        }

        return sum;
    }
}