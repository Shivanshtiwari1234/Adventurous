import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.*;
import static org.lwjgl.stb.STBImage.*;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.lwjgl.BufferUtils;

public class Renderer {

    Camera cam;
    final float SCALE = 16f;
    private int textureId = 0;
    private float[] outlineXs = new float[64];
    private float[] outlineYs = new float[64];
    private int outlineCount = 0;

    void init() {
        textureId = loadTexture(Paths.get("textures", "grassblock.png"));
    }

    void begin(Camera camera) {
        cam = camera;

        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(-20, 20, -15, 15, -100, 100);

        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();

        outlineCount = 0;

        glEnable(GL_TEXTURE_2D);
        glBindTexture(GL_TEXTURE_2D, textureId);
        glBegin(GL_QUADS);
    }

    void end() {
        glEnd();

        if (outlineCount > 0) {
            glDisable(GL_TEXTURE_2D);
            glColor3f(1f, 1f, 1f);
            glLineWidth(2f);
            float half = SCALE * cam.COS;
            float height = SCALE * cam.SIN * 2f;
            float mid = height * 0.5f;
            for (int i = 0; i < outlineCount; i++) {
                float sx = outlineXs[i];
                float sy = outlineYs[i];
                glBegin(GL_LINE_LOOP);
                glVertex2f(sx, sy + height);
                glVertex2f(sx + half, sy + mid);
                glVertex2f(sx, sy);
                glVertex2f(sx - half, sy + mid);
                glEnd();
            }
        }
    }

    void cube(float x, float y, float z, boolean selected) {
        float sx = cam.isoX(x, z) * SCALE;
        float sy = cam.isoY(x, y, z) * SCALE;
        float half = SCALE * cam.COS;
        float topHeight = SCALE * cam.SIN * 2f;
        float mid = topHeight * 0.5f;
        float cubeHeight = SCALE;

        // Top
        glColor3f(1f, 1f, 1f);
        quad(
            sx, sy + topHeight, 0f, 1f,
            sx + half, sy + mid, 1f, 1f,
            sx, sy, 1f, 0f,
            sx - half, sy + mid, 0f, 0f
        );

        // Left
        quad(
            sx - half, sy + mid, 0f, 1f,
            sx, sy, 1f, 1f,
            sx, sy - cubeHeight, 1f, 0f,
            sx - half, sy + mid - cubeHeight, 0f, 0f
        );

        // Right
        quad(
            sx + half, sy + mid, 0f, 1f,
            sx, sy, 1f, 1f,
            sx, sy - cubeHeight, 1f, 0f,
            sx + half, sy + mid - cubeHeight, 0f, 0f
        );

        if (selected) outline(sx, sy);
    }

    void tile(float x, float z, boolean selected) {
        float sx = cam.isoX(x, z) * SCALE;
        float sy = cam.isoY(x, 0f, z) * SCALE;
        float half = SCALE * cam.COS;
        float topHeight = SCALE * cam.SIN * 2f;
        float mid = topHeight * 0.5f;

        glColor3f(1f, 1f, 1f);
        quad(
            sx, sy + topHeight, 0f, 1f,
            sx + half, sy + mid, 1f, 1f,
            sx, sy, 1f, 0f,
            sx - half, sy + mid, 0f, 0f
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

    void quad(float x1, float y1, float u1, float v1,
              float x2, float y2, float u2, float v2,
              float x3, float y3, float u3, float v3,
              float x4, float y4, float u4, float v4) {

        glTexCoord2f(u1, v1);
        glVertex2f(x1, y1);
        glTexCoord2f(u2, v2);
        glVertex2f(x2, y2);
        glTexCoord2f(u3, v3);
        glVertex2f(x3, y3);
        glTexCoord2f(u4, v4);
        glVertex2f(x4, y4);
    }

    void crosshair(float sx, float sy) {
        float size = 0.45f;
        glDisable(GL_TEXTURE_2D);
        glColor3f(1f, 1f, 1f);
        glLineWidth(2f);
        glBegin(GL_LINES);
        glVertex2f(sx - size, sy);
        glVertex2f(sx + size, sy);
        glVertex2f(sx, sy - size);
        glVertex2f(sx, sy + size);
        glEnd();
    }

    private int loadTexture(Path relativePath) {
        Path path = relativePath;
        if (!Files.exists(path)) {
            throw new RuntimeException("Texture not found at: " + path.toString());
        }

        stbi_set_flip_vertically_on_load(false);
        IntBuffer w = BufferUtils.createIntBuffer(1);
        IntBuffer h = BufferUtils.createIntBuffer(1);
        IntBuffer comp = BufferUtils.createIntBuffer(1);
        ByteBuffer data = stbi_load(path.toString(), w, h, comp, 4);
        if (data == null) {
            throw new RuntimeException("Failed to load texture: " + stbi_failure_reason());
        }

        int texId = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, texId);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

        glTexImage2D(
            GL_TEXTURE_2D,
            0,
            GL_RGBA8,
            w.get(0),
            h.get(0),
            0,
            GL_RGBA,
            GL_UNSIGNED_BYTE,
            data
        );

        stbi_image_free(data);
        return texId;
    }
}
