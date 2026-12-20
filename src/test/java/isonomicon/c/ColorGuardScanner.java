package isonomicon.c;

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
import isonomicon.visual.Coloring;

/**
 * Index   1 occurred 0 times; it maps to constant black
 * Index   2 occurred 1621 times; it maps to shadow
 * Index   3 occurred 23543 times; it maps to tire rubber
 * Index   4 occurred 482 times; it maps to dark eye
 * Index   5 occurred 3319 times; it maps to coal or asphalt
 * Index   6 occurred 170 times; it maps to dark glass
 * Index   7 occurred 26310 times; it maps to dull metal
 * Index   8 occurred 0 times; it maps to grim static
 * Index   9 occurred 0 times; it maps to constant gray
 * Index  10 occurred 10566 times; it maps to scratched metal
 * Index  11 occurred 0 times; it maps to dead eye
 * Index  12 occurred 4269 times; it maps to gray glass
 * Index  13 occurred 930 times; it maps to polished metal
 * Index  14 occurred 0 times; it maps to gleaming metal
 * Index  15 occurred 0 times; it maps to constant white
 * Index  16 occurred 3320 times; it maps to leather
 * Index  17 occurred 4780 times; it maps to wet dirt or mud
 * Index  18 occurred 13345 times; it maps to dry dirt
 * Index  19 occurred 9797 times; it maps to rubble
 * Index  20 occurred 13807 times; it maps to sand
 * Index  21 occurred 2899 times; it maps to knotted wood
 * Index  22 occurred 0 times; it maps to polished wood
 * Index  23 occurred 204 times; it maps to old wood
 * Index  24 occurred 153 times; it maps to fresh wood
 * Index  25 occurred 30 times; it maps to light eye
 * Index  26 occurred 0 times; it maps to dirty cloth
 * Index  27 occurred 21116 times; it maps to rusted metal
 * Index  28 occurred 15336 times; it maps to base cloth
 * Index  29 occurred 0 times; it maps to rope
 * Index  30 occurred 0 times; it maps to ceramic
 * Index  31 occurred 1839 times; it maps to smoke
 * Index  32 occurred 0 times; it maps to raw stone
 * Index  33 occurred 0 times; it maps to worked stone
 * Index  34 occurred 158 times; it maps to ore
 * Index  35 occurred 0 times; it maps to chipped stone
 * Index  36 occurred 168 times; it maps to cycling light 0
 * Index  37 occurred 140 times; it maps to cycling light 1
 * Index  38 occurred 112 times; it maps to cycling light 2
 * Index  39 occurred 84 times; it maps to cycling light 3
 * Index  40 occurred 1201 times; it maps to flickering light on
 * Index  41 occurred 122 times; it maps to flickering light off
 * Index  42 occurred 224 times; it maps to radiation pulse 0
 * Index  43 occurred 0 times; it maps to radiation pulse 1
 * Index  44 occurred 0 times; it maps to radiation pulse 2
 * Index  45 occurred 0 times; it maps to radiation pulse 3
 * Index  46 occurred 331 times; it maps to dull metal swap 0
 * Index  47 occurred 335 times; it maps to dull metal swap 1
 * Index  48 occurred 1233 times; it maps to scratched metal swap 0
 * Index  49 occurred 1288 times; it maps to scratched metal swap 1
 * Index  50 occurred 15619 times; it maps to snow
 * Index  51 occurred 3060 times; it maps to deep water
 * Index  52 occurred 3990 times; it maps to slow water
 * Index  53 occurred 354 times; it maps to fast water
 * Index  54 occurred 0 times; it maps to broken glass
 * Index  55 occurred 32 times; it maps to ice glint
 * Index  56 occurred 51 times; it maps to splash lowest
 * Index  57 occurred 43 times; it maps to splash rise
 * Index  58 occurred 40 times; it maps to splash highest
 * Index  59 occurred 43 times; it maps to splash curl
 * Index  60 occurred 44 times; it maps to ice
 * Index  61 occurred 0 times; it maps to oil
 * Index  62 occurred 0 times; it maps to wet stone
 * Index  63 occurred 0 times; it maps to damaged concrete
 * Index  64 occurred 0 times; it maps to dirty concrete
 * Index  65 occurred 0 times; it maps to clean concrete
 * Index  66 occurred 0 times; it maps to terminal space 0
 * Index  67 occurred 0 times; it maps to terminal space 1
 * Index  68 occurred 0 times; it maps to terminal space 2
 * Index  69 occurred 0 times; it maps to terminal space 3
 * Index  70 occurred 0 times; it maps to metal glint
 * Index  71 occurred 0 times; it maps to cursed metal wink
 * Index  72 occurred 0 times; it maps to cursed metal
 * Index  73 occurred 0 times; it maps to rock salt
 * Index  74 occurred 0 times; it maps to magic crystal
 * Index  75 occurred 0 times; it maps to crystal glint
 * Index  76 occurred 0 times; it maps to marked fluff low
 * Index  77 occurred 0 times; it maps to marked fluff base
 * Index  78 occurred 1398 times; it maps to marked fluff high
 * Index  79 occurred 0 times; it maps to scuff marks low
 * Index  80 occurred 0 times; it maps to scuff marks base
 * Index  81 occurred 0 times; it maps to scuff marks high
 * Index  82 occurred 452 times; it maps to fluff low
 * Index  83 occurred 2502 times; it maps to fluff base
 * Index  84 occurred 0 times; it maps to fluff high
 * Index  85 occurred 0 times; it maps to shell low
 * Index  86 occurred 0 times; it maps to shell base
 * Index  87 occurred 0 times; it maps to shell high
 * Index  88 occurred 0 times; it maps to caked mud
 * Index  89 occurred 0 times; it maps to antler or horn
 * Index  90 occurred 760 times; it maps to bone beak claw
 * Index  91 occurred 280 times; it maps to camouflage low
 * Index  92 occurred 196 times; it maps to camouflage base
 * Index  93 occurred 224 times; it maps to camouflage high
 * Index  94 occurred 3046 times; it maps to moss
 * Index  95 occurred 565 times; it maps to glossy leaf
 * Index  96 occurred 9291 times; it maps to matte leaf
 * Index  97 occurred 0 times; it maps to shiny metal low
 * Index  98 occurred 0 times; it maps to shiny metal base
 * Index  99 occurred 1758 times; it maps to shiny metal high
 * Index 100 occurred 30615 times; it maps to painted metal low
 * Index 101 occurred 199705 times; it maps to painted metal base
 * Index 102 occurred 0 times; it maps to painted metal high
 * Index 103 occurred 0 times; it maps to mollusk body low
 * Index 104 occurred 0 times; it maps to mollusk body base
 * Index 105 occurred 0 times; it maps to mollusk body high
 * Index 106 occurred 0 times; it maps to fungus warning
 * Index 107 occurred 1260 times; it maps to shock spawner
 * Index 108 occurred 0 times; it maps to shock particle
 * Index 109 occurred 512 times; it maps to rot low
 * Index 110 occurred 0 times; it maps to rot base
 * Index 111 occurred 0 times; it maps to rot high
 * Index 112 occurred 0 times; it maps to blood or gore
 * Index 113 occurred 8 times; it maps to evil eye
 * Index 114 occurred 438 times; it maps to lips
 * Index 115 occurred 166 times; it maps to lava
 * Index 116 occurred 0 times; it maps to hot metal
 * Index 117 occurred 0 times; it maps to searing metal
 * Index 118 occurred 0 times; it maps to cooked meat
 * Index 119 occurred 0 times; it maps to raw meat
 * Index 120 occurred 0 times; it maps to burlap
 * Index 121 occurred 0 times; it maps to bruise
 * Index 122 occurred 50 times; it maps to nose
 * Index 123 occurred 36251 times; it maps to base skin
 * Index 124 occurred 0 times; it maps to freckle
 * Index 125 occurred 494 times; it maps to ears
 * Index 126 occurred 0 times; it maps to scar
 * Index 127 occurred 0 times; it maps to marked cardboard
 * Index 128 occurred 0 times; it maps to dirty cardboard
 * Index 129 occurred 0 times; it maps to bare cardboard
 * Index 130 occurred 224 times; it maps to ember spawner
 * Index 131 occurred 55 times; it maps to ember
 * Index 132 occurred 524 times; it maps to hot fire
 * Index 133 occurred 0 times; it maps to raw fabric low
 * Index 134 occurred 0 times; it maps to raw fabric base
 * Index 135 occurred 160 times; it maps to raw fabric high
 * Index 136 occurred 0 times; it maps to soft plastic low
 * Index 137 occurred 0 times; it maps to soft plastic base
 * Index 138 occurred 0 times; it maps to soft plastic high
 * Index 139 occurred 0 times; it maps to foamy drink
 * Index 140 occurred 0 times; it maps to drink froth
 * Index 141 occurred 224 times; it maps to bright fire
 * Index 142 occurred 261 times; it maps to gold
 * Index 143 occurred 0 times; it maps to gold glint
 * Index 144 occurred 0 times; it maps to fiery spark
 * Index 145 occurred 0 times; it maps to dull carapace low
 * Index 146 occurred 0 times; it maps to dull carapace base
 * Index 147 occurred 0 times; it maps to dull carapace high
 * Index 148 occurred 0 times; it maps to dried plant low
 * Index 149 occurred 3218 times; it maps to dried plant base
 * Index 150 occurred 0 times; it maps to dried plant high
 * Index 151 occurred 0 times; it maps to fungus gills
 * Index 152 occurred 0 times; it maps to fungus cap
 * Index 153 occurred 2032 times; it maps to constant light
 * Index 154 occurred 0 times; it maps to pure glow low
 * Index 155 occurred 0 times; it maps to pure glow base
 * Index 156 occurred 0 times; it maps to pure glow high
 * Index 157 occurred 0 times; it maps to overripe fruit
 * Index 158 occurred 342 times; it maps to ripe fruit
 * Index 159 occurred 399 times; it maps to unripe fruit
 * Index 160 occurred 61 times; it maps to strobe off
 * Index 161 occurred 0 times; it maps to radioactive glow
 * Index 162 occurred 28 times; it maps to strobe on
 * Index 163 occurred 0 times; it maps to dull scales low
 * Index 164 occurred 0 times; it maps to dull scales base
 * Index 165 occurred 0 times; it maps to dull scales high
 * Index 166 occurred 0 times; it maps to helpful glow low
 * Index 167 occurred 0 times; it maps to helpful glow base
 * Index 168 occurred 0 times; it maps to helpful glow high
 * Index 169 occurred 0 times; it maps to tinted glass
 * Index 170 occurred 0 times; it maps to patina
 * Index 171 occurred 4220 times; it maps to clear glass
 * Index 172 occurred 0 times; it maps to rough gem
 * Index 173 occurred 0 times; it maps to chill spawner
 * Index 174 occurred 0 times; it maps to chill particle
 * Index 175 occurred 0 times; it maps to shiny carapace low
 * Index 176 occurred 0 times; it maps to shiny carapace base
 * Index 177 occurred 0 times; it maps to shiny carapace high
 * Index 178 occurred 0 times; it maps to glossy scales low
 * Index 179 occurred 0 times; it maps to glossy scales base
 * Index 180 occurred 0 times; it maps to glossy scales high
 * Index 181 occurred 0 times; it maps to durable fabric low
 * Index 182 occurred 0 times; it maps to durable fabric base
 * Index 183 occurred 0 times; it maps to durable fabric high
 * Index 184 occurred 0 times; it maps to glossy plastic low
 * Index 185 occurred 0 times; it maps to glossy plastic base
 * Index 186 occurred 0 times; it maps to glossy plastic high
 * Index 187 occurred 1946 times; it maps to dyed fabric low
 * Index 188 occurred 2281 times; it maps to dyed fabric base
 * Index 189 occurred 0 times; it maps to dyed fabric high
 * Index 190 occurred 0 times; it maps to ink low
 * Index 191 occurred 0 times; it maps to ink base
 * Index 192 occurred 0 times; it maps to ink high
 * Index 193 occurred 0 times; it maps to contrast metal low
 * Index 194 occurred 14533 times; it maps to contrast metal base
 * Index 195 occurred 18036 times; it maps to contrast metal high
 * Index 196 occurred 0 times; it maps to dark matter low
 * Index 197 occurred 0 times; it maps to dark matter base
 * Index 198 occurred 0 times; it maps to dark matter high
 * Index 199 occurred 0 times; it maps to dread particle
 * Index 200 occurred 0 times; it maps to dread spawner
 * Index 201 occurred 0 times; it maps to translucent plastic
 * Index 202 occurred 434 times; it maps to toxic sludge
 * Index 203 occurred 0 times; it maps to sludge bubble
 * Index 204 occurred 3032 times; it maps to poison dust
 * Index 205 occurred 0 times; it maps to hard light low
 * Index 206 occurred 0 times; it maps to hard light base
 * Index 207 occurred 0 times; it maps to hard light high
 * Index 208 occurred 60 times; it maps to flower low
 * Index 209 occurred 0 times; it maps to flower base
 * Index 210 occurred 0 times; it maps to flower high
 * Index 211 occurred 0 times; it maps to magic hot fire
 * Index 212 occurred 0 times; it maps to magic bright fire
 * Index 213 occurred 0 times; it maps to magic spark
 * Index 214 occurred 0 times; it maps to harmful glow low
 * Index 215 occurred 0 times; it maps to harmful glow base
 * Index 216 occurred 0 times; it maps to harmful glow high
 * Index 217 occurred 0 times; it maps to wine
 * Index 218 occurred 0 times; it maps to magic ember spawner
 * Index 219 occurred 0 times; it maps to magic ember
 * Index 220 occurred 130 times; it maps to constant red
 * Index 221 occurred 33 times; it maps to head to neck
 * Index 222 occurred 0 times; it maps to unused 222
 * Index 223 occurred 0 times; it maps to unused 223
 * Index 224 occurred 0 times; it maps to unused 224
 * Index 225 occurred 0 times; it maps to unused 225
 * Index 226 occurred 20 times; it maps to constant orange
 * Index 227 occurred 46 times; it maps to glowing mark 0
 * Index 228 occurred 52 times; it maps to glowing mark 1
 * Index 229 occurred 48 times; it maps to glowing mark 2
 * Index 230 occurred 54 times; it maps to glowing mark 3
 * Index 231 occurred 0 times; it maps to unused 231
 * Index 232 occurred 309 times; it maps to constant yellow
 * Index 233 occurred 1460 times; it maps to primary weapon front
 * Index 234 occurred 0 times; it maps to primary weapon rear
 * Index 235 occurred 0 times; it maps to miasma
 * Index 236 occurred 42 times; it maps to secondary weapon front
 * Index 237 occurred 32 times; it maps to secondary weapon rear
 * Index 238 occurred 0 times; it maps to constant green
 * Index 239 occurred 0 times; it maps to unused 239
 * Index 240 occurred 0 times; it maps to floor reserved
 * Index 241 occurred 0 times; it maps to cloud
 * Index 242 occurred 0 times; it maps to unused 242
 * Index 243 occurred 0 times; it maps to dissipating magic
 * Index 244 occurred 0 times; it maps to constant blue
 * Index 245 occurred 0 times; it maps to glowing base 0
 * Index 246 occurred 0 times; it maps to glowing base 1
 * Index 247 occurred 0 times; it maps to glowing base 2
 * Index 248 occurred 0 times; it maps to glowing base 3
 * Index 249 occurred 0 times; it maps to constant purple
 * Index 250 occurred 0 times; it maps to unused 250
 * Index 251 occurred 0 times; it maps to unused 251
 * Index 252 occurred 0 times; it maps to unused 252
 * Index 253 occurred 0 times; it maps to unused 253
 * Index 254 occurred 0 times; it maps to unused 254
 * Index 255 occurred 79 times; it maps to connector sentinel
 */
