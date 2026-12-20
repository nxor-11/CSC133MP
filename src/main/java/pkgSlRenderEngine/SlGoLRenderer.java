package pkgSlRenderEngine;

import pkgSlUtils.SlGoLArray;

import static pkgDriver.SPOT.WIN_HEIGHT;
import static pkgDriver.SPOT.WIN_WIDTH;

public class SlGoLRenderer extends SlRenderer {
    private final String dataFile;
    private final SlGoLArray myGoLA;

    public SlGoLRenderer(final String dataFilename) {
        dataFile = dataFilename;
        myGoLA = new SlGoLArray();
    }

    public SlGoLRenderer(
            final int width,
            final int height,
            final int minRand,
            final int maxRand
    ) {
        dataFile = null;
        myGoLA = new SlGoLArray(width, height, minRand, maxRand);
    }

    public void render() {
        final SlWindowManager windowManager =
                SlWindowManager.get(WIN_WIDTH, WIN_HEIGHT);

        try {
            initOpenGL(windowManager);
            initRenderObjects();
            initRenderScene();
            renderTilesArrayScene();
        } finally {
            windowManager.destroyGlfwWindow();
        }
    }

    private void renderTilesArrayScene() {
        renderScene();
    }

    @Override
    protected void renderScene() {
    }

    @Override
    protected int updateIArray() {
        return 0;
    }
}