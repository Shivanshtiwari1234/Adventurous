public class Chunk {

    static final int SIZE = 16;

    int selectedX = -1;
    int selectedZ = -1;

    void render(Renderer r) {
        for (int sum = (SIZE - 1) * 2; sum >= 0; sum--) {
            int xStart = Math.max(0, sum - (SIZE - 1));
            int xEnd = Math.min(SIZE - 1, sum);
            for (int x = xStart; x <= xEnd; x++) {
                int z = sum - x;
                boolean selected = (x == selectedX && z == selectedZ);
                r.cube(x, 0, z, selected);
            }
        }
    }

    void pick(Camera cam, float sx, float sy) {
        float wx = cam.worldX(sx, sy);
        float wz = cam.worldZ(sx, sy);

        int bx = Math.round(wx);
        int bz = Math.round(wz);

        if (bx >= 0 && bx < SIZE && bz >= 0 && bz < SIZE) {
            selectedX = bx;
            selectedZ = bz;
        } else {
            selectedX = selectedZ = -1;
        }
    }
}
