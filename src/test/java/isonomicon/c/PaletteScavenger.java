package isonomicon.c;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.github.tommyettinger.anim8.FastPNG;
import com.github.tommyettinger.digital.Base;
import com.github.tommyettinger.ds.IntIntMap;
import com.github.tommyettinger.ds.IntOrderedSet;
import isonomicon.physical.Stuff;

import java.io.IOException;

/**
 * Index 1 (glossy leather, maps to ID 16, leather) has 2 variations: [0x000000FF, 0x3A1F29FF]
 * Index 2 (matte leather, maps to ID 3, tire rubber) has 2 variations: [0x282828FF, 0x411D2BFF]
 * Index 3 (rusted metal, maps to ID 27, rusted metal) has 6 variations: [0x543A28FF, 0x52473EFF, 0x5A3531FF, 0x523F00FF, 0x52324BFF, 0x3E4142FF]
 * Index 4 (dull metal, maps to ID 7, dull metal) has 6 variations: [0x707476FF, 0x73787FFF, 0x7E695BFF, 0x79745CFF, 0x70708EFF, 0x697962FF]
 * Index 5 (scratched metal, maps to ID 10, scratched metal) has 6 variations: [0xA2A2A2FF, 0xAFB4B6FF, 0xB89D89FF, 0xACA383FF, 0xA69EBBFF, 0x8CABA1FF]
 * Index 6 (polished metal, maps to ID 13, polished metal) has 6 variations: [0xB7BCBEFF, 0xB0DEF1FF, 0xCEB7ADFF, 0xBABFAEFF, 0xB0BDD6FF, 0xA7C5B4FF]
 * Index 26 (shining mark, maps to ID 99, shiny metal high) has 8 variations: [0xFF2346FF, 0x00FFFBFF, 0xFFA800FF, 0x978688FF, 0xDDE6FFFF, 0xC4D400FF, 0x24837BFF, 0xD8AAFFFF]
 * Index 27 (accented mark, maps to ID 195, contrast metal high) has 8 variations: [0xB5001BFF, 0x008B86FF, 0xC99E48FF, 0x6B7061FF, 0xB1BBD8FF, 0x8FB800FF, 0x187170FF, 0xC08FFFFF]
 * Index 28 (bold mark, maps to ID 101, painted metal base) has 8 variations: [0x2C3445FF, 0xC6E1F2FF, 0xC20053FF, 0xEA4B00FF, 0xF7CE00FF, 0x008C00FF, 0x2E45AEFF, 0x7B00FFFF]
 * Index 29 (deep mark, maps to ID 100, painted metal low) has 8 variations: [0x07142EFF, 0x8EA1B8FF, 0x9A004EFF, 0xC65100FF, 0xB48800FF, 0x006A00FF, 0x151DAEFF, 0x5200A4FF]
 * Index 32 (raw stone, maps to ID 32, raw stone) has 3 variations: [0xA63C7EFF, 0x0093A8FF, 0x846E47FF]
 * Index 33 (worked stone, maps to ID 194, contrast metal base) has 8 variations: [0xAA2B40FF, 0x00A1AFFF, 0xD48900FF, 0x6D656AFF, 0x8FA2C2FF, 0x52B700FF, 0x006E6DFF, 0x7A6789FF]
 * Index 34 (chipped stone, maps to ID 35, chipped stone) has 7 variations: [0xB06171FF, 0x00BEC9FF, 0xBD9751FF, 0x8D8489FF, 0x95AAD1FF, 0x008B9CFF, 0x856DB3FF]
 * Index 40 (marked cloth, maps to ID 187, dyed fabric low) has 8 variations: [0xC30000FF, 0x009185FF, 0x831D00FF, 0x726868FF, 0x7E9DB4FF, 0xA7D400FF, 0x00494DFF, 0x967DEBFF]
 * Index 41 (base cloth, maps to ID 28, base cloth) has 8 variations: [0x1E0E0EFF, 0xC6C0D1FF, 0xC90039FF, 0xEA4F00FF, 0xE9B600FF, 0x008000FF, 0x15459DFF, 0x6A00FFFF]
 * Index 42 (highlight cloth, maps to ID 188, dyed fabric base) has 8 variations: [0xF50000FF, 0x73D9E9FF, 0xA52E00FF, 0x937F76FF, 0xC5E2FFFF, 0x96F000FF, 0x008686FF, 0xAF75FFFF]
 * Index 43 (shiny cloth, maps to ID 135, raw fabric high) has 8 variations: [0xFF5F52FF, 0xA9FFFFFF, 0xDC2041FF, 0xB3A8A7FF, 0xF3F8FFFF, 0xBDFF00FF, 0x009AAFFF, 0xAC91FFFF]
 * Index 68 (gray glass, maps to ID 12, gray glass) has 3 variations: [0x868686FF, 0x528B9FFF, 0x434647FF]
 * Index 76 (strobe off, maps to ID 160, strobe off) has 3 variations: [0x293B35FF, 0x2E3B20FF, 0x2D3061FF]
 * Index 80 (strobe on, maps to ID 162, strobe on) has 3 variations: [0xF4FAD2FF, 0xB9DDFFFF, 0xD3E1FFFF]
 * Index 81 (constant light, maps to ID 153, constant light) has 4 variations: [0xF4FFD7FF, 0xCDFFFFFF, 0xCDE3FFFF, 0xCEDEFFFF]
 * Index 89 (metal glint, maps to ID 70, metal glint) has 5 variations: [0xA2DBFFFF, 0xE0CFC2FF, 0xC0DDB1FF, 0xC1CAFFFF, 0x93E9BFFF]
 * Index 124 (cloth pieces, maps to ID 120, burlap) has 7 variations: [0x484330FF, 0xD30000FF, 0xCC4B00FF, 0xBF8900FF, 0x005F00FF, 0x233482FF, 0x5939A6FF]
 */
public class PaletteScavenger extends ApplicationAdapter {
    public FileHandle[] palettes;
    public Pixmap workingPalette;
    public Pixmap oldPalette;

    private FastPNG png;

    private static final Stuff[] STUFFS_B = Stuff.STUFFS_B;
    private static final Stuff[] STUFFS_C = Stuff.STUFFS_C;
    private static final IntIntMap REMAP = Stuff.REMAP_B_TO_C;

    public static <T extends CharSequence & Appendable> T appendColor(T builder, int number){
        try {
            builder.append("0x");
        } catch (IOException ignored) {
        }
        return Base.BASE16.appendUnsigned(builder, number);
    }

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
        IntOrderedSet unique = new IntOrderedSet(16);
        for (int col = 1; col < 256; col++) {
            unique.clear();
            for (int army = 0; army < 8; army++) {
                unique.add(oldPalette.getPixel(col-1, army));
            }
            if(unique.size() != 1 && STUFFS_B[col].id == (byte)STUFFS_B[col].appearsAs) {
                System.out.print("Index " + col + " (" + STUFFS_B[col].name + ", maps to ID " + REMAP.getOrDefault(col, 0) + ", " + STUFFS_C[REMAP.getOrDefault(col, 0)].name + ") has " + unique.size() + " variations: ");
                System.out.println(unique.toString(", ", true, PaletteScavenger::appendColor));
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
        config.setTitle("Isonomicon C Scavenger");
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

