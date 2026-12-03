package pkgSlRenderEngine;

import pkgSlUtils.SlTimeMP;
import java.util.Arrays;
import pkgSlUtils.SlGoLArray;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.opengl.GL;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Objects;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.system.MemoryUtil.NULL;

import static pkgDriver.SPOT.*;

public class SlAOSRenderer {

    private static final int INDICES_PER_TILE = 6;
    private static final String INPUT_FILE = "gol_input_1.txt";
    private static final int FLOATS_PER_VERTEX = 7;

    private static final float TICK_INTERVAL_SECONDS = 0.25f;

    private IntBuffer indexBuffer;

    private GLFWErrorCallback errorCallback;
    private GLFWKeyCallback keyCallback;
    private GLFWFramebufferSizeCallback fbCallback;

    private long glfwWindow;

    private int framebufferWidth; //switched from WIN_WIDTH to framebufferWidth ti adjust for iOS logical window size
    private int framebufferHeight; //same switch here are one before

    private int vbo = 0;
    private int ibo = 0;
    private int vao = 0;

    private int projMatLocation;
    private int viewMatLocation;

    private SlVertexDataManager myVertexDataManager;

    private final SlGoLArray myGoLArray = new SlGoLArray();

    public SlAOSRenderer() {
    }

    public void render() {
        try {
            initGLFWindow();
            renderLoop();
        } finally {
            glfwDestroyWindow(glfwWindow);

            if (keyCallback != null) {
                keyCallback.free();
            }

            if (fbCallback != null) {
                fbCallback.free();
            }

            glfwTerminate();
            Objects.requireNonNull(glfwSetErrorCallback(null)).free();
        }
    }

