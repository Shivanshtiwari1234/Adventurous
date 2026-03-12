import static org.lwjgl.opengl.GL11.*;

public class Renderer {

    Camera cam;
    final float SCALE = 32f;
    private float[] outlineXs = new float[64];
    private float[] outlineYs = new float[64];
    private int outlineCount = 0;

    void begin(Camera camera) {
        cam = camera;

        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(-20, 20, -15, 15, -100, 100);

        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();

        outlineCount = 0;
        glBegin(GL_QUADS);
    }

    void end() {
        glEnd();

        if (outlineCount > 0) {
            glColor3f(1f, 1f, 1f);
            glLineWidth(2f);
            for (int i = 0; i < outlineCount; i++) {
                float sx = outlineXs[i];
                float sy = outlineYs[i];
                glBegin(GL_LINE_LOOP);
                glVertex2f(sx, sy + 16);
                glVertex2f(sx + 16, sy + 8);
                glVertex2f(sx, sy);
                glVertex2f(sx - 16, sy + 8);
                glEnd();
            }
        }
    }

    void cube(float x, float y, float z, boolean selected) {
        float sx = cam.isoX(x, z) * SCALE;
        float sy = cam.isoY(x, y, z) * SCALE;

        // Top
        glColor3f(0.4f, 0.8f, 0.4f);
        quad(
            sx, sy + 16,
            sx + 16, sy + 8,
            sx, sy,
            sx - 16, sy + 8
        );

        // Left
        glColor3f(0.3f, 0.6f, 0.3f);
        quad(
            sx - 16, sy + 8,
            sx, sy,
            sx, sy - 16,
            sx - 16, sy - 8
        );

        // Right
        glColor3f(0.35f, 0.7f, 0.35f);
        quad(
            sx + 16, sy + 8,
            sx, sy,
            sx, sy - 16,
            sx + 16, sy - 8
        );

        if (selected) outline(sx, sy);
    }

    void outline(float sx, float sy) {
        if (outlineCount >= outlineXs.length) {
            float[] nx = new float[outlineXs.length * 2];
            float[] ny = new float[outlineYs.length * 2];
            System.arraycopy(outlineXs, 0, nx, 0, outlineXs.length);
            System.arraycopy(outlineYs, 0, ny, 0, outlineYs.length);
            outlineXs = nx;
            outlineYs = ny;
        }
        outlineXs[outlineCount] = sx;
        outlineYs[outlineCount] = sy;
        outlineCount++;
    }

    void quad(float x1, float y1, float x2, float y2,
              float x3, float y3, float x4, float y4) {

        glVertex2f(x1, y1);
        glVertex2f(x2, y2);
        glVertex2f(x3, y3);
        glVertex2f(x4, y4);
    }
}
