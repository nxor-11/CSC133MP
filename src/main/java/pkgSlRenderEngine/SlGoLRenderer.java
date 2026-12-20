package pkgSlRenderEngine;

import pkgSlUtils.SlGoLArray;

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
    }

    @Override
    protected void renderScene() {
    }

    @Override
    protected int updateIArray() {
        return 0;
    }
}