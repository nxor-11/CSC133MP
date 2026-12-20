package pkgSlRenderEngine;

import org.lwjgl.opengl.GL;

import static pkgDriver.SPOT.WIN_ORG_X;

import static pkgDriver.SPOT.WIN_ORG_Y;

import java.nio.Buffer;

import static org.lwjgl.opengl.GL20.GL_FRAGMENT_SHADER;
import static org.lwjgl.opengl.GL20.GL_VERTEX_SHADER;
import static org.lwjgl.opengl.GL20.glAttachShader;
import static org.lwjgl.opengl.GL20.glCompileShader;
import static org.lwjgl.opengl.GL20.glCreateProgram;
import static org.lwjgl.opengl.GL20.glCreateShader;
import static org.lwjgl.opengl.GL20.glGetUniformLocation;
import static org.lwjgl.opengl.GL20.glLinkProgram;
import static org.lwjgl.opengl.GL20.glShaderSource;
import static org.lwjgl.opengl.GL20.glUseProgram;
import static org.lwjgl.opengl.GL20.glClearColor;
import static org.lwjgl.opengl.GL30.glViewport;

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
        final int[] windowSize = myWM.getWindowSize();

        glViewport(0, 0, windowSize[0], windowSize[1]);
        glClearColor(0.0f, 0.0f, 1.0f, 1.0f);

        final int shaderProgram = glCreateProgram();

        final int vertexShader = glCreateShader(GL_VERTEX_SHADER);

        final String vertexShaderSource =
                "#version 410 core\n"
                        + "layout (location = 0) in vec3 aPos;\n"
                        + "layout (location = 1) in vec4 aColor;\n"
                        + "uniform mat4 uProjMatrix;\n"
                        + "uniform mat4 uViewMatrix;\n"
                        + "out vec4 fColor;\n"
                        + "void main() {\n"
                        + "    fColor = aColor;\n"
                        + "    gl_Position = uProjMatrix * "
                        + "uViewMatrix * vec4(aPos, 1.0);\n"
                        + "}";

        glShaderSource(vertexShader, vertexShaderSource);
        glCompileShader(vertexShader);
        glAttachShader(shaderProgram, vertexShader);

        final int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);

        final String fragmentShaderSource =
                "#version 410 core\n"
                        + "in vec4 fColor;\n"
                        + "out vec4 outColor;\n"
                        + "void main() {\n"
                        + "    outColor = fColor;\n"
                        + "}";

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

    protected abstract void renderScene();

    protected abstract int updateIArray();
}