public class ColorGuardScanner extends ApplicationAdapter {
    public long[] counts = new long[256];

    @Override
    public void create() {
        VoxIOExtended.SCALE = false;
        VoxIOExtended.SOAK = false;
        VoxIOExtended.GENERAL = true;
        Tools3D.SHADOWS = false;
        FileHandle[] top = Gdx.files.local("specialized/c/color_guard").list();
        process(top);

        for (int i = 1; i < 256; i++) {
            System.out.printf("Index %3d occurred %d times; it maps to %s\n", i, counts[i], Stuff.STUFFS_C[i].name);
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
                // if not c-palette, don't process it.
                if((VoxIO.lastPalette[2] >>> 24) >= 25)
                    continue;
                for(byte[][][] grid : model.grids){
                    for (int x = 0; x < grid.length; x++) {
                        for (int y = 0; y < grid[x].length; y++) {
                            for (int z = 0; z < grid[x][y].length; z++) {
                                final byte v = grid[x][y][z];
                                counts[v & 255]++;
                                if(v == -1) System.out.println("Connector Sentinel found at " + fh.path());
                            }
                        }
                    }
                }
            }
        }
    }

    public static void main(String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Color Guard C Palette Scanner");
        config.setWindowedMode(400, 400);
        config.setIdleFPS(10);
        config.setForegroundFPS(10);
        config.useVsync(true);
        config.setResizable(false);
        config.disableAudio(true);
        new Lwjgl3Application(new ColorGuardScanner(), config);
    }

}
