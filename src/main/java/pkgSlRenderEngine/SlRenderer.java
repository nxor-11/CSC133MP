package pkgSlRenderEngine;

import org.lwjgl.opengl.GL;

import static pkgDriver.SPOT.WIN_ORG_X;

import static pkgDriver.SPOT.WIN_ORG_Y;

import java.nio.Buffer;

public abstract class SlRenderer {
    private Buffer myRUIndexBuffer;
    private int projMatLocation;
    private final int ipt;
    private final int padding;
    private int viewMatLocation;
    private final int winHeight;
    private int ibo;
    private Buffer myRUVertexBuffer;
    private final int sizeH;
    private final int numCols;
    private final int winWidth;
    private SlWindowManager myWM;
    private int vao;
    private int vbo;
    private final int fpv;
    private final int numRows;
    private final int sizeV;
    private final int offset;
    private SlVertexDataManager myVDMgr;

    protected SlRenderer() {
        ipt = 6;
        padding = 10;
        winHeight = 850;
        sizeH = 50;
        numCols = 0;
        winWidth = 1000;
        fpv = 7;
        numRows = 0;
        sizeV = 40;
        offset = 20;
    }

    protected void initOpenGL(final SlWindowManager myWinMgr) {
        myWM = myWinMgr;
        myWM.setWindowPosition(WIN_ORG_X, WIN_ORG_Y);
        myWM.enableResizeWindowCallback();
        myWM.updateContextToThis();
        GL.createCapabilities();
    }

    protected void initRenderObjects() {
    }

    protected void initRenderScene() {
    }

    protected abstract void renderScene();

    protected abstract int updateIArray();
}