    private void initGLFWindow() {
        glfwSetErrorCallback(errorCallback =
                GLFWErrorCallback.createPrint(System.err));

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 4);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 1);

        glfwWindow = glfwCreateWindow(
                WIN_WIDTH,
                WIN_HEIGHT,
                "CSC133",
                NULL,
                NULL);

        if (glfwWindow == NULL) {
            throw new RuntimeException("Failed to create GLFW window");
        }

        glfwSetKeyCallback(glfwWindow, keyCallback =
                new GLFWKeyCallback() {
                    @Override
                    public void invoke(
                            long window,
                            int key,
                            int scancode,
                            int action,
                            int mods) {

                        if (key == GLFW_KEY_ESCAPE &&
                                action == GLFW_RELEASE) {
                            glfwSetWindowShouldClose(window, true);
                        }
                    }
                });

        glfwSetFramebufferSizeCallback(glfwWindow, fbCallback =
                new GLFWFramebufferSizeCallback() {
                    @Override
                    public void invoke(long window, int width, int height) {
                        if (width > 0 && height > 0) {
                            framebufferWidth = width; //switched for iOS
                            framebufferHeight = height; //switched for iOS
                        }
                    }
                });

        glfwSetWindowPos(glfwWindow, WIN_ORG_X, WIN_ORG_Y);
        glfwMakeContextCurrent(glfwWindow);

        final IntBuffer widthBuffer = BufferUtils.createIntBuffer(1);
        final IntBuffer heightBuffer = BufferUtils.createIntBuffer(1);

        glfwGetFramebufferSize(
                glfwWindow,
                widthBuffer,
                heightBuffer);

        framebufferWidth = widthBuffer.get(0);
        framebufferHeight = heightBuffer.get(0);

        glfwSwapInterval(1);
        glfwShowWindow(glfwWindow);
    }

    private void renderLoop() {
        initOpenGL();
        renderScene();
    }

    private void initOpenGL() {
        GL.createCapabilities();

        glViewport(0, 0, framebufferWidth, framebufferHeight);
        glClearColor(0.0f, 0.0f, 1.0f, 1.0f);

        final int shaderProgram = glCreateProgram();

        final int vertexShader = glCreateShader(GL_VERTEX_SHADER);

        final String vertexShaderSource =
                "#version 410 core\n" +
                        "layout (location = 0) in vec3 aPos;\n" +
                        "layout (location = 1) in vec4 aColor;\n" +
                        "uniform mat4 uProjMatrix;\n" +
                        "uniform mat4 uViewMatrix;\n" +
                        "out vec4 fColor;\n" +
                        "void main() {\n" +
                        "    fColor = aColor;\n" +
                        "    gl_Position = uProjMatrix * " +
                        "uViewMatrix * vec4(aPos, 1.0);\n" +
                        "}";

        glShaderSource(vertexShader, vertexShaderSource);
        glCompileShader(vertexShader);
        glAttachShader(shaderProgram, vertexShader);

        final int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);

        final String fragmentShaderSource =
                "#version 410 core\n" +
                        "in vec4 fColor;\n" +
                        "out vec4 outColor;\n" +
                        "void main() {\n" +
                        "    outColor = fColor;\n" +
                        "}";

        glShaderSource(fragmentShader, fragmentShaderSource);
        glCompileShader(fragmentShader);
        glAttachShader(shaderProgram, fragmentShader);

        glLinkProgram(shaderProgram);
        glUseProgram(shaderProgram);

        projMatLocation =
                glGetUniformLocation(shaderProgram, "uProjMatrix");

        viewMatLocation =
                glGetUniformLocation(shaderProgram, "uViewMatrix");
    }

    private void renderScene() {
        myGoLArray.loadFile(INPUT_FILE);

        final int[] dimensions = myGoLArray.getNumRowsCols();
        final int numRows = dimensions[0];
        final int numCols = dimensions[1];

        myVertexDataManager =
                new SlVertexDataManager(
                        numRows,
                        numCols,
                        FLOATS_PER_VERTEX
                );
        myVertexDataManager.generateTileArrayVertices(
                numRows,
                numCols,
                OFFSET,
                PADDING,
                SIZE_H,
                SIZE_V);

        myVertexDataManager.generateTileArrayIndices(
                numRows,
                numCols);

        final int[] allTileIndices =
                myVertexDataManager.getIArray();

        updateIndexArray(allTileIndices, numRows, numCols);
        vbo = glGenBuffers();
        ibo = glGenBuffers();
        vao = glGenVertexArrays();

        glBindVertexArray(vao);

        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);

        final float[] vertices = myVertexDataManager.getVArray();
        final FloatBuffer vertexBuffer =
                BufferUtils.createFloatBuffer(vertices.length);
        vertexBuffer.put(vertices).flip();

        indexBuffer =
                BufferUtils.createIntBuffer(allTileIndices.length);

        indexBuffer.put(myVertexDataManager.getIArray()).flip();

        float lastTickTime = SlTimeMP.getTime();

        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);
        glBufferData(
                GL_ELEMENT_ARRAY_BUFFER,
                indexBuffer,
                GL_DYNAMIC_DRAW
        );
        final int vertexStride =
                FLOATS_PER_VERTEX * Float.BYTES;

        glVertexAttribPointer(
                0,
                3,
                GL_FLOAT,
                false,
                vertexStride,
                0);

        glEnableVertexAttribArray(0);

        glVertexAttribPointer(
                1,
                4,
                GL_FLOAT,
                false,
                vertexStride,
                3L * Float.BYTES);

        glEnableVertexAttribArray(1);

        while (!glfwWindowShouldClose(glfwWindow)) {
            glfwPollEvents();

            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            glViewport(0, 0, framebufferWidth, framebufferHeight);

            updateMatrices();

            final float currentTime = SlTimeMP.getTime();

            if (currentTime - lastTickTime
                    >= TICK_INTERVAL_SECONDS) {

                myGoLArray.onTickUpdate();

                updateIndexArray(
                        allTileIndices,
                        numRows,
                        numCols
                );

                lastTickTime = currentTime;
            }

            indexBuffer.clear();
            indexBuffer.put(myVertexDataManager.getIArray()).flip();

            glBufferData(
                    GL_ELEMENT_ARRAY_BUFFER,
                    indexBuffer,
                    GL_DYNAMIC_DRAW
            );

            glDrawElements(
                    GL_TRIANGLES,
                    myVertexDataManager.getIArrayLength(),
                    GL_UNSIGNED_INT,
                    0L);

            glfwSwapBuffers(glfwWindow);
        }

        glDeleteBuffers(vbo);
        glDeleteBuffers(ibo);
        glDeleteVertexArrays(vao);
    }

    private void updateIndexArray(
            final int[] allTileIndices,
            final int numRows,
            final int numCols
    ) {
        final int[] aliveIndices =
                new int[allTileIndices.length];

        int nextIndex = 0;

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                if (myGoLArray.isCellAlive(row, col)) {
                    final int tileNumber = row * numCols + col;
                    final int startIndex =
                            tileNumber * INDICES_PER_TILE;

                    for (int index = 0;
                         index < INDICES_PER_TILE;
                         index++) {

                        aliveIndices[nextIndex] =
                                allTileIndices[startIndex + index];

                        nextIndex++;
                    }
                }
            }
        }

        myVertexDataManager.setIArray(
                Arrays.copyOf(aliveIndices, nextIndex)
        );
    } // private void updateIndexArray(...)

    private void updateMatrices() {
        final Matrix4f projection = new Matrix4f();
        final Matrix4f view = new Matrix4f();

        projection.setOrtho(
                0.0f,
                WIN_WIDTH,
                0.0f,
                WIN_HEIGHT,
                VIEW_NEAR,
                VIEW_FAR);

        view.identity();

        final FloatBuffer matrixBuffer =
                BufferUtils.createFloatBuffer(16);

        glUniformMatrix4fv(
                projMatLocation,
                false,
                projection.get(matrixBuffer));

        matrixBuffer.clear();

        glUniformMatrix4fv(
                viewMatLocation,
                false,
                view.get(matrixBuffer));
    }
}