package pkgSlRenderEngine;

import org.lwjgl.opengl.GL;

import java.nio.Buffer;

import static pkgDriver.SPOT.OFFSET;
import static pkgDriver.SPOT.PADDING;
import static pkgDriver.SPOT.SIZE_H;
import static pkgDriver.SPOT.SIZE_V;
import static pkgDriver.SPOT.WIN_HEIGHT;
import static pkgDriver.SPOT.WIN_WIDTH;

import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.glClearColor;
import static org.lwjgl.opengl.GL11.glViewport;
import static org.lwjgl.opengl.GL15.glGenBuffers;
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
import static org.lwjgl.opengl.GL30.glGenVertexArrays;

public abstract class SlRenderer {
    protected Buffer myRUIndexBuffer;
    protected int projMatLocation;
    protected final int ipt;
    protected final int padding;
    protected int viewMatLocation;
    protected final int winHeight;
    protected int ibo;
    protected Buffer myRUVertexBuffer;
    protected final int sizeH;
    protected final int numCols;
    protected final int winWidth;
    protected SlWindowManager myWM;
    protected int vao;
    protected int vbo;
    protected final int fpv;
    protected final int numRows;
    protected final int sizeV;
    protected final int offset;
    protected SlVertexDataManager myVDMgr;

    protected SlRenderer() {
        ipt = 6;
        padding = PADDING;
        winHeight = WIN_HEIGHT;
        ibo = 0;
        sizeH = SIZE_H;
        numCols = 0;
        winWidth = WIN_WIDTH;
        vao = 0;
        vbo = 0;
        fpv = 7;
        numRows = 0;
        sizeV = SIZE_V;
        offset = OFFSET;
    }

    protected void initOpenGL(final SlWindowManager myWinMgr) {
        myWM = myWinMgr;
        myWM.setWindowPosition(50, 80);
        myWM.enableResizeWindowCallback();
        myWM.updateContextToThis();
        GL.createCapabilities();
    }

    protected void initRenderObjects() {
        vbo = glGenBuffers();
        ibo = glGenBuffers();
        vao = glGenVertexArrays();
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