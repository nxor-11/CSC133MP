package pkgDriver;

import pkgSlRenderEngine.SlAOSRenderer;
import pkgSlUtils.SlGoLArray;

// <generated code>
public class DriverMP06 {

    private static final String INPUT_FILE = "gol_input_1.txt";
    public static void main(final String[] args) {
        GoLArrayDemo();

        final SlAOSRenderer currentScene =
                new SlAOSRenderer();

        currentScene.render();
    } // public static void main(final String[] args)

    private static void GoLArrayDemo() {
        final SlGoLArray myGoLArray =
                new SlGoLArray();

        myGoLArray.loadFile(INPUT_FILE);

        myGoLArray.printArray(
                "GoLArray initial state:"
        );

        System.out.println(
                "Alive cells: "
                        + countAliveCells(myGoLArray)
        );

        final int numConsoleTicks = 3;

        for (int tick = 1; tick <= numConsoleTicks; tick++) {
            myGoLArray.onTickUpdate();

            myGoLArray.printArray(
                    "GoLArray after tick " + tick + ":"
            );

            System.out.println(
                    "Alive cells after tick "
                            + tick
                            + ": "
                            + countAliveCells(myGoLArray)
            );
        }
    }
    private static int countAliveCells(
            final SlGoLArray myGoLArray
    ) {
        final int[] dimensions =
                myGoLArray.getNumRowsCols();

        final int numRows = dimensions[0];
        final int numCols = dimensions[1];

        int aliveCount = 0;

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                if (myGoLArray.isCellAlive(row, col)) {
                    aliveCount++;
                }
            }
        }

        return aliveCount;
    } // private static int countAliveCells(...)
} // public class DriverMP06
// </generated code>