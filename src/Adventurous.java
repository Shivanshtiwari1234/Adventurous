import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import org.lwjgl.opengl.GL;

public class Adventurous {

    long window;
    Renderer renderer;
    Camera camera;
    Chunk chunk;
    boolean cursorLocked = true;
    int lastEsc = GLFW_RELEASE;

    public static void main(String[] args) {
        new Adventurous().run();
    }

    void run() {
        init();
        loop();
        glfwTerminate();
    }

    void init() {
        glfwInit();

        window = glfwCreateWindow(1280, 720, "Adventurous (Isometric Picking)", 0, 0);
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);

        GL.createCapabilities();

        glClearColor(0.55f, 0.75f, 1f, 1f);
        glEnable(GL_DEPTH_TEST);

        renderer = new Renderer();
        renderer.init();
        camera = new Camera();
        chunk = new Chunk();
    }

    void loop() {
        double[] mx = new double[1];
        double[] my = new double[1];

        while (!glfwWindowShouldClose(window)) {
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            camera.update(window);
            int esc = glfwGetKey(window, GLFW_KEY_ESCAPE);
            if (esc == GLFW_PRESS && lastEsc == GLFW_RELEASE) {
                cursorLocked = !cursorLocked;
                glfwSetInputMode(
                    window,
                    GLFW_CURSOR,
                    cursorLocked ? GLFW_CURSOR_DISABLED : GLFW_CURSOR_NORMAL
                );
            }
            lastEsc = esc;

            glfwGetCursorPos(window, mx, my);

            // Convert mouse to ortho space
            float sx = (float)(mx[0] / 1280.0 * 40 - 20);
            float sy = (float)((720 - my[0]) / 720.0 * 30 - 15);

            chunk.pick(camera, sx, sy);

            renderer.begin(camera);
            chunk.render(renderer);
            renderer.end();
            renderer.crosshair(0f, 0f);

            glfwSwapBuffers(window);
            glfwPollEvents();
        }
    }
}
