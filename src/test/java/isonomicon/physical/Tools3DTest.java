package isonomicon.physical;

import org.junit.Assert;
import org.junit.Test;

public class Tools3DTest {
    @Test
    public void testFlood(){
        byte[][][] empty = new byte[8][8][8];
        byte[][][] bounds = new byte[8][8][8];
        Tools3D.fill(bounds, 1);
        int result = Tools3D.flood(empty, bounds);
        Assert.assertEquals(0, result);

        empty[1][1][1] = 1;
        Tools3D.fill(bounds, 0);
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 2; y++) {
                for (int z = 0; z < 2; z++) {
                    bounds[x][y][z] = 2;
                }
            }
        }
        result = Tools3D.flood(empty, bounds);
        Assert.assertEquals(8, result);
        Assert.assertEquals(8, Tools3D.count(empty, 2));
    }

    @Test
    public void testKeepMinSizeParts() {
        byte[][][] separated = new byte[8][8][8];
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 2; y++) {
                for (int z = 0; z < 2; z++) {
                    separated[x][y][z] = 8;
                }
            }
        }

        separated[7][7][7] = 1;

        separated[0][7][6] = 2;
        separated[0][7][7] = 2;

        Assert.assertEquals(1, Tools3D.count(separated, 1));
        Assert.assertEquals(2, Tools3D.count(separated, 2));
        Assert.assertEquals(8, Tools3D.count(separated, 8));

        byte[][][] kept = Tools3D.keepMinSizeParts(separated, 3);

        Assert.assertEquals(8, Tools3D.count(kept));
        Assert.assertEquals(8, Tools3D.count(kept, 8));
    }
}
