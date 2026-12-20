package isonomicon.c;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import isonomicon.b.ProblemPaletteRemover;
import isonomicon.io.LittleEndianDataInputStream;
import isonomicon.io.VoxIO;
import isonomicon.io.extended.VoxIOExtended;
import isonomicon.io.extended.VoxModel;
import isonomicon.physical.Stuff;
import isonomicon.physical.Tools3D;
import isonomicon.visual.Coloring;

public class ColorGuardRemapper extends ApplicationAdapter {
    @Override
    public void create() {
        VoxIOExtended.SCALE = false;
        VoxIOExtended.SOAK = false;
        VoxIOExtended.GENERAL = true;
        FileHandle[] top = Gdx.files.local("specialized/c/color_guard").list();
        process(top);
        Gdx.app.exit();
    }

    public void process(FileHandle[] list){
        for(FileHandle fh : list){
            if(fh.isDirectory()){
                process(fh.list());
            } else {
                VoxModel model = VoxIOExtended.readVox(new LittleEndianDataInputStream(fh.read()));
                // if already c-palette, don't process it.
                if((VoxIO.lastPalette[2] >>> 24) < 25)
                    continue;
                for(byte[][][] grid : model.grids){
                    Tools3D.remap(grid, Stuff.REMAP_B_TO_C);
                }
                // make sure that a connector sentinel is present if it should be.
                if(model.grids.get(0)[10][10][0] == 0)
                    model.grids.get(0)[10][10][0] = -1;
                VoxIOExtended.writeVOX(fh.path(), VoxIOExtended.mergeModelSimple(model, 0, 0, 0, 0), Coloring.YAM4);
            }
        }
    }

    public static void main(String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Color Guard Palette Remapper");
        config.setWindowedMode(400, 400);
        config.setIdleFPS(10);
        config.setForegroundFPS(10);
        config.useVsync(true);
        config.setResizable(false);
        config.disableAudio(true);
        new Lwjgl3Application(new ColorGuardRemapper(), config);
    }

}
