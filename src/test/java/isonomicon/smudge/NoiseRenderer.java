package isonomicon.smudge;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.TimeUtils;
import com.github.tommyettinger.anim8.AnimatedGif;
import com.github.tommyettinger.anim8.AnimatedPNG;
import com.github.tommyettinger.anim8.Dithered;
import com.github.tommyettinger.digital.Base;
import com.github.yellowstonegames.grid.*;
import isonomicon.app.AppConfig;
import isonomicon.io.VoxIO;
import isonomicon.physical.Tools3D;
import isonomicon.physical.VoxMaterial;
import isonomicon.visual.Coloring;
import isonomicon.visual.SmudgeRenderer;

import static java.lang.Math.abs;

public class NoiseRenderer extends ApplicationAdapter {
//    public static final int QUALITY = 48;
    public static final int SCREEN_WIDTH = 512;//640;
    public static final int SCREEN_HEIGHT = 512;//720;
    private SmudgeRenderer renderer;
    private INoise noise;

    private static final int SMALL_SIZE = 33, MID_SIZE = SMALL_SIZE << 1, LARGE_SIZE = SMALL_SIZE << 2;
    private byte[][][] tempVoxels = new byte[SMALL_SIZE][SMALL_SIZE][SMALL_SIZE];
    private byte[][][] midVoxels = new byte[MID_SIZE][MID_SIZE][MID_SIZE];
    private byte[][][] voxels = new byte[LARGE_SIZE][LARGE_SIZE][LARGE_SIZE];
    private String name;
    private AnimatedGif gif;
//    PixmapIO.PNG png;
//    private PNG8 png8;
//    private AnimatedPNG apng;
    public NoiseRenderer(String[] args){
    }
    @Override
    public void create() {
        System.out.println("Setting up...");
//        long seed = System.nanoTime();
        long seed = Base.BASE36.readLong("000XQNC0QHB1G");
//        noise = new Noise((int)System.nanoTime(), 0x1p-3f, Noise.CUBIC_FRACTAL, 2);
//        noise = new Noise((int)System.nanoTime(), 0x1p-3f, Noise.CUBIC_FRACTAL, 2);
//        noise = new Noise(Base.BASE36.readInt("VOXEL2"), 0x1p-2f, Noise.CUBIC_FRACTAL, 2);
//        noise2 = new FastNoise(-4321, 0x1p-4f, FastNoise.PERLIN_FRACTAL, 2);

//        INoise n = new BasicHashNoise((int)System.nanoTime(), new FlawedPointHash.CubeHash((int)(System.nanoTime() >>> 32), 8));
        INoise n = new CubicNoise((int)seed, new FlawedPointHash.CubeHash((int)(seed >>> 32), 8));
        noise = new NoiseWrapper(n, 0x1p-3f, NoiseWrapper.RIDGED_MULTI, 2);
//        noise.setFractalType(Noise.RIDGED_MULTI);
//        noise.setFractalType(Noise.FBM);
//        noise.setPointHash(new FlawedPointHash.CubeHash(~noise.getSeed(), 8));
        this.name = "Noise_"+Base.BASE36.unsigned(seed);

        long startTime = TimeUtils.millis();
//        png = new PixmapIO.PNG();
//        png8 = new PNG8();
        gif = new AnimatedGif();
//        png = new PixmapIO.PNG();
//        png.setFlipY(true);
//        png.setCompression(2);
//        apng = new AnimatedPNG();
        gif.setDitherAlgorithm(AppConfig.DITHER);
        gif.setDitherStrength(AppConfig.STRENGTH);
        System.out.println("Loading...");
//        System.out.println("Produced "+SMALL_SIZE+"x"+SMALL_SIZE+"x"+SMALL_SIZE+" noise.");
        Gdx.files.local("out/" + name + '/').mkdirs();
        Pixmap pixmap;
        int frames = Integer.highestOneBit(MID_SIZE) << 2;
        Array<Pixmap> pm = new Array<>(frames);
        final float fraction = 1f / (frames);
        for (int i = 0; i < frames; i++) {
            for (int f = 0; f < 1; f++) {
                System.out.print(i + ": ");
                if((i & 3) == 0) {
                    load(i >>> 2);
                    VoxIO.writeVOX("out/" + name + '/' + name + "_" + (i >> 2) + ".vox", voxels, renderer.palette, VoxIO.lastMaterials);
                }
                pixmap = renderer.drawSplats(voxels, i * fraction, f, VoxIO.lastMaterials);
                Pixmap p = new Pixmap(pixmap.getWidth(), pixmap.getHeight(), pixmap.getFormat());
                p.drawPixmap(pixmap, 0, 0);
                pm.add(p);
//                try {
//                    png.write(Gdx.files.local("out/" + name + '/' + name + "_angle" + i + "_" + f + ".png"), p);
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
//                png8.write(Gdx.files.local("out/" + name + '/' + name + "_angle" + i + ".png"), p, false, true);
            }
//            pm.insertRange(pm.size - 4, 4);
        }
        System.out.println("Mostly done, animation stuff in progress...");
        gif.palette = new com.github.tommyettinger.anim8.QualityPalette(pm);
        gif.write(Gdx.files.local("out/" + name + '/' + name + ".gif"), pm, 30);
//                gif.palette.exact(Coloring.HALTONITE240, PRELOAD);
//                gif.write(Gdx.files.local("out/" + name + '/' + name + "-256-color.gif"), pm, 1);
//        apng.write(Gdx.files.local("out/" + name + '/' + name + ".png"), pm, 30);
        for (Pixmap pix : pm) {
            if (!pix.isDisposed())
                pix.dispose();
        }
        System.out.println("Wrote to " + "out/" + name + '/' + name + ".gif");
        System.out.println("Finished in " + TimeUtils.timeSinceMillis(startTime) * 0.001 + " seconds.");
        Gdx.app.exit();
    }

