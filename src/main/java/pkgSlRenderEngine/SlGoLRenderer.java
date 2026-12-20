package pkgSlRenderEngine;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;

import pkgSlUtils.SlGoLArray;
import pkgSlUtils.SlTimeMP;

import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_INT;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11.glDrawElements;
import static org.lwjgl.opengl.GL11.glViewport;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_DYNAMIC_DRAW;
import static org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL15.glBindBuffer;
import static org.lwjgl.opengl.GL15.glBufferData;
import static org.lwjgl.opengl.GL15.glDeleteBuffers;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glDeleteVertexArrays;

import static pkgDriver.SPOT.OFFSET;
import static pkgDriver.SPOT.PADDING;
import static pkgDriver.SPOT.SIZE_H;
import static pkgDriver.SPOT.SIZE_V;
import static pkgDriver.SPOT.VIEW_FAR;
import static pkgDriver.SPOT.VIEW_NEAR;
import static pkgDriver.SPOT.WIN_HEIGHT;
import static pkgDriver.SPOT.WIN_WIDTH;

public class SlGoLRenderer extends SlRenderer {
    private static final int INDICES_PER_TILE = 6;
    private static final int FLOATS_PER_VERTEX = 7;
    private static final float TICK_INTERVAL_SECONDS = 0.25f;

    private final String dataFile;
    private final SlGoLArray myGoLA;

    private IntBuffer indexBuffer;
    private int numRows;
    private int numCols;

    private int[] allTileIndices;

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
        if (dataFile != null) {
            myGoLA.loadFile(dataFile);
        }

        final int[] dimensions = myGoLA.getNumRowsCols();
        numRows = dimensions[0];
        numCols = dimensions[1];

        System.out.println("Dimensions: " + numRows + " x " + numCols);
        System.out.println(
                "Sample cells: "
                        + myGoLA.getCellValue(0, 0) + ", "
                        + myGoLA.getCellValue(0, 1) + ", "
                        + myGoLA.getCellValue(0, 2) + ", "
                        + myGoLA.getCellValue(0, 3) + ", "
                        + myGoLA.getCellValue(0, 4)
        );

        myVDMgr = new SlVertexDataManager(
                numRows,
                numCols,
                FLOATS_PER_VERTEX
        );

        myVDMgr.generateTileArrayVertices(
                numRows,
                numCols,
                OFFSET,
                PADDING,
                SIZE_H,
                SIZE_V
        );

        myVDMgr.generateTileArrayIndices(numRows, numCols);
        allTileIndices = myVDMgr.getIArray().clone();
        updateIArray();

        glBindVertexArray(vao);

        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);

        final float[] vertices = myVDMgr.getVArray();
        final FloatBuffer vertexBuffer =
                BufferUtils.createFloatBuffer(vertices.length);
        vertexBuffer.put(vertices).flip();

        indexBuffer = BufferUtils.createIntBuffer(
                numRows * numCols * INDICES_PER_TILE
        );

        indexBuffer.put(myVDMgr.getIArray()).flip();

        glBufferData(
                GL_ARRAY_BUFFER,
                vertexBuffer,
                GL_STATIC_DRAW
        );

        glBufferData(
                GL_ELEMENT_ARRAY_BUFFER,
                indexBuffer,
                GL_DYNAMIC_DRAW
        );

        final int vertexStride = FLOATS_PER_VERTEX * Float.BYTES;

        glVertexAttribPointer(
                0,
                3,
                GL_FLOAT,
                false,
                vertexStride,
                0
        );

        glEnableVertexAttribArray(0);

        glVertexAttribPointer(
                1,
                4,
                GL_FLOAT,
                false,
                vertexStride,
                3L * Float.BYTES
        );

        glEnableVertexAttribArray(1);

        float lastTickTime = SlTimeMP.getTime();
        int currentIndexCount = myVDMgr.getIArrayLength();

        //System.out.println("Initial index count: " + currentIndexCount); diagnostic for tile rendering

        while (!myWM.isGlfwWindowClosed()) {
            myWM.pollEvents();

            final int[] windowSize = myWM.getWindowSize();

            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            glViewport(0, 0, windowSize[0], windowSize[1]);

            updateMatrices();

            final float currentTime = SlTimeMP.getTime();

            if (currentTime - lastTickTime >= TICK_INTERVAL_SECONDS) {
                myGoLA.onTickUpdate();
                currentIndexCount = updateIArray();
                lastTickTime = currentTime;
            }

            indexBuffer.clear();
            indexBuffer.put(myVDMgr.getIArray()).flip();

            glBufferData(
                    GL_ELEMENT_ARRAY_BUFFER,
                    indexBuffer,
                    GL_DYNAMIC_DRAW
            );

            glDrawElements(
                    GL_TRIANGLES,
                    currentIndexCount,
                    GL_UNSIGNED_INT,
                    0L
            );

            myWM.swapBuffers();
        }

        glDeleteBuffers(vbo);
        glDeleteBuffers(ibo);
        glDeleteVertexArrays(vao);
    }

    @Override
    protected int updateIArray() {
        final int[] allTileIndices = this.allTileIndices;
        final int[] aliveIndices = new int[allTileIndices.length];

        int nextIndex = 0;

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                if (myGoLA.isCellAlive(row, col)) {
                    final int tileNumber = row * numCols + col;
                    final int startIndex =
                            tileNumber * INDICES_PER_TILE;

                    for (int index = 0; index < INDICES_PER_TILE; index++) {
                        aliveIndices[nextIndex] =
                                allTileIndices[startIndex + index];
                        nextIndex++;
                    }
                }
            }
        }

        myVDMgr.setIArray(
                Arrays.copyOf(aliveIndices, nextIndex)
        );

        return nextIndex;
    }

    private void updateMatrices() {
        final Matrix4f projection = new Matrix4f();
        final Matrix4f view = new Matrix4f();

        projection.setOrtho(
                0.0f,
                WIN_WIDTH,
                0.0f,
                WIN_HEIGHT,
                VIEW_NEAR,
                VIEW_FAR
        );

        view.identity();

        final FloatBuffer matrixBuffer =
                BufferUtils.createFloatBuffer(16);

        org.lwjgl.opengl.GL20.glUniformMatrix4fv(
                projMatLocation,
                false,
                projection.get(matrixBuffer)
        );

        matrixBuffer.clear();

        org.lwjgl.opengl.GL20.glUniformMatrix4fv(
                viewMatLocation,
                false,
                view.get(matrixBuffer)
        );
    }
}