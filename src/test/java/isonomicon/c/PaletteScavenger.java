package isonomicon.c;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.github.tommyettinger.anim8.FastPNG;
import com.github.tommyettinger.ds.IntIntMap;
import com.github.tommyettinger.ds.IntSet;
import isonomicon.physical.Stuff;
import isonomicon.visual.Coloring;

import java.io.IOException;

/**
 * Variation at index 1, 'glossy leather': 2 variations
 * Variation at index 2, 'matte leather': 2 variations
 * Variation at index 3, 'rusted metal': 6 variations
 * Variation at index 4, 'dull metal': 6 variations
 * Variation at index 5, 'scratched metal': 6 variations
 * Variation at index 6, 'polished metal': 6 variations
 * Variation at index 26, 'shining mark': 8 variations
 * Variation at index 27, 'accented mark': 8 variations
 * Variation at index 28, 'bold mark': 8 variations
 * Variation at index 29, 'deep mark': 8 variations
 * Variation at index 32, 'raw stone': 3 variations
 * Variation at index 33, 'worked stone': 8 variations
 * Variation at index 34, 'chipped stone': 7 variations
 * Variation at index 40, 'marked cloth': 8 variations
 * Variation at index 41, 'base cloth': 8 variations
 * Variation at index 42, 'highlight cloth': 8 variations
 * Variation at index 43, 'shiny cloth': 8 variations
 * Variation at index 68, 'gray glass': 3 variations
 * Variation at index 76, 'strobe off': 3 variations
 * Variation at index 80, 'strobe on': 3 variations
 * Variation at index 81, 'constant light': 4 variations
 * Variation at index 89, 'metal glint': 5 variations
 * Variation at index 124, 'cloth pieces': 7 variations
 */
public class PaletteScavenger extends ApplicationAdapter {
    public FileHandle[] palettes;
    public Pixmap workingPalette;
    public Pixmap oldPalette;

    private FastPNG png;

    private static final Stuff[] STUFFS_B = Stuff.STUFFS_B;
    private static final Stuff[] STUFFS_C = Stuff.STUFFS_C;
    private static final IntIntMap REMAP = Stuff.REMAP_B_TO_C;

    @Override
    public void create() {
        oldPalette = new Pixmap(Gdx.files.internal("palettes/b/ColorGuardMasterPalette.png"));
        palettes = new FileHandle[]{
                Gdx.files.local("palettes/c/ColorGuardBaseDark.png"),
                Gdx.files.local("palettes/c/ColorGuardBaseWhite.png"),
                Gdx.files.local("palettes/c/ColorGuardBaseRed.png"),
                Gdx.files.local("palettes/c/ColorGuardBaseOrange.png"),
                Gdx.files.local("palettes/c/ColorGuardBaseYellow.png"),
                Gdx.files.local("palettes/c/ColorGuardBaseGreen.png"),
                Gdx.files.local("palettes/c/ColorGuardBaseBlue.png"),
                Gdx.files.local("palettes/c/ColorGuardBasePurple.png"),
        };
        IntSet unique = new IntSet(16);
        for (int col = 1; col < 256; col++) {
            unique.clear();
            for (int army = 0; army < 8; army++) {
                unique.add(oldPalette.getPixel(col-1, army));
            }
            if(unique.size() != 1 && STUFFS_B[col].id == (byte)STUFFS_B[col].appearsAs) {
                System.out.println("Variation at index " + col + ", '" + STUFFS_B[col].name + "': " + unique.size() + " variations");
            }
        }

//        workingPalette = new Pixmap(Gdx.files.internal("palettes/b/ColorGuardMasterPalette.png"));
//        int hairA, hairB, scar, skin, nose, freckle, ears;
//        for (int appearance = 0, lk = 0; appearance < 153; lk++) {
//            if(lk == 3 || lk == 8 || lk == 11 || lk == 18 || lk == 21 || lk == 25)
//                continue;
//            int la = lk << 3;
//            hairA = oldPalette.getPixel(225, la); // 49
//            hairB = oldPalette.getPixel(223, la); // 50
//            scar = oldPalette.getPixel(217, la); // 51
//            skin = oldPalette.getPixel(216, la); // 52
//            nose = Coloring.lerp(oldPalette.getPixel(221, la), skin, 0.6f); // 53
//            freckle = oldPalette.getPixel(218, la); // 54
//            ears = oldPalette.getPixel(220, la); // 55
//            for (int faction = 0; faction < 8; faction++) {
////                workingPalette.drawPixmap(palettes[faction], 0, appearance + faction);
//                workingPalette.drawPixel(49-1, appearance + faction, hairA);
//                workingPalette.drawPixel(50-1, appearance + faction, hairB);
//                workingPalette.drawPixel(51-1, appearance + faction, scar);
//                workingPalette.drawPixel(52-1, appearance + faction, skin);
//                workingPalette.drawPixel(53-1, appearance + faction, nose);
//                workingPalette.drawPixel(54-1, appearance + faction, freckle);
//                workingPalette.drawPixel(55-1, appearance + faction, ears);
//            }
//            appearance += 8;
//        }
//        png = new FastPNG();
//        png.setFlipY(false);
//        try {
//            png.write(Gdx.files.local("ColorGuardMasterPalette.png"), workingPalette);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
        Gdx.app.exit();
    }

    @Override
    public void render() {
    }


    public static void main(String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Isonomicon Scavenger");
        config.setWindowedMode(400, 400);
        config.setIdleFPS(10);
        config.setForegroundFPS(10);
        config.useVsync(true);
        config.setResizable(false);
        config.disableAudio(true);
        final PaletteScavenger app = new PaletteScavenger();
        new Lwjgl3Application(app, config);
    }

}

