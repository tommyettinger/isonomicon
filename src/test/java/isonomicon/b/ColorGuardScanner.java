package isonomicon.b;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import isonomicon.io.LittleEndianDataInputStream;
import isonomicon.io.VoxIO;
import isonomicon.io.extended.VoxIOExtended;
import isonomicon.io.extended.VoxModel;
import isonomicon.physical.Stuff;
import isonomicon.physical.Tools3D;

/**
 *
 */
public class ColorGuardScanner extends ApplicationAdapter {
    public long[] counts = new long[256];

    @Override
    public void create() {
        VoxIOExtended.SCALE = false;
        VoxIOExtended.SOAK = false;
        VoxIOExtended.GENERAL = true;
        Tools3D.SHADOWS = false;
        FileHandle[] top = Gdx.files.local("specialized/b/vox/color_guard").list();
        process(top);

        for (int i = 1; i < 256; i++) {
            System.out.printf("Index %3d occurred %d times; it maps to %s\n", i, counts[i], Stuff.STUFFS_B[i].name);
        }

        Gdx.app.exit();
    }

    public void process(FileHandle[] list){
        for(FileHandle fh : list){
            if(fh.isDirectory()){
                FileHandle[] children = fh.list();
                System.out.println("Recursing into " + fh.path() + " with " + children.length + " items");
                process(children);
            } else {
                System.out.println("Processing " + fh.path());
                VoxModel model = VoxIOExtended.readVox(new LittleEndianDataInputStream(fh.read()));
                if(model == null) {
                    System.out.println("PROBLEM WITH " + fh.path());
                    continue;
                }
                // if not b-palette, don't process it.
                if((VoxIO.lastPalette[2] >>> 24) < 25)
                    continue;
                for(byte[][][] grid : model.grids){
                    for (int x = 0; x < grid.length; x++) {
                        for (int y = 0; y < grid[x].length; y++) {
                            for (int z = 0; z < grid[x][y].length; z++) {
                                final int v = grid[x][y][z] & 255;
                                counts[v]++;
                                // It looks like raw and chipped stone are used as camo colors.
                                // They show up in Comm Copter and Recon only.
//                                if(v == 32) System.out.println("FOUND RAW STONE IN " + fh.path());
//                                else if(v == 34) System.out.println("FOUND CHIPPED STONE IN " + fh.path());
                            }
                        }
                    }
                }
            }
        }
    }

    public static void main(String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Color Guard B Palette Scanner");
        config.setWindowedMode(400, 400);
        config.setIdleFPS(10);
        config.setForegroundFPS(10);
        config.useVsync(true);
        config.setResizable(false);
        config.disableAudio(true);
        new Lwjgl3Application(new ColorGuardScanner(), config);
    }

}
