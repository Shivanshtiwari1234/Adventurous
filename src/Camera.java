import static org.lwjgl.glfw.GLFW.*;

public class Camera {

    final float COS = 0.8660254f;
    final float SIN = 0.5f;

    float x = 8f;
    float y = 0f;
    float z = 8f;
    float speed = 0.15f;

    void update(long window) {
        if (glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS) z -= speed;
        if (glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS) z += speed;
        if (glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS) x -= speed;
        if (glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS) x += speed;
        if (glfwGetKey(window, GLFW_KEY_Q) == GLFW_PRESS) y -= speed;
        if (glfwGetKey(window, GLFW_KEY_E) == GLFW_PRESS) y += speed;
    }

    float isoX(float wx, float wz) {
        return (wx - x - (wz - z)) * COS;
    }

    float isoY(float wx, float wy, float wz) {
        return (wx - x + wz - z) * SIN - (wy - y);
    }

    // Inverse isometric (screen -> world)
    float worldX(float sx, float sy) {
        return (sx / COS + sy / SIN) / 2f + x;
    }

    float worldZ(float sx, float sy) {
        return (sy / SIN - sx / COS) / 2f + z;
    }
}
