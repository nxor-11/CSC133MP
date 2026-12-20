package pkgDriver;

import pkgSlRenderEngine.SlGoLRenderer;

public class DriverMP07 {
    public static void main(final String[] args) {
        final int randMin = 0;
        final int randMax = 1;
        final int numRows = 100;
        final int numCols = 150;

        final SlGoLRenderer currentScene =
                new SlGoLRenderer(numRows, numCols, randMin, randMax + 1);

        currentScene.render();
    }
}