    @Override
    public void render() {
    }


    public static void main(String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Writing Test");
        config.setWindowedMode(SCREEN_WIDTH, SCREEN_HEIGHT);
        config.setIdleFPS(10);
        config.useVsync(true);
        config.setResizable(false);
        config.disableAudio(true);
        final NoiseRenderer app = new NoiseRenderer(arg);
        new Lwjgl3Application(app, config);
    }

    public void load(int frame) {
//        int sum = 0;
        int half = (SMALL_SIZE) / 2;
        for (int x = 0; x < tempVoxels.length; x++) {
            for (int y = 0; y < tempVoxels[0].length; y++) {
                for (int z = 0; z < tempVoxels[0][0].length; z++) {
//                    sum += (tempVoxels[x][y][z] = (byte) ((Float.floatToRawIntBits(noise.getNoise(x, y, z, frame)) >> 31) & 81)); // gray-green
//                    sum += (tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.875f) >> 31) & 81)); // gray-green
//                    sum += (tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.91f) >> 31) & 44)); // gray
//                    sum += (tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - 0.8f) >> 31) & 175)); // blue
//                    sum += (tempVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.92f) >> 31) & 68))); // orange
//                    sum += (tempVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.25f) >> 31) & 68))); // orange fbm
//                    sum += (tempVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.91f) >> 31) & (int)(12 + 2f * noise2.getNoise(x, y, z, TrigTools.sin_(frame * 0x1p-6f), TrigTools.cos_(frame * 0x1p-6f)))))); // jungle greenery
//                    tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - 0.8f) >> 31) & (x + y + z + frame & 63)); // rainbow
                    tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - 0.8f) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame & 63)); // rainbow
//                    tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - 0.8f) >> 31) & 175); // blue
//                    tempVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - 0.8f) >> 31) & 68)); // orange
                }
            }
        }
//        System.out.println(sum);
        System.out.println();
        Tools3D.simpleScale(tempVoxels, midVoxels);
//        Tools3D.simpleScale(midVoxels, voxels);
        Tools3D.soakInPlace(midVoxels);
        voxels = midVoxels;
        if(renderer == null) {
            for (int i = 1; i < 256; i++) {
                VoxIO.lastMaterials.put(i, new VoxMaterial("Metal", "Roughness 0.6 Reflection 0.4 Dapple -0.04"));
            }
            renderer = new SmudgeRenderer(voxels.length);
            renderer.palette(Coloring.BETSY256);
            renderer.saturation(0f);
        }
    }
}
