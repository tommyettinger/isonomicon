package isonomicon.c;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Gdx2DPixmap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;
import com.github.tommyettinger.anim8.AnimatedGif;
import com.github.tommyettinger.digital.Base;
import com.github.tommyettinger.digital.Hasher;
import com.github.tommyettinger.digital.TrigTools;
import com.github.yellowstonegames.core.DescriptiveColorRgb;
import com.github.yellowstonegames.grid.*;
import isonomicon.app.AppConfig;
import isonomicon.io.extended.VoxIOExtended;
import isonomicon.physical.Stuff;
import isonomicon.physical.Tools3D;
import isonomicon.visual.BoxyRenderer;
import isonomicon.visual.ShaderUtils;

import java.nio.ByteBuffer;

import static java.lang.Math.abs;

public class NoiseRendererBoxy extends ApplicationAdapter {
    public static final int SCREEN_WIDTH = 512;//640;
    public static final int SCREEN_HEIGHT = 512;//720;
    private BoxyRenderer renderer;
    private INoise noise;

    private static final int SMALL_SIZE = 32 + 1, MID_SIZE = 64 + 1, LARGE_SIZE = SMALL_SIZE << 2;
//    private byte[][][] tempVoxels = new byte[SMALL_SIZE][SMALL_SIZE][SMALL_SIZE];
    private byte[][][] midVoxels = new byte[MID_SIZE][MID_SIZE][MID_SIZE];
    private byte[][][] voxels = new byte[LARGE_SIZE][LARGE_SIZE][LARGE_SIZE];
    private String name;
    private AnimatedGif gif;
//    PixmapIO.PNG png;
//    private PNG8 png8;
//    private AnimatedPNG apng;

    private int[] colors = new int[256];

    public NoiseRendererBoxy(String[] args){
        Tools3D.SHADOWS = false;
        VoxIOExtended.GENERAL = true;
        BoxyRenderer.outline = 2;
        BoxyRenderer.shrink = 0;
    }

    @Override
    public void create() {
        System.out.println("Setting up...");
        long seed = Hasher.randomize3(System.nanoTime());
        ShaderProgram indexShader = new ShaderProgram(ShaderUtils.stuffSelectVertex, ShaderUtils.stuffSelectFragment);
        if (!indexShader.isCompiled()) throw new GdxRuntimeException("Error compiling shader: " + indexShader.getLog());
        SpriteBatch batch = new SpriteBatch(256, indexShader);
        Pixmap palPix = new Pixmap(256, 1, Pixmap.Format.RGBA8888);
        for (int i = 0; i < 15; i++) {
            palPix.drawPixel(i, 0, colors[i+1] = DescriptiveColorRgb.hsl2rgb(0f, 0f, i / 14f, 1f));
        }
        for (int i = 16; i < 80; i++) {
            palPix.drawPixel(i - 1, 0, colors[i] = DescriptiveColorRgb.hsl2rgb((i - 16) / 64f, 1f, 0.5f + TrigTools.sinTurns((i - 16) / 32f) * 0.25f, 1f));
        }
        for (int i = 80; i < 112; i++) {
            palPix.drawPixel(i - 1, 0, colors[i] = DescriptiveColorRgb.hsl2rgb((i - 80) / 32f, 0.25f, 0.5f + TrigTools.sinTurns((i - 80) / 16f) * 0.25f, 1f));
        }
        for (int i = 112; i < 144; i++) {
            palPix.drawPixel(i - 1, 0, colors[i] = DescriptiveColorRgb.hsl2rgb((i - 112) / 32f, 0.5f, 0.5f + TrigTools.sinTurns((i - 112) / 16f) * 0.25f, 1f));
        }
        for (int i = 144; i < 176; i++) {
            palPix.drawPixel(i - 1, 0, colors[i] = DescriptiveColorRgb.hsl2rgb((i - 144) / 32f, 0.75f, 0.5f + TrigTools.sinTurns((i - 144) / 16f) * 0.25f, 1f));
        }
        for (int i = 176; i < 208; i++) {
            palPix.drawPixel(i - 1, 0, colors[i] = DescriptiveColorRgb.hsl2rgb((i - 176) / 32f, 0.5f, 0.25f, 1f));
        }
        for (int i = 208; i < 240; i++) {
            palPix.drawPixel(i - 1, 0, colors[i] = DescriptiveColorRgb.hsl2rgb((i - 208) / 32f, 0.5f, 0.75f, 1f));
        }
        for (int i = 240; i < 256; i++) {
            palPix.drawPixel(i - 1, 0, colors[i] = DescriptiveColorRgb.hsl2rgb((i - 240) / 16f, 0.25f, 0.25f, 1f));
        }
        Texture palette = new Texture(palPix);
//        Texture palette = new Texture(Gdx.files.local("assets/palettes/c/yam4.png"));

//        long seed = Base.BASE36.readLong("0000000000000");
//        noise = new Noise((int)System.nanoTime(), 0x1p-3f, Noise.CUBIC_FRACTAL, 2);
//        noise = new Noise((int)System.nanoTime(), 0x1p-3f, Noise.CUBIC_FRACTAL, 2);
//        noise = new Noise(Base.BASE36.readInt("VOXEL2"), 0x1p-2f, Noise.CUBIC_FRACTAL, 2);
//        noise2 = new FastNoise(-4321, 0x1p-4f, FastNoise.PERLIN_FRACTAL, 2);

//        INoise n = new BasicHashNoise((int)seed, new FlawedPointHash.CubeHash((int)(seed >>> 32), 8));
        INoise n = new CubicNoise((int)seed, new FlawedPointHash.CubeHash((int)(seed >>> 32), 8));
        noise = new NoiseWrapper(n, 0x1p-4f, NoiseWrapper.RIDGED_MULTI, 1);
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
        Gdx.files.local("out/boxy/noise/" + name + '/').mkdirs();
        load(0);
        Texture t = new Texture(renderer.palettePixmap.getWidth(), renderer.palettePixmap.getHeight(), Pixmap.Format.RGBA8888);
        Pixmap pixmap;
        int frames = Integer.highestOneBit(MID_SIZE) << 3;
        Array<Pixmap> pm = new Array<>(frames);
        final float fraction = 1f / (frames);
        for (int i = 0; i < frames; i++) {
            for (int f = 0; f < 1; f++) {
                System.out.print(i + ": ");
                if((i & 3) == 0) {
                    load(i >>> 2);
//                    VoxIOExtended.writeVOX("out/boxy/noise/" + name + '/' + name + "_" + (i >> 2) + ".vox", voxels, colors);
                }
                renderer.drawSplats(voxels, i * fraction, f);
                t.draw(renderer.palettePixmap, 0, 0);
                FrameBuffer fb = new FrameBuffer(Pixmap.Format.RGBA8888, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight(), false);
                fb.begin();
                palette.bind(1);
                ScreenUtils.clear(1f, 1f, 1f, 0f);
                batch.begin();

                indexShader.setUniformi("u_texPalette", 1);
                Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
                batch.setColor(0f, 0.5f, 0.5f, 1f);

                batch.draw(t, 0, t.getHeight(), t.getWidth(), -t.getHeight());
                batch.end();

//                    pixmap = Pixmap.createFromFrameBuffer(0, 0, t.getWidth(), t.getHeight());
                //// The above is equivalent to the following, but the above also fills the pixmap.
                pixmap = createFromFrameBuffer(0, 0, t.getWidth(), t.getHeight());

                fb.end();

                pm.add(pixmap);
                fb.dispose();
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
        gif.write(Gdx.files.local("out/boxy/noise/" + name + '/' + name + ".gif"), pm, 30);
        for (Pixmap pix : pm) {
            if (!pix.isDisposed())
                pix.dispose();
        }
        System.out.println("Wrote to " + "out/boxy/noise/" + name + '/' + name + ".gif");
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
        final NoiseRendererBoxy app = new NoiseRendererBoxy(arg);
        new Lwjgl3Application(app, config);
    }

    public static Pixmap createFromFrameBuffer(int x, int y, int w, int h) {
        Gdx.gl.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1);
        Pixmap pixmap = new Pixmap(new Gdx2DPixmap(w, h, Gdx2DPixmap.GDX2D_FORMAT_RGBA8888));
        ByteBuffer pixels = pixmap.getPixels();
        Gdx.gl.glReadPixels(x, y, w, h, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, pixels);
        return pixmap;
    }

    public void load(int frame) {
//        int sum = 0;
        final float removal = 0.75f;
        int half = (MID_SIZE) >>> 1;
        for (int x = 0; x < midVoxels.length; x++) {
            for (int y = 0; y < midVoxels[0].length; y++) {
                for (int z = 0; z < midVoxels[0][0].length; z++) {
//                    sum += (tempVoxels[x][y][z] = (byte) ((Float.floatToRawIntBits(noise.getNoise(x, y, z, frame)) >> 31) & 81)); // gray-green
//                    sum += (tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.875f) >> 31) & 81)); // gray-green
//                    sum += (tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.91f) >> 31) & 44)); // gray
//                    sum += (tempVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - 0.8f) >> 31) & 175)); // blue
//                    sum += (tempVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - removal) >> 31) & 68))); // orange
//                    sum += (tempVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.25f) >> 31) & 68))); // orange fbm
//                    sum += (tempVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame) - 0.91f) >> 31) & (int)(12 + 2f * noise2.getNoise(x, y, z, TrigTools.sin_(frame * 0x1p-6f), TrigTools.cos_(frame * 0x1p-6f)))))); // jungle greenery
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (x + y + z + frame & 63)); // rainbow
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame & 63) + 192); // bright rainbow, mixed
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame & 63)); // dull rainbow, mixed
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame & 63) + 16); // dull rainbow, mixed but no grayscale
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame) % 36 + (16 + 60 + 36 + 108)); // only brightest rainbow
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame) % 60 + (16)); // only dullest rainbow
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame) % 36 + (16 + 60)); // only dull rainbow
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) + frame) % 108 + (16 + 60 + 36)); // only bright rainbow
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & 175); // blue
//                    midVoxels[x][y][z] = (byte) ((~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & 68)); // orange

// new with palPix
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) - frame & 63) + 16); // brightest rainbow, changing light
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) - frame & 31) + 80); // dullest rainbow, changing light
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) - frame & 31) + 112); // dull rainbow, changing light
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) - frame & 31) + 144); // bright rainbow, changing light
//                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) - frame & 31) + 176); // dull rainbow, dark
                    midVoxels[x][y][z] = (byte) (~(Float.floatToRawIntBits(noise.getNoise(x, y, z, frame * 0.5f) - removal) >> 31) & (((abs(x - half) + abs(y - half) + abs(z - half))) - frame & 31) + 208); // dull rainbow, light

                }
            }
        }
//        System.out.println(sum);
        System.out.println();
//        Tools3D.simpleScale(tempVoxels, midVoxels);
//        Tools3D.simpleScale(midVoxels, voxels);
//        Tools3D.soakInPlace(midVoxels);
        voxels = midVoxels;
        if(renderer == null) {
            renderer = new BoxyRenderer(voxels.length, Stuff.STUFFS_YAM);
            renderer.palette(colors);
            renderer.saturation(0f);
        }
    }
}
