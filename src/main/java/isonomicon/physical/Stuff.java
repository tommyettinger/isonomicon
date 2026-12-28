package isonomicon.physical;

import com.github.tommyettinger.ds.IntIntMap;
import com.github.tommyettinger.ds.IntIntOrderedMap;
import com.github.tommyettinger.ds.IntObjectMap;
import com.github.yellowstonegames.core.WeightedTable;
import com.github.yellowstonegames.grid.LongPointHash;
import com.github.yellowstonegames.grid.Noise;
import isonomicon.visual.Yam4RGBPalette;

import java.util.BitSet;

/**
 * Created by Tommy Ettinger on 5/2/2020.
 */
public class Stuff {
    public static final Noise noise = new Noise(0x1337BEEF, 0.0125f, Noise.SIMPLEX_FRACTAL, 2);
    public final String name;
    /**
     * The Material's index in the static array of Materials (if positive); this also carries some semantic information.
     * If id is 192 or greater (as an unsigned byte, so the range of 192 to 255 inclusive), then this is an invisible
     * marker voxel, used for some purpose by non-rendering code.
     */
    public final byte id;

    /**
     * A storage for the probability weights for what this Material may change into over the course of an animation; the
     * actual Material IDs are stored in {@link #transitionIDs}. This is often not initialized explicitly, in which case
     * this will store a simple WeightedTable that always returns index 0 (matching the index of the only ID in
     * transitionIDs under the same circumstance, which is almost always this Material's ID).
     */
    public final WeightedTable transitions;
    /**
     * A storage for the Material IDs that this may change into at each frame of an animation. This is often not
     * initialized explicitly, in which case this will just store an array containing only this Material's ID.
     */
    public final byte[] transitionIDs;

    public final VoxMaterial material;

    /**
     * Determines which id of Stuff this looks like. This is mostly relevant for id numbers between 128 and 191, since
     * those usually don't have an assigned palette color and use the default unless they appear as a different Stuff.
     */
    public final int appearsAs;
    
    public Stuff(String name, int id, String traits, int... transitions){
        this(name, id, "Diffuse", traits, transitions);
    }
    public Stuff(String name, int id, String type, String traits, int... transitions){
        this(name, id, id, type, traits, transitions);
    }
    public Stuff(String name, int id, int appearsAs, String traits, int... transitions) {
        this(name, id, appearsAs, "Diffuse", traits, transitions);
    }
    public Stuff(String name, int id, int appearsAs, String type, String traits, int... transitions){
        this.name = name;
        this.id = (byte)id;
        this.material = new VoxMaterial(type, traits);
//        this.material.traits.putIfAbsent(VoxMaterial.MaterialTrait._damage.ordinal(), id);
        this.appearsAs = appearsAs;
        if(transitions != null && transitions.length >= 2){
            float[] weights = new float[transitions.length >>> 1];
            transitionIDs = new byte[weights.length];
            for (int i = 0, t = 0; i < weights.length; i++) {
                transitionIDs[i] = (byte)transitions[t++];
                weights[i] = transitions[t++];
            }
            this.transitions = new WeightedTable(weights);
        }
        else {
            this.transitionIDs = new byte[]{this.id};
            this.transitions = new WeightedTable();
        }
    }
    
    public static final Stuff[] STUFFS = new Stuff[]{
            new Stuff("transparent", 0, "Glass", "Transparency 1.0"),
            new Stuff("dull metal", 1, "Metal", "Reflection 0.2, Roughness 0.2"),
            new Stuff("char", 2, "Reflection 0.0"),
            new Stuff("wet dirt", 3, "Reflection 0.05 Roughness 0.1"),
            new Stuff("dry dirt", 4, "Reflection 0.0 Roughness 0.85 Dapple -0.05"),
            new Stuff("natural stone", 5, "Reflection 0.15 Roughness 0.7"),
            new Stuff("cut stone", 6, "Reflection 0.3 Roughness 0.45"),
            new Stuff("polished metal", 7, "Metal", "Reflection 0.8 Roughness 0.2", 101, 1, 7, 16),
            new Stuff("cloud", 8, "Cloud", "Roughness 0.9 Reflection 0.25 Missing 0.06"),
            new Stuff("downy feather", 9, "Roughness 0.95 Reflection 0.15"),
            new Stuff("bone", 10, "Roughness 0.4 Reflection 0.4"),
            new Stuff("blood", 11, "Roughness 0.04 Reflection 0.6"),
            new Stuff("guts", 12, "Roughness 0.4 Reflection 0.2"),
            new Stuff("meat", 13, "Roughness 0.5 Reflection 0.1"),
            new Stuff("brick", 14, "Roughness 0.8 Reflection 0.02"),
            new Stuff("base hair", 15, "Roughness 0.4 Reflection 0.3"),
            new Stuff("accented hair", 16, "Roughness 0.3 Reflection 0.6"),
            new Stuff("base fur", 17, "Roughness 0.5 Reflection 0.45"),
            new Stuff("polished wood", 18, "Roughness 0.3 Reflection 0.7 Dapple -0.2"),
            new Stuff("flush skin", 19, "Roughness 0.4 Reflection 0.08"),
            new Stuff("ripe fruit", 20, "Roughness 0.2 Reflection 0.55"),
            new Stuff("base skin", 21, "Roughness 0.4 Reflection 0.08"),
            new Stuff("rough wood", 22, "Roughness 0.7 Reflection 0.04 Dapple 0.1 Vary -0.05"),
            new Stuff("base cloth", 23, "Roughness 0.6 Reflection 0.04"),
            new Stuff("ceramic", 24, "Roughness 0.2 Reflection 0.45"),
            new Stuff("dull feathers", 25, "Roughness 0.9 Reflection 0.02"),
            new Stuff("unripe fruit", 26, "Roughness 0.6 Reflection 0.3"),
            new Stuff("base scales", 27, "Roughness 0.05 Reflection 0.55"),
            new Stuff("accented scales", 28, "Roughness 0.05 Reflection 0.65"),
            new Stuff("mold", 29, "Roughness 0.85 Reflection 0.01"),
            new Stuff("mud", 30, "Roughness 0.7 Reflection 0.1"),
            new Stuff("acid", 31, "Roughness 0.2 Reflection 0.4 Missing 0.15"),
            new Stuff("vibrant leaf", 32, "Roughness 0.1 Reflection 0.85 Dapple -0.3"),
            new Stuff("moss", 33, "Roughness 0.9 Reflection 0.03"),
            new Stuff("fine scales", 34, "Roughness 0.15 Reflection 0.4"),
            new Stuff("old leaf", 35, "Roughness 0.2 Reflection 0.25 Vary -0.3"),
            new Stuff("gas", 36, "Roughness 0.25 Reflection 0.0 Flow 0.4 Rise 0.1"),
            new Stuff("dull protection", 37, "Roughness 0.55 Reflection 0.4"),
            new Stuff("accented protection", 38, "Roughness 0.45 Reflection 0.6"),
            new Stuff("slow water", 39, "Roughness 0.1 Reflection 0.8 Missing 0.05"),
            new Stuff("shining marks", 40, "Roughness 0.25 Reflection 0.9"),
            new Stuff("ice", 41, "Roughness 0.05 Reflection 0.95"),
            new Stuff("accented marks", 42, "Roughness 0.45 Reflection 0.8"),
            new Stuff("fast water", 43, "Roughness 0.2 Reflection 0.75 Missing 0.15 Flow 0.7"),
            new Stuff("base marks", 44, "Roughness 0.5 Reflection 0.65"),
            new Stuff("base protection", 45, "Roughness 0.5 Reflection 0.55"),
            new Stuff("less obscured", 46, "Roughness 0.4 Reflection 0.0"),
            new Stuff("faded paint", 47, "Roughness 0.55 Reflection 0.3"),
            new Stuff("bold paint", 48, "Roughness 0.4 Reflection 0.55"),
            new Stuff("deep water", 49, "Roughness 0.3 Reflection 0.5 Flow 0.1"),
            new Stuff("more obscured", 50, "Roughness 0.2 Reflection 0.0"),
            new Stuff("eerie matter", 51, "Roughness 0.55 Reflection 0.4 Missing 0.15 Emission 0.05 Flow 0.1"),
            new Stuff("eerie slime", 52, "Roughness 0.2 Reflection 0.7 Missing 0.25 Emission 0.2 Flow 0.35"),
            new Stuff("eerie device", 53, "Roughness 0.1 Reflection 0.6 Emission 0.35"),
            new Stuff("phantasm", 54, "Roughness 0.85 Reflection 0.2 Missing 0.4 Emission 0.1 Rise 0.2"),
            new Stuff("tentacle", 55, "Roughness 0.45 Reflection 0.6 Flow 0.1"),
            new Stuff("drink", 56, "Roughness 0.3 Reflection 0.5"),
            new Stuff("magic cloth", 57, "Roughness 0.65 Reflection 0.7 Emission 0.25"),
            new Stuff("magic crystal", 58, "Roughness 0.05 Reflection 0.85 Emission 0.35", 58, 7, 73, 1),
            new Stuff("magic mark", 59, "Roughness 0.25 Reflection 0.65 Emission 0.3"),
            new Stuff("accented feather", 60, "Roughness 0.7 Reflection 0.4"),
            new Stuff("decorated cloth", 61, "Roughness 0.6 Reflection 0.4"),
            new Stuff("attachment", 62, "Roughness 0.4 Reflection 0.3"),
            new Stuff("beak or claw", 63, "Roughness 0.6 Reflection 0.45"),

            new Stuff("dark glass", 64, "Transparency 0.3 Roughness 0.0 Reflection 0.4"),
            new Stuff("dark eye", 65, "Roughness 0.0 Reflection 0.0"),
            new Stuff("smoke", 66, "Roughness 0.5 Reflection 0.0 Missing 0.1 Rise 0.4", 0, 2, 66, 7),
            new Stuff("shadow", 67, "Roughness 0.0 Reflection 0.0"),
            new Stuff("fly", 68, "Roughness 0.2 Reflection 0.0 Missing 0.5", 82, 10),
            new Stuff("gray glass", 69, "Transparency 0.5 Roughness 0.0 Reflection 0.65"),
            new Stuff("dead eye", 70, "Roughness 0.5 Reflection 0.0"),
            new Stuff("steam", 71, "Transparency 0.5 Roughness 0.3 Missing 0.2 Flow 0.3 Rise 0.7", 0, 3, 71, 5),
            new Stuff("light eye", 72, "Roughness 1.0 Reflection 1.0"),
            new Stuff("crystal sparkle", 73, "Roughness 0.0 Reflection 0.95 Emission 0.75", 73, 1, 58, 5),
            new Stuff("pure light", 74, "Roughness 1.0 Reflection 1.0 Emission 1.0"),
            new Stuff("evil eye", 75, "Roughness 0.75 Reflection 0.5 Emission 0.15"),
            new Stuff("curse fading", 76, "Roughness 0.25 Reflection 0.0 Emission 0.25 Rise 0.3 Missing 0.4", 0, 3, 76, 8),
            new Stuff("red glass", 77, "Transparency 0.5 Roughness 0.0 Reflection 0.65"),
            new Stuff("curse active", 78, "Roughness 0.35 Reflection 0.0 Emission 0.6 Rise -0.4 Missing 0.1", 78, 7, 76, 4),
            new Stuff("orange glass", 79, "Transparency 0.5 Roughness 0.0 Reflection 0.65"),
            new Stuff("flying fur", 80, "Roughness 0.4 Reflection 0.1 Missing 0.2", 80, 4, 0, 1),
            new Stuff("ember", 81, "Roughness 0.0 Reflection 0.2 Emission 0.45 Missing 0.3 Rise 0.3 Flow 0.1", 81, 8, 126, 7, 66, 1),
            new Stuff("fly spawner", 82, "Transparency 1.0", 82, 15, 68, 1),
            new Stuff("flying feathers", 83, "Roughness 0.8 Reflection 0.05 Missing 0.15", 83, 7, 0, 1),
            new Stuff("hot fire", 84, "Roughness 0.0 Reflection 0.1 Emission 0.6 Missing 0.15 Flow 0.1", 84, 11, 87, 8, 66, 3, 81, 2),
            new Stuff("shredded cloth", 85, "Roughness 0.7 Reflection 0.05 Missing 0.1", 85, 9, 0, 1),
            new Stuff("wax", 86, "Roughness 1.0 Reflection 0.1"),
            new Stuff("bright fire", 87, "Roughness 0.0 Reflection 0.0 Emission 0.8 Missing 0.1 Flow 0.15", 84, 7, 87, 8, 81, 3),
            new Stuff("yellow glass", 88, "Transparency 0.5 Roughness 0.0 Reflection 0.65"),
            new Stuff("brown glass", 89, "Transparency 0.35 Roughness 0.0 Reflection 0.65"),
            new Stuff("miasma spawner", 90, "Transparency 1.0", 90, 7, 93, 1),
            new Stuff("radioactive glow", 91, "Roughness 0.0 Reflection 0.0 Emission 0.6 Flow 0.3"),
            new Stuff("green glass", 92, "Transparency 0.5 Roughness 0.0 Reflection 0.65"),
            new Stuff("miasma", 93, "Roughness 0.3 Reflection 0.0 Flow 0.5 Rise -0.1 Missing 0.05", 90, 2, 93, 5),
            new Stuff("wood shrapnel", 94, "Roughness 0.9 Reflection 0.05 Missing 0.05", 94, 8, 0, 1),
            new Stuff("vigor active", 95, "Roughness 0.0 Reflection 0.0 Emission 0.4", 95, 9, 97, 4, 0, 1),
            new Stuff("vigor spawner", 96, "Transparency 1.0", 95, 1, 96, 6),
            new Stuff("vigor fading", 97, "Roughness 0.0 Reflection 0.0 Emission 0.2 Missing 0.3", 0, 4, 97, 7, 95, 1),
            new Stuff("confirm particle", 98, "Roughness 0.0 Reflection 0.0 Emission 0.7 Rise 0.9", 98, 1, 99, 1, 0, 1),
            new Stuff("confirm spawner", 99, "Transparency 1.0", 98, 1, 99, 4),
            new Stuff("chaos spawner", 100, "Transparency 1.0", 78, 1, 94, 1, 118, 1, 100, 5),
            new Stuff("metal glint", 101, "Roughness 0.2 Reflection 1.0 Emission 0.5", 101, 1, 7, 14),
            new Stuff("darkened water", 102, "Roughness 0.0 Reflection 0.0 Flow 0.1"),
            new Stuff("chill spawner", 103, "Transparency 1.0", 104, 2, 103, 5),
            new Stuff("chill", 104, "Roughness 0.8 Reflection 0.0 Missing 0.2 Transparency 0.5 Rise -0.1", 104, 3, 103, 2),
            new Stuff("clear glass", 105, "Transparency 0.25 Roughness 0.0 Reflection 0.65"),
            new Stuff("splash ascent", 106, "Roughness 0.6 Reflection 0.6 Flow 0.4 Rise 0.1", 106, 2, 107, 6, 109, 1),
            new Stuff("splash apex", 107, "Roughness 0.7 Reflection 0.95 Flow 0.6", 107, 2, 108, 6, 106, 1),
            new Stuff("splash descent", 108, "Roughness 0.5 Reflection 0.5 Flow 0.5 Rise -0.1", 108, 2, 109, 6, 107, 1),
            new Stuff("splash nadir", 109, "Roughness 0.4 Reflection 0.3 Flow 0.7", 109, 2, 106, 6, 108, 1),
            new Stuff("mote spawner", 110, "Transparency 1.0", 112, 1, 123, 1, 110, 9),
            new Stuff("blue glass", 111, "Transparency 0.5 Roughness 0.0 Reflection 0.65"),
            new Stuff("subtle mote", 112, "Emission 0.2 Roughness 0.0 Reflection 0.0 Transparency 0.9", 112, 5, 110, 3),
            new Stuff("dread spawner", 113, "Transparency 1.0", 114, 1, 113, 11),
            new Stuff("dread", 114, "Emission -0.4 Roughness 0.0 Reflection 0.0 Transparency 0.7 Missing 0.1", 114, 4, 113, 3),
            new Stuff("unknown energy", 115, "Emission 0.4 Roughness 0.3 Reflection 0.0 Flow 0.7 Missing 0.4", 115, 5, 117, 1, 0, 1),
            new Stuff("purple glass", 116, "Transparency 0.5 Roughness 0.0 Reflection 0.65"),
            new Stuff("spark spawner", 117, "Transparency 1.0", 118, 1, 117, 14),
            new Stuff("spark", 118, "Emission 0.6 Roughness 0.4 Reflection 0.0 Missing 0.6", 118, 2, 117, 3),
            new Stuff("sludge bubble", 119, "Roughness 0.6 Reflection 0.2", 120, 1),
            new Stuff("sludge", 120, "Roughness 0.6 Reflection 0.2 Flow 0.15", 120, 6, 119, 1),
            new Stuff("deny spawner", 121, "Transparency 1.0", 125, 1, 121, 4),
            new Stuff("love spawner", 122, "Transparency 1.0", 124, 1, 122, 5),
            new Stuff("powerful mote", 123, "Emission 0.6 Roughness 0.0 Reflection 0.0 Transparency 0.8", 123, 5, 110, 3),
            new Stuff("love", 124, "Emission 0.1 Roughness 0.5 Reflection 0.4 Rise 0.3", 124, 2, 122, 1),
            new Stuff("deny particle", 125, "Emission -0.15 Roughness 0.3 Reflection 0.2 Rise -0.4", 125, 1, 121, 1, 0, 1),
            new Stuff("ember spawner", 126, "Transparency 1.0", 81, 1, 126, 9),
            new Stuff("violent flash", 127, "Emission 0.9 Roughness 0.0 Reflection 0.0 Missing 0.2", 127, 1, 0, 5),
    };

    /**
     * Uses the Betts-64 palette instead of Manos-64 for the default colors. This is meant to be a rework of the
     * original STUFFS, with things that don't generally appear on one model merged (fur and feathers), and some things
     * that didn't have enough variety expanded (earth/dirt/mud/rock/sand, metal, and plant materials).
     */
    public static final Stuff[] STUFFS_B = new Stuff[]{
            new Stuff("transparent", 0, "Glass", "Transparency 1.0"),
            new Stuff("glossy leather", 1, "Reflection 0.7, Roughness 0.05"), /*black*/
            new Stuff("matte leather", 2, "Reflection 0.05 Roughness 0.6"),
            new Stuff("rusted metal", 3, "Metal", "Reflection 0.04 Roughness 0.4 Vary -0.4"),
            new Stuff("dull metal", 4, "Metal", "Reflection 0.15 Roughness 0.8 Damage 3"),
            new Stuff("scratched metal", 5, "Metal", "Reflection 0.5 Roughness 0.65"),
            new Stuff("polished metal", 6, "Metal", "Reflection 0.8 Roughness 0.2 Damage 5"),
            new Stuff("snow", 7, "Roughness 0.9 Reflection 0.4"), /*white*/
            new Stuff("sickly leaf", 8, "Roughness 0.2 Reflection 0.25 Vary -0.35"), /*light lime*/
            new Stuff("unripe fruit or bud", 9, "Roughness 0.6 Reflection 0.3 Dapple -0.1"),
            new Stuff("acid", 10, "Roughness 0.5 Reflection 0.7 Flow 0.6"),
            new Stuff("mold", 11, "Roughness 0.9 Reflection 0.0 Vary -0.5"), /*dark lime*/
            new Stuff("moss", 12, "Roughness 0.9 Reflection 0.03"), /*dark green*/
            new Stuff("cactus plant", 13, "Roughness 0.4 Reflection 0.2"),
            new Stuff("matte leaf", 14, "Roughness 0.4 Reflection 0.05 Dapple -0.35"),
            new Stuff("glossy leaf", 15, "Roughness 0.1 Reflection 0.85 Dapple -0.1"),
            new Stuff("succulent plant", 16, "Roughness 0.8 Reflection 0.04"),
            new Stuff("gas", 17, "Roughness 0.65 Reflection 0.0 Flow 0.4 Rise 0.1 Disperse 0.1"), /*light green*/
            new Stuff("fine scales", 18, "Roughness 0.15 Reflection 0.4"), /*light cyan*/
            new Stuff("base scales", 19, "Roughness 0.05 Reflection 0.55"),
            new Stuff("accented scales", 20, "Roughness 0.05 Reflection 0.65"), /*dark cyan*/
            new Stuff("deep water", 21, "Roughness 0.3 Reflection 0.5"), /*dark azure*/
            new Stuff("slow water", 22, "Roughness 0.1 Reflection 0.8 Flow 0.1"),
            new Stuff("fast water", 23, "Roughness 0.2 Reflection 0.75 Flow 0.7"),
            new Stuff("wet stone", 24, "Roughness 0.5 Reflection 0.2"),
            new Stuff("ice", 25, "Roughness 0.05 Reflection 0.95", 25, 8, 82, 1), /*light azure*/
            new Stuff("shining mark", 26, "Roughness 0.25 Reflection 0.9"), /*light blue*/
            new Stuff("accented mark", 27, "Roughness 0.4 Reflection 0.5"),
            new Stuff("bold mark", 28, "Roughness 0.4 Reflection 0.5"),
            new Stuff("deep mark", 29, "Roughness 0.4 Reflection 0.5"), /*dark blue*/
            new Stuff("coal", 30, "Roughness 0.1 Reflection 0.0"), /*dark violet*/
            new Stuff("ore", 31, "Roughness 0.7 Reflection 0.1 Vary -0.3 Dapple 0.1"),
            new Stuff("raw stone", 32, "Roughness 0.55 Reflection 0.15 Vary -0.1"),
            new Stuff("worked stone", 33, "Roughness 0.25 Reflection 0.2"),
            new Stuff("chipped stone", 34, "Roughness 0.8 Reflection 0.05"), /*light violet*/
            new Stuff("magic crystal", 35, "Roughness 0.05 Reflection 0.85 Emission 0.35 Damage 153", 35, 7, 98, 1), /*light purple*/
            new Stuff("ectoplasm", 36, "Roughness 0.2 Reflection 0.4 Flow 0.7 Emission 0.1"),
            new Stuff("tentacle", 37, "Roughness 0.5 Reflection 0.02 Dapple 0.2 Damage 37"),
            new Stuff("apparition", 38, "Roughness 0.6 Reflection 0.0 Flow 0.1 Emission -0.2"), /*dark purple*/
            new Stuff("drink", 39, "Roughness 0.3 Reflection 0.5"), /*burgundy*/
            new Stuff("marked cloth", 40, "Roughness 0.1 Reflection 0.04"), /*medium magenta*/
            new Stuff("base cloth", 41, "Roughness 0.25 Reflection 0.06"),
            new Stuff("highlight cloth", 42, "Roughness 0.15 Reflection 0.1"),
            new Stuff("shiny cloth", 43, "Roughness 0.4 Reflection 0.75"), /*light pink*/
            new Stuff("sand", 44, "Roughness 0.7 Reflection 0.0"), /*light tan*/
            new Stuff("rubble", 45, "Roughness 0.55 Reflection 0.0 Dapple -0.4 Vary -0.3"),
            new Stuff("dry dirt", 46, "Roughness 0.85 Reflection 0.0 Dapple -0.05"),
            new Stuff("wet dirt or mud", 47, "Roughness 0.1 Reflection 0.05"), /*dark tan*/
            new Stuff("marked fluff", 48, "Roughness 0.6 Reflection 0.15 Dapple -0.16"), /*dark orange*/
            new Stuff("base fluff", 49, "Roughness 0.5 Reflection 0.4"),
            new Stuff("highlight fluff", 50, "Roughness 0.4 Reflection 0.75"), /*hot orange*/
            new Stuff("scar", 51, "Roughness 0.7 Reflection 0.05 Damage 51 Priority 1"), /*light skin*/
            new Stuff("base skin", 52, "Roughness 0.6 Reflection 0.2 Damage 52"),
            new Stuff("nose", 53, "Roughness 0.6 Reflection 0.3 Damage 53"),
            new Stuff("freckle", 54, "Roughness 0.6 Reflection 0.2 Vary -0.1 Damage 54 Priority 1"),
            new Stuff("ears", 55, "Roughness 0.5 Reflection 0.1 Damage 55 Priority 1"),
            new Stuff("overripe fruit or rot", 56, "Roughness 0.2 Reflection 0.02 Dapple -0.15 Vary -0.1"), /*dark skin*/
            new Stuff("lips blood gore", 57, "Roughness 0.04 Reflection 0.4 Priority 2 Damage 57"), /*gore*/
            new Stuff("knotted wood", 58, "Roughness 0.5 Reflection 0.1 Dapple -0.1"), /*dark brown*/
            new Stuff("old wood", 59, "Roughness 0.6 Reflection 0.0 Dapple -0.25 Vary -0.35"),
            new Stuff("fresh wood", 60, "Roughness 0.4 Reflection 0.0 Dapple -0.15 Vary -0.1"), /*medium brown*/
            new Stuff("gold", 61, "Roughness 0.5 Reflection 0.85 Rate 0.5", 126, 1, 61, 12), /*dark yellow*/
            new Stuff("ripe fruit or flower", 62, "Roughness 0.2 Reflection 0.55 Dapple -0.2"),
            new Stuff("bone beak claw", 63, "Roughness 0.4 Reflection 0.4"), /*light yellow*/

            new Stuff("dark glass", 64, "Transparency 0.3 Roughness 0.0 Reflection 0.4 Damage 153"),
            new Stuff("dark eye", 65, "Roughness 0.0 Reflection 0.1 Damage 65 Priority 10"), /*black*/
            new Stuff("shadow", 66, "Roughness 0.0 Reflection 0.0 Emission -0.05"),
            new Stuff("smoke", 67, "Roughness 0.5 Reflection 0.0 Missing 0.05 Rise 0.4 Dapple -0.15 Disperse 0.3 Emission -0.04", 0, 2, 67, 7),
            new Stuff("gray glass", 68, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 153"),
            new Stuff("dead eye", 69, "Roughness 0.5 Reflection 0.0 Priority 10 Damage 69"),
            new Stuff("steam", 70, "Transparency 0.5 Roughness 0.3 Missing 0.2 Flow 0.3 Rise 0.7 Disperse 0.1", 0, 3, 70, 5),
            new Stuff("light eye", 71, "Roughness 0.7 Reflection 0.7 Damage 71 Priority 50"), /*white*/
            new Stuff("radioactive glow", 72, "Roughness 0.0 Reflection 0.0 Emission 0.6 Transparency 1.0"), /*light lime*/
            new Stuff("miasma", 73, "Roughness 0.3 Reflection 0.0 Flow 0.5 Rise -0.1 Missing 0.05 Disperse 0.05", 75, 2, 73, 5),
            new Stuff("rustling leaf", 74, "Roughness 0.4 Reflection 0.05 Dapple -0.35 Missing 0.2 Disperse -0.05"),
            new Stuff("miasma spawner", 75, "Transparency 1.0", 75, 7, 73, 1), /*dark lime*/
            new Stuff("strobe off", 76, "Roughness 0.03 Reflection 0.5 Rate 0.5", 80, 1), /*dark green*/
            new Stuff("vigor spawner", 77, "Transparency 1.0", 79, 1, 77, 4),
            new Stuff("green glass", 78, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 153"),
            new Stuff("vigor particle", 79, "Roughness 0.0 Reflection 0.0 Emission 0.45 Rise 0.9 Disperse 0.5", 79, 1, 77, 1, 0, 1),
            new Stuff("strobe on", 80, "Roughness 0.03 Reflection 0.05 Emission 0.75 Rate 0.5", 76, 1),
            new Stuff("constant light", 81, "Roughness 0.0 Reflection 0.0 Emission 0.8 Damage 153"), /*light green*/
            new Stuff("ice glint", 82, "Roughness 0.4 Reflection 0.95 Emission 0.4", 82, 1, 25, 20), /*light cyan*/
            new Stuff("chill particle", 83, "Roughness 0.8 Reflection 0.0 Missing 0.2 Transparency 0.5 Rise -0.1", 83, 7, 84, 1),
            new Stuff("chill spawner", 84, "Transparency 1.0", 84, 5, 83, 2), /*dark cyan*/
            new Stuff("splash lowest", 85, "Roughness 0.4 Reflection 0.3 Flow 0.7", 85, 3, 86, 5), /*dark azure*/
            new Stuff("splash rise", 86, "Roughness 0.6 Reflection 0.6 Flow 0.4 Rise 0.1", 86, 2, 87, 6, 85, 1),
            new Stuff("splash highest", 87, "Roughness 0.7 Reflection 0.95 Flow 0.6", 87, 2, 88, 6, 86, 1),
            new Stuff("splash curl", 88, "Roughness 0.5 Reflection 0.5 Flow 0.5 Rise -0.1", 88, 2, 85, 6, 87, 1),
            new Stuff("metal glint", 89, "Roughness 0.2 Reflection 1.0 Emission 0.5", 89, 1, 146, 14), /*light azure*/
            new Stuff("blue glass", 90, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 153"), /*light blue*/
            new Stuff("speech particle", 91, "Roughness 0.0 Reflection 0.0 Flow 0.2 Rise 0.6 Missing 0.08", 91, 1, 92, 1),
            new Stuff("speech spawner", 92, "Transparency 1.0", 92, 3, 91, 4),
            new Stuff("dread spawner", 93, "Transparency 1.0", 94, 1, 93, 11), /*dark blue*/
            new Stuff("dread particle", 94, "Emission -0.4 Roughness 0.0 Reflection 0.0 Swirl 0.45"), /*dark violet*/
            new Stuff("stored energy", 95, "Emission 0.4 Roughness 0.3 Reflection 0.0 Flow 0.7 Missing 0.8", 95, 5, 96, 1, 0, 1),
            new Stuff("shock spawner", 96, "Transparency 1.0", 97, 1, 96, 14),
            new Stuff("shock particle", 97, "Emission 0.6 Roughness 0.4 Reflection 0.0 Missing 0.6", 97, 2, 96, 3),
            new Stuff("crystal glint", 98, "Roughness 0.1 Reflection 1.0 Emission 0.65", 98, 1, 35, 8), /*light violet*/
            new Stuff("sludge bubble", 99, "Roughness 0.6 Reflection 0.2 Vary -0.3 Dapple 0.15", 101, 1), /*light purple*/
            new Stuff("purple glass", 100, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 153"),
            new Stuff("toxic sludge", 101, "Roughness 0.6 Reflection 0.2 Flow 0.15 Vary -0.3 Dapple 0.15", 101, 6, 99, 1),
            new Stuff("void", 102, "Roughness 0.0 Reflection 0.0 Emission -0.9 Transparency 1.0"), /*dark purple*/
            new Stuff("evil eye", 103, "Roughness 0.75 Reflection 0.5 Emission 0.15 Damage 103 Priority 50"), /*burgundy*/
            new Stuff("red glass", 104, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 153"), /*medium magenta*/
            new Stuff("love spawner", 105, "Transparency 1.0", 106, 1, 105, 5),
            new Stuff("love particle", 106, "Emission 0.1 Roughness 0.5 Reflection 0.4 Rise 0.3", 106, 2, 105, 1),
            new Stuff("flower petals", 107, "Roughness 0.4 Reflection 0.0 Rise -0.1 Disperse -0.3", 107, 2, 108, 6, 106, 1), /*light pink*/
            new Stuff("clear glass", 108, "Transparency 0.25 Roughness 0.0 Reflection 0.65 Damage 153"), /*light tan*/
            new Stuff("sand particle", 109, "Roughness 0.6 Reflection 0.05 Flow 0.2 Rise 0.1 Disperse -0.05", 109, 3, 110, 1),
            new Stuff("sand spawner", 110, "Transparency 1.0", 109, 1, 110, 5),
            new Stuff("dirt splatter", 111, "Roughness 0.4 Reflection 0.0 Rise -0.1"), /*dark tan*/
            new Stuff("lava", 112, "Emission 0.2 Roughness 0.6 Reflection 0.0 Flow 0.05 Dapple -0.5"), /*dark orange*/
            new Stuff("ember", 113, "Roughness 0.0 Reflection 0.2 Emission 0.45 Missing 0.3 Rise 0.3 Dapple 0.3 Disperse -0.1", 113, 8, 119, 7, 67, 1),
            new Stuff("hot fire", 114, "Roughness 0.0 Reflection 0.0 Emission 0.6 Missing 0.15 Dapple 0.15 Flow 0.18 Rise 0.06", 114, 11, 115, 8, 67, 3, 113, 2), /*hot orange*/
            new Stuff("bright fire", 115, "Roughness 0.0 Reflection 0.0 Emission 0.8 Missing 0.1 Flow 0.15 Rise 0.08", 114, 7, 115, 8, 113, 3), /*light skin*/
            new Stuff("orange glass", 116, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 153"),
            new Stuff("fluff pieces", 117, "Roughness 0.8 Reflection 0.05 Missing 0.15 Disperse -0.2", 117, 7, 0, 1),
            new Stuff("flailing limbs", 118, "Roughness 0.6 Reflection 0.2 Missing 0.3"),
            new Stuff("ember spawner", 119, "Transparency 1.0", 113, 1, 119, 9),
            new Stuff("brown glass", 120, "Transparency 0.35 Roughness 0.0 Reflection 0.65 Damage 153"), /*dark skin*/
            new Stuff("gore splatter", 121, "Roughness 0.45 Reflection 0.15 Rise -0.1 Disperse -0.3"), /*gore*/
            new Stuff("wood pieces", 122, "Roughness 0.6 Reflection 0.0 Dapple -0.25 Vary -0.35 Missing 0.5 Rise -0.2 Disperse -0.4", 0, 1, 122, 3), /*dark brown*/
            new Stuff("stone pieces", 123, "Roughness 0.8 Reflection 0.05 Missing 0.45 Rise -0.25 Disperse -0.2", 0, 2, 123, 7),
            new Stuff("cloth pieces", 124, "Roughness 0.25 Reflection 0.06 Missing 0.4 Rise -0.05 Disperse -0.6", 0, 2, 124, 5), /*medium brown*/
            new Stuff("yellow glass", 125, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 153"), /*dark yellow*/
            new Stuff("gold glint", 126, "Roughness 0.2 Reflection 1.0 Emission 0.2 Rate 0.5", 126, 1, 61, 20),
            new Stuff("fiery spark", 127, "Emission 0.9 Roughness 0.4 Reflection 0.0 Missing 0.6", 127, 2, 0, 3), /*light yellow*/

            new Stuff("vanishing shadow", 128, 66, "Emission -0.5 Transparency 1.0", 0, 1),
            new Stuff("matte leather swap 0", 129, 2, "Reflection 0.05 Roughness 0.6 Frame 0.0"), /*black*/
            new Stuff("matte leather swap 1", 130, 2, "Reflection 0.05 Roughness 0.6 Frame 1.0"),
            new Stuff("dull metal swap 0", 131, 4, "Metal", "Reflection 0.15 Roughness 0.8 Frame 0.0"),
            new Stuff("dull metal swap 1", 132, 4, "Metal", "Reflection 0.15 Roughness 0.8 Frame 1.0"),
            new Stuff("scratched metal swap 0", 133, 5, "Metal", "Reflection 0.5 Roughness 0.65 Frame 0.0"),
            new Stuff("scratched metal swap 1", 134, 5, "Metal", "Reflection 0.5 Roughness 0.65 Frame 1.0"),
            new Stuff("vanishing flash", 135, "Emission 0.8 Transparency 1.0", 0, 1), /*white*/
            new Stuff("radiation pulse 0", 136, 72, "Roughness 0.0 Reflection 0.0 Emission 0.2 Transparency 0.9", 137, 1), /*light lime*/
            new Stuff("radiation pulse 1", 137, 72, "Roughness 0.0 Reflection 0.0 Emission 0.4 Transparency 0.9", 138, 1),
            new Stuff("radiation pulse 2", 138, 72, "Roughness 0.0 Reflection 0.0 Emission 0.6 Transparency 0.9", 139, 1),
            new Stuff("radiation pulse 3", 139, 72, "Roughness 0.0 Reflection 0.0 Emission 0.4 Transparency 0.9", 136, 1), /*dark lime*/
            new Stuff("flickering light off", 140, 76, "Roughness 0.03 Reflection 0.5 Damage 153", 140, 14, 141, 1), /*dark green*/
            new Stuff("flickering light on", 141, 81, "Roughness 0.0 Reflection 0.0 Emission 0.5 Damage 153", 141, 11, 140, 1),
            new Stuff("cycling light 0", 142, 81, "Roughness 0.03 Reflection 0.5 Damage 153", 143, 1),
            new Stuff("cycling light 1", 143, 76, "Roughness 0.03 Reflection 0.5 Damage 153", 144, 1),
            new Stuff("cycling light 2", 144, 76, "Roughness 0.03 Reflection 0.5 Damage 153", 145, 1),
            new Stuff("cycling light 3", 145, 76, "Roughness 0.03 Reflection 0.5 Damage 153", 142, 1),/*light green*/
            new Stuff("gleaming metal", 146, 6, "Metal", "Reflection 0.9 Roughness 0.15", 89, 1, 146, 16),/*light cyan*/
            new Stuff("unused 147", 147, "Transparency 1.0"),
            new Stuff("unused 148", 148, "Transparency 1.0"), /*dark cyan*/
            new Stuff("unused 149", 149, "Transparency 1.0"), /*dark azure*/
            new Stuff("unused 150", 150, "Transparency 1.0"),
            new Stuff("unused 151", 151, "Transparency 1.0"),
            new Stuff("unused 152", 152, "Transparency 1.0"),
            new Stuff("broken glass", 153, 25, "Roughness 0.7 Reflection 0.45 Disperse -0.25"), /*light azure*/
            new Stuff("glowing mark 0", 154, 27, "Roughness 0.0 Reflection 0.0 Emission 0.1", 155, 1), /*light blue*/
            new Stuff("glowing mark 1", 155, 27, "Roughness 0.0 Reflection 0.0 Emission 0.2", 156, 1),
            new Stuff("glowing mark 2", 156, 27, "Roughness 0.0 Reflection 0.0 Emission 0.3", 157, 1),
            new Stuff("glowing mark 3", 157, 27, "Roughness 0.0 Reflection 0.0 Emission 0.2", 154, 1), /*dark blue*/
            new Stuff("unused 158", 158, "Transparency 1.0"), /*dark violet*/
            new Stuff("unused 159", 159, "Transparency 1.0"),
            new Stuff("unused 160", 160, "Transparency 1.0"),
            new Stuff("unused 161", 161, "Transparency 1.0"),
            new Stuff("unused 162", 162, "Transparency 1.0"), /*light violet*/
            new Stuff("terminal space 0", 163, 72, "Roughness 0.0 Reflection 0.0 Emission 0.3 Dapple 0.05", 164, 1), /*light purple*/
            new Stuff("terminal space 1", 164, 72, "Roughness 0.0 Reflection 0.0 Emission 0.1 Dapple 0.05", 165, 1),
            new Stuff("terminal space 2", 165, 76, "Roughness 0.0 Reflection 0.0", 166, 1),
            new Stuff("terminal space 3", 166, 76, "Roughness 0.0 Reflection 0.0", 163, 1), /*dark purple*/
            new Stuff("unused 167", 167, "Transparency 1.0"), /*burgundy*/
            new Stuff("unused 168", 168, "Transparency 1.0"), /*medium magenta*/
            new Stuff("unused 169", 169, "Transparency 1.0"),
            new Stuff("unused 170", 170, "Transparency 1.0"),
            new Stuff("unused 171", 171, "Transparency 1.0"), /*light pink*/
            new Stuff("glowing base 0", 172, 28, "Roughness 0.0 Reflection 0.0 Emission 0.2", 173, 1), /*light tan*/
            new Stuff("glowing base 1", 173, 28, "Roughness 0.0 Reflection 0.0 Emission 0.3", 174, 1),
            new Stuff("glowing base 2", 174, 28, "Roughness 0.0 Reflection 0.0 Emission 0.4", 175, 1),
            new Stuff("glowing base 3", 175, 28, "Roughness 0.0 Reflection 0.0 Emission 0.3", 172, 1), /*dark tan*/
            new Stuff("unused 176", 176, "Transparency 1.0"), /*dark orange*/
            new Stuff("unused 177", 177, "Transparency 1.0"),
            new Stuff("unused 178", 178, "Transparency 1.0"), /*hot orange*/
            new Stuff("unused 179", 179, "Transparency 1.0"), /*light skin*/
            new Stuff("unused 180", 180, "Transparency 1.0"),
            new Stuff("unused 181", 181, "Transparency 1.0"),
            new Stuff("unused 182", 182, "Transparency 1.0"),
            new Stuff("unused 183", 183, "Transparency 1.0"),
            new Stuff("unused 184", 184, "Transparency 1.0"), /*dark skin*/
            new Stuff("unused 185", 185, "Transparency 1.0"), /*gore*/
            new Stuff("unused 186", 186, "Transparency 1.0"), /*dark brown*/
            new Stuff("unused 187", 187, "Transparency 1.0"),
            new Stuff("unused 188", 188, "Transparency 1.0"), /*medium brown*/
            new Stuff("unused 189", 189, "Transparency 1.0"), /*dark yellow*/
            new Stuff("unused 190", 190, "Transparency 1.0"),
            new Stuff("unused 191", 191, "Transparency 1.0"), /*light yellow*/
            
            new Stuff("unused 192", 192, "Transparency 1.0"),
            new Stuff("head to neck", 193, "Transparency 1.0 Damage 193"),
            new Stuff("unused 194", 194, "Transparency 1.0"),
            new Stuff("unused 195", 195, "Transparency 1.0"),
            new Stuff("unused 196", 196, "Transparency 1.0"),
            new Stuff("unused 197", 197, "Transparency 1.0"),
            new Stuff("unused 198", 198, "Transparency 1.0"),
            new Stuff("unused 199", 199, "Transparency 1.0"),
            new Stuff("unused 200", 200, "Transparency 1.0"),
            new Stuff("primary weapon front", 201, "Transparency 1.0 Damage 201"),
            new Stuff("primary weapon rear", 202, "Transparency 1.0 Damage 202"),
            new Stuff("unused 203", 203, "Transparency 1.0"),
            new Stuff("unused 204", 204, "Transparency 1.0"),
            new Stuff("unused 205", 205, "Transparency 1.0"),
            new Stuff("unused 206", 206, "Transparency 1.0"),
            new Stuff("unused 207", 207, "Transparency 1.0"),
            new Stuff("unused 208", 208, "Transparency 1.0"),
            new Stuff("secondary weapon front", 209, "Transparency 1.0 Damage 209"),
            new Stuff("secondary weapon rear", 210, "Transparency 1.0 Damage 210"),
            new Stuff("unused 211", 211, "Transparency 1.0"),
            new Stuff("unused 212", 212, "Transparency 1.0"),
            new Stuff("unused 213", 213, "Transparency 1.0"),
            new Stuff("unused 214", 214, "Transparency 1.0"),
            new Stuff("unused 215", 215, "Transparency 1.0"),
            new Stuff("unused 216", 216, "Transparency 1.0"),
            new Stuff("unused 217", 217, "Transparency 1.0"),
            new Stuff("unused 218", 218, "Transparency 1.0"),
            new Stuff("unused 219", 219, "Transparency 1.0"),
            new Stuff("unused 220", 220, "Transparency 1.0"),
            new Stuff("unused 221", 221, "Transparency 1.0"),
            new Stuff("unused 222", 222, "Transparency 1.0"),
            new Stuff("unused 223", 223, "Transparency 1.0"),
            new Stuff("unused 224", 224, "Transparency 1.0"),
            new Stuff("unused 225", 225, "Transparency 1.0"),
            new Stuff("unused 226", 226, "Transparency 1.0"),
            new Stuff("unused 227", 227, "Transparency 1.0"),
            new Stuff("unused 228", 228, "Transparency 1.0"),
            new Stuff("unused 229", 229, "Transparency 1.0"),
            new Stuff("unused 230", 230, "Transparency 1.0"),
            new Stuff("unused 231", 231, "Transparency 1.0"),
            new Stuff("unused 232", 232, "Transparency 1.0"),
            new Stuff("unused 233", 233, "Transparency 1.0"),
            new Stuff("unused 234", 234, "Transparency 1.0"),
            new Stuff("unused 235", 235, "Transparency 1.0"),
            new Stuff("unused 236", 236, "Transparency 1.0"),
            new Stuff("unused 237", 237, "Transparency 1.0"),
            new Stuff("unused 238", 238, "Transparency 1.0"),
            new Stuff("unused 239", 239, "Transparency 1.0"),
            new Stuff("floor reserved", 240, 0, "Roughness 0.25 Reflection 0.0 Damage 240"),
            new Stuff("unused 241", 241, "Transparency 1.0"),
            new Stuff("unused 242", 242, "Transparency 1.0"),
            new Stuff("unused 243", 243, "Transparency 1.0"),
            new Stuff("unused 244", 244, "Transparency 1.0"),
            new Stuff("unused 245", 245, "Transparency 1.0"),
            new Stuff("unused 246", 246, "Transparency 1.0"),
            new Stuff("unused 247", 247, "Transparency 1.0"),
            new Stuff("unused 248", 248, "Transparency 1.0"),
            new Stuff("unused 249", 249, "Transparency 1.0"),
            new Stuff("unused 250", 250, "Transparency 1.0"),
            new Stuff("unused 251", 251, "Transparency 1.0"),
            new Stuff("unused 252", 252, "Transparency 1.0"),
            new Stuff("unused 253", 253, "Transparency 1.0"),
            new Stuff("unused 254", 254, "Transparency 1.0"),
            new Stuff("connector sentinel", 255, 0, "Transparency 1.0 Damage 255"),
    };

    /**
     * Major rework of {@link #STUFFS_B} to use the 255-color Yam4 palette as the default colors.
     * Goals here are to try to use indices to represent actual materials (with two paint colors where possible), to
     * remove materials that weren't used (love particle, speech spawner, etc.), and to try to use more reasonable
     * default colors for common materials, like cloth (which shouldn't be pink). Most temporary effects should be
     * magenta or purple, and they can make use of replacement colors as needed. The last 36 colors are all extremely
     * saturated and rather similar; they should be used for connectors and other invisible markers.
     */
    public static final Stuff[] STUFFS_C = new Stuff[]{
            new Stuff("transparent", 0, "Glass", "Transparency 1.0"),
            new Stuff("constant black", 1, "Damage 1"), /* bottom row; black*/
            new Stuff("shadow", 2, 9, "Roughness 0.0 Reflection 0.0 Emission -0.05"),
            new Stuff("tire rubber", 3, "Reflection 0.1 Roughness 0.8"),
            new Stuff("dark eye", 4, "Roughness 0.0 Reflection 0.1 Damage 4 Priority 10"),
            new Stuff("coal or asphalt", 5, "Roughness 0.1 Reflection 0.0 Dapple -0.07"),
            new Stuff("dark glass", 6, "Transparency 0.3 Roughness 0.0 Reflection 0.4 Damage 54"),
            new Stuff("dull metal", 7, "Metal", "Reflection 0.15 Roughness 0.8"),
            new Stuff("grim static", 8, "Reflection 0.0 Roughness 0.6 Dapple -1.0"),
            new Stuff("constant gray", 9, "Damage 9"), /* second row; gray*/
            new Stuff("scratched metal", 10, "Metal", "Reflection 0.5 Roughness 0.65"),
            new Stuff("dead eye", 11, "Roughness 0.5 Reflection 0.0 Priority 10 Damage 11"),
            new Stuff("gray glass", 12, "Transparency 0.5 Roughness 0.0 Reflection 0.65 Damage 54"),
            new Stuff("polished metal", 13, "Metal", "Reflection 0.8 Roughness 0.2 Damage 10"),
            new Stuff("gleaming metal", 14, "Metal", "Reflection 0.9 Roughness 0.05 Damage 10", 70, 1, 14, 16),
            new Stuff("constant white", 15, "Damage 15"),
            new Stuff("leather", 16, "Reflection 0.05 Roughness 0.6"), /*black red*/
            new Stuff("wet dirt or mud", 17, "Roughness 0.1 Reflection 0.05"), /*third row; lead red*/
            new Stuff("dry dirt", 18, "Roughness 0.85 Reflection 0.0 Dapple -0.05"),
            new Stuff("rubble", 19, "Roughness 0.55 Reflection 0.0 Dapple -0.4 Vary -0.3"),
            new Stuff("sand", 20, "Roughness 0.7 Reflection 0.0"),
            new Stuff("knotted wood", 21, "Roughness 0.5 Reflection 0.1 Dapple -0.1"), /*black brown*/
            new Stuff("polished wood", 22, "Roughness 0.5 Reflection 0.5 Dapple -0.1 Vary -0.15"),
            new Stuff("old wood", 23, "Roughness 0.6 Reflection 0.0 Dapple -0.25 Vary -0.35"),
            new Stuff("fresh wood", 24, "Roughness 0.4 Reflection 0.0 Dapple -0.15 Vary -0.1"),
            new Stuff("light eye", 25, "Roughness 1.0 Reflection 1.0 Damage 25 Priority 50"), /*fourth row; whitish brown*/
            new Stuff("dirty cloth", 26, "Roughness 0.06 Reflection 0.03"),
            new Stuff("rusted metal", 27, "Metal", "Reflection 0.05 Roughness 0.5"),
            new Stuff("base cloth", 28, "Roughness 0.25 Reflection 0.06"),
            new Stuff("rope", 29, "Roughness 0.5 Reflection 0.0 Dapple -0.05"),
            new Stuff("ceramic", 30, "Roughness 0.8 Reflection 0.04"),
            new Stuff("smoke", 31, "Roughness 0.5 Reflection 0.0 Missing 0.05 Rise 0.4 Dapple -0.15 Disperse 0.3 Emission -0.04", 0, 2, 31, 7),
            new Stuff("raw stone", 32, "Roughness 0.55 Reflection 0.15 Vary -0.1"),
            new Stuff("worked stone", 33, "Roughness 0.25 Reflection 0.2"), /*fifth row; gray saffron*/
            new Stuff("ore", 34, "Roughness 0.7 Reflection 0.1 Vary -0.3 Dapple 0.1"),
            new Stuff("chipped stone", 35, "Roughness 0.8 Reflection 0.05"),
            new Stuff("cycling light 0", 36, 153, "Roughness 0.0 Reflection 0.0 Emission 0.5 Damage 54", 37, 1),
            new Stuff("cycling light 1", 37, 160, "Roughness 0.03 Reflection 0.5 Damage 54", 38, 1),
            new Stuff("cycling light 2", 38, 160, "Roughness 0.03 Reflection 0.5 Damage 54", 39, 1),
            new Stuff("cycling light 3", 39, 160, "Roughness 0.03 Reflection 0.5 Damage 54", 36, 1),
            new Stuff("flickering light on", 40, 153, "Roughness 0.0 Reflection 0.0 Emission 0.5 Damage 54", 40, 11, 41, 1),
            new Stuff("flickering light off", 41, 160, "Roughness 0.03 Reflection 0.5 Damage 54", 41, 14, 40, 1), /*sixth row; black lime*/
            new Stuff("radiation pulse 0", 42, 161, "Roughness 0.0 Reflection 0.0 Emission 0.2 Transparency 0.9", 43, 1),
            new Stuff("radiation pulse 1", 43, 161, "Roughness 0.0 Reflection 0.0 Emission 0.4 Transparency 0.9", 44, 1),
            new Stuff("radiation pulse 2", 44, 161, "Roughness 0.0 Reflection 0.0 Emission 0.6 Transparency 0.9", 45, 1),
            new Stuff("radiation pulse 3", 45, 161, "Roughness 0.0 Reflection 0.0 Emission 0.4 Transparency 0.9", 42, 1),
            new Stuff("dull metal swap 0", 46, 7, "Metal", "Reflection 0.15 Roughness 0.8 Frame 0.0"),
            new Stuff("dull metal swap 1", 47, 7, "Metal", "Reflection 0.15 Roughness 0.8 Frame 1.0"),
            new Stuff("scratched metal swap 0", 48, 10, "Metal", "Reflection 0.5 Roughness 0.65 Frame 0.0"),
            new Stuff("scratched metal swap 1", 49, 10, "Metal", "Reflection 0.5 Roughness 0.65 Frame 1.0"), /*seventh row; silver green*/
            new Stuff("snow", 50, 15, "Roughness 0.8 Reflection 0.05"),
            new Stuff("deep water", 51, "Roughness 0.3 Reflection 0.5 Damage 51"),
            new Stuff("slow water", 52, "Roughness 0.1 Reflection 0.8 Flow 0.1 Damage 52"),
            new Stuff("fast water", 53, "Roughness 0.2 Reflection 0.75 Flow 0.7 Damage 53"),
            new Stuff("broken glass", 54, "Roughness 0.7 Reflection 0.45 Disperse -0.25"), /*silver cyan*/
            new Stuff("ice glint", 55, "Roughness 0.4 Reflection 0.95 Emission 0.4", 55, 1, 60, 20),
            new Stuff("splash lowest", 56, "Roughness 0.4 Reflection 0.3 Flow 0.7 Damage 56", 56, 3, 57, 5),
            new Stuff("splash rise", 57, "Roughness 0.6 Reflection 0.6 Flow 0.4 Rise 0.1 Damage 57", 57, 2, 58, 6, 56, 1), /*eighth row; lead blue*/
            new Stuff("splash highest", 58, "Roughness 0.7 Reflection 0.95 Flow 0.6 Damage 58", 58, 2, 59, 6, 57, 1),
            new Stuff("splash curl", 59, "Roughness 0.5 Reflection 0.5 Flow 0.5 Rise -0.1 Damage 59", 59, 2, 56, 6, 58, 1),
            new Stuff("ice", 60, "Roughness 0.05 Reflection 0.95", 60, 8, 55, 1),
            new Stuff("oil", 61, "Reflection 0.7, Roughness 0.0"),
            new Stuff("wet stone", 62, "Roughness 0.5 Reflection 0.2"),
            new Stuff("damaged concrete", 63,  "Roughness 0.95 Reflection 0.02 Dapple -0.2"),
            new Stuff("dirty concrete", 64, "Roughness 0.8 Reflection 0.02 Dapple -0.05 Vary -0.1"),
            new Stuff("clean concrete", 65, "Roughness 0.7 Reflection 0.04"), /*ninth row; white violet*/
            new Stuff("terminal space 0", 66, 161, "Roughness 0.0 Reflection 0.0 Emission 0.3 Dapple 0.05", 67, 1),
            new Stuff("terminal space 1", 67, 161, "Roughness 0.0 Reflection 0.0 Emission 0.1 Dapple 0.05", 68, 1),
            new Stuff("terminal space 2", 68, 160, "Roughness 0.0 Reflection 0.0", 69, 1),
            new Stuff("terminal space 3", 69, 160, "Roughness 0.0 Reflection 0.0", 66, 1),
            new Stuff("metal glint", 70, "Metal", "Roughness 0.2 Reflection 1.0 Emission 0.5", 70, 1, 14, 14),
            new Stuff("cursed metal wink", 71, "Roughness 0.2 Reflection 0.0 Emission -0.2 Rate 0.5", 71, 1, 72, 20),
            new Stuff("cursed metal", 72, "Metal", "Roughness 0.5 Reflection 0.55 Rate 0.5", 71, 1, 72, 12),
            new Stuff("rock salt", 73, "Roughness 0.9 Reflection 0.5"), /*tenth row; gray magenta*/
            new Stuff("magic crystal", 74, "Roughness 0.05 Reflection 0.85 Emission 0.35 Damage 54", 74, 7, 75, 1),
            new Stuff("crystal glint", 75, "Roughness 0.1 Reflection 1.0 Emission 0.65", 75, 1, 74, 8),
            new Stuff("marked fluff low", 76, "Roughness 0.3 Reflection 0.2 Dapple -0.16"), /*start of mid-saturation sections of three; red*/
            new Stuff("marked fluff base", 77, "Roughness 0.4 Reflection 0.5"),
            new Stuff("marked fluff high", 78, "Roughness 0.5 Reflection 0.6 Dapple 0.08"),
            new Stuff("scuff marks low", 79,  "Roughness 0.4 Reflection 0.02"),
            new Stuff("scuff marks base", 80, "Roughness 0.5 Reflection 0.03"),
            new Stuff("scuff marks high", 81, "Roughness 0.6 Reflection 0.04"), /*row 11; light brown*/
            new Stuff("fluff low", 82, "Roughness 0.4 Reflection 0.1 Dapple -0.16"),
            new Stuff("fluff base", 83, "Roughness 0.5 Reflection 0.4"),
            new Stuff("fluff high", 84, "Roughness 0.6 Reflection 0.5 Dapple 0.08"),
            new Stuff("shell low", 85,  "Roughness 0.1 Reflection 0.3"),
            new Stuff("shell base", 86, "Roughness 0.1 Reflection 0.5"),
            new Stuff("shell high", 87, "Roughness 0.1 Reflection 0.7"),
            new Stuff("caked mud", 88, "Roughness 0.4 Reflection 0.1 Dapple 0.05"),
            new Stuff("antler or horn", 89, "Roughness 0.5 Reflection 0.2"), /*row 12; middle yellow*/
            new Stuff("bone beak claw", 90, "Roughness 0.4 Reflection 0.4"),
            new Stuff("camouflage low", 91, "Roughness 0.3 Reflection 0.0 Vary 0.1 Dapple -0.1"),
            new Stuff("camouflage base", 92, "Roughness 0.4 Reflection 0.0 Vary 0.07 Dapple -0.15"),
            new Stuff("camouflage high", 93, "Roughness 0.5 Reflection 0.0 Vary 0.05 Dapple -0.2"),
            new Stuff("moss", 94, "Roughness 0.9 Reflection 0.03"),
            new Stuff("glossy leaf", 95, "Roughness 0.1 Reflection 0.85 Dapple -0.1"),
            new Stuff("matte leaf", 96, "Roughness 0.4 Reflection 0.05 Dapple -0.35"),
            new Stuff("shiny metal low", 97, "Roughness 0.2 Reflection 0.9 Damage 10"), /*row 13; dark cyan*/
            new Stuff("shiny metal base", 98, "Roughness 0.2 Reflection 0.9 Damage 10"),
            new Stuff("shiny metal high", 99, "Roughness 0.2 Reflection 0.9 Damage 10"),
            new Stuff("painted metal low", 100, "Roughness 0.2 Reflection 0.4 Damage 7"),
            new Stuff("painted metal base", 101, "Roughness 0.2 Reflection 0.4 Damage 7"),
            new Stuff("painted metal high", 102, "Roughness 0.2 Reflection 0.4 Damage 7"),
            new Stuff("mollusk body low", 103,  "Roughness 0.5 Reflection 0.6 Dapple -0.1 Vary 0.15"),
            new Stuff("mollusk body base", 104, "Roughness 0.4 Reflection 0.7 Dapple -0.1 Vary 0.15"),
            new Stuff("mollusk body high", 105, "Roughness 0.3 Reflection 0.8 Dapple -0.1 Vary 0.15"), /*row 14; light violet*/
            new Stuff("fungus warning", 106, "Roughness 0.7 Reflection 0.5"),
            new Stuff("shock spawner", 107, "Transparency 1.0", 108, 1, 107, 14),
            new Stuff("shock particle", 108, "Emission 0.6 Roughness 0.4 Reflection 0.0 Missing 0.6", 108, 2, 107, 3),
            new Stuff("rot low", 109,  "Roughness 0.5 Reflection 0.01 Dapple -0.1 Vary -0.4"),
            new Stuff("rot base", 110, "Roughness 0.5 Reflection 0.01 Dapple -0.2 Vary -0.4"),
            new Stuff("rot high", 111, "Roughness 0.5 Reflection 0.01 Dapple -0.3 Vary -0.4"),
            new Stuff("blood or gore", 112, "Roughness 0.04 Reflection 0.4 Damage 112"), /*start of higher-saturation sections of three; red*/
            new Stuff("evil eye", 113, "Roughness 0.75 Reflection 0.5 Damage 113 Priority 50"), /*row 15; middle red*/
            new Stuff("lips", 114, "Roughness 0.04 Reflection 0.5 Priority 2 Damage 112"),
            new Stuff("lava", 115, "Emission 0.2 Roughness 0.6 Reflection 0.0 Flow 0.05 Dapple -0.5"),
            new Stuff("hot metal", 116, "Roughness 1.0 Reflection 0.0 Emission 0.2"),
            new Stuff("searing metal", 117, "Roughness 1.0 Reflection 0.0 Emission 0.5"),
            new Stuff("cooked meat", 118, "Roughness 0.3 Reflection 0.05 Dapple -0.15"),
            new Stuff("raw meat", 119,    "Roughness 0.3 Reflection 0.25 Dapple -0.1"),
            new Stuff("burlap", 120, "Roughness 0.8 Reflection 0.0 Dapple -0.4"),
            new Stuff("bruise", 121, "Roughness 0.5 Reflection 0.15 Vary -0.1 Damage 121 Priority 1"), /*row 16; dark brown*/
            new Stuff("nose", 122, "Roughness 0.6 Reflection 0.3 Damage 122"),
            new Stuff("base skin", 123, "Roughness 0.6 Reflection 0.2 Damage 123"),
            new Stuff("freckle", 124, "Roughness 0.6 Reflection 0.2 Vary -0.1 Damage 124 Priority 1"),
            new Stuff("ears", 125, "Roughness 0.5 Reflection 0.1 Damage 125 Priority 1"),
            new Stuff("scar", 126, "Roughness 0.7 Reflection 0.05 Damage 126 Priority 1"),
            new Stuff("marked cardboard", 127, "Roughness 0.7 Reflection 0.1"),
            new Stuff("dirty cardboard", 128,  "Roughness 0.7 Reflection 0.01 Dapple -0.2"),
            new Stuff("bare cardboard", 129,   "Roughness 0.7 Reflection 0.01"), /*row 17; light orange*/
            new Stuff("ember spawner", 130, "Transparency 1.0", 131, 1, 130, 9),
            new Stuff("ember", 131, "Roughness 0.0 Reflection 0.2 Emission 0.45 Missing 0.3 Rise 0.3 Dapple 0.3 Disperse -0.1", 131, 8, 130, 7, 31, 1),
            new Stuff("hot fire", 132, "Roughness 0.0 Reflection 0.0 Emission 0.6 Missing 0.15 Dapple 0.15 Flow 0.18 Rise 0.06", 132, 11, 141, 8, 31, 3, 131, 2),
            new Stuff("raw fabric low", 133,  "Roughness 0.35 Reflection 0.04 Dapple -0.1 Vary -0.1"),
            new Stuff("raw fabric base", 134, "Roughness 0.4 Reflection 0.03 Dapple -0.1 Vary -0.1"),
            new Stuff("raw fabric high", 135, "Roughness 0.5 Reflection 0.02 Dapple -0.1 Vary -0.1"),
            new Stuff("soft plastic low", 136,  "Roughness 0.7 Reflection 0.1"),
            new Stuff("soft plastic base", 137, "Roughness 0.6 Reflection 0.2"), /*row 18; middle saffron*/
            new Stuff("soft plastic high", 138, "Roughness 0.5 Reflection 0.3"),
            new Stuff("foamy drink", 139, "Roughness 0.0 Reflection 0.4 Damage 140", 139, 8, 140, 1),
            new Stuff("drink froth", 140, "Roughness 0.0 Reflection 0.4 Damage 140 Rate 0.5", 139, 1),
            new Stuff("bright fire", 141, "Roughness 0.0 Reflection 0.0 Emission 0.8 Missing 0.1 Flow 0.15 Rise 0.08", 132, 7, 141, 8, 131, 3),
            new Stuff("gold", 142, "Roughness 0.5 Reflection 0.85 Rate 0.5", 143, 1, 142, 12),
            new Stuff("gold glint", 143, "Roughness 0.2 Reflection 1.0 Emission 0.2 Rate 0.5", 143, 1, 142, 20),
            new Stuff("fiery spark", 144, "Emission 0.9 Roughness 0.4 Reflection 0.0 Missing 0.6", 144, 2, 0, 3),
            new Stuff("dull carapace low", 145, "Roughness 0.5 Reflection 0.1"), /*row 19; dark yellow*/
            new Stuff("dull carapace base", 146, "Roughness 0.45 Reflection 0.2"),
            new Stuff("dull carapace high", 147, "Roughness 0.4 Reflection 0.15"),
            new Stuff("dried plant low", 148,  "Roughness 0.7 Reflection 0.01 Dapple 0.1 Vary -0.2"),
            new Stuff("dried plant base", 149, "Roughness 0.7 Reflection 0.01 Dapple 0.2 Vary -0.3"),
            new Stuff("dried plant high", 150, "Roughness 0.7 Reflection 0.01 Dapple 0.3 Vary -0.4"),
            new Stuff("fungus gills", 151, "Roughness 0.4 Reflection 0.0"),
            new Stuff("fungus cap", 152, "Roughness 0.8 Reflection 0.02"),
            new Stuff("constant light", 153, "Roughness 0.0 Reflection 0.0 Emission 0.8 Damage 54"), /*row 20; whitish lime*/
            new Stuff("pure glow low", 154, 1,  "Roughness 0.0 Reflection 0.0 Transparency 0.4 Emission 0.3"),
            new Stuff("pure glow base", 155, 1, "Roughness 0.0 Reflection 0.0 Transparency 0.3 Emission 0.6"),
            new Stuff("pure glow high", 156, 1, "Roughness 0.0 Reflection 0.0 Transparency 0.2 Emission 0.9"),
            new Stuff("overripe fruit", 157, "Roughness 0.5 Reflection 0.1 Dapple -0.4"),
            new Stuff("ripe fruit", 158, "Roughness 0.4 Reflection 0.2"),
            new Stuff("unripe fruit", 159, "Roughness 0.5 Reflection 0.1"),
            new Stuff("strobe off", 160, "Roughness 0.03 Reflection 0.5 Rate 0.5", 162, 1),
            new Stuff("radioactive glow", 161, "Roughness 0.0 Reflection 0.0 Emission 0.6 Transparency 1.0"), /*row 21; middle lime green*/
            new Stuff("strobe on", 162, "Roughness 0.03 Reflection 0.05 Emission 0.75 Rate 0.5", 160, 1),
            new Stuff("dull scales low", 163, "Roughness 0.15 Reflection 0.4"),
            new Stuff("dull scales base", 164, "Roughness 0.05 Reflection 0.55"),
            new Stuff("dull scales high", 165, "Roughness 0.05 Reflection 0.65"),
            new Stuff("helpful glow low", 166,  "Roughness 0.0 Reflection 0.0 Transparency 0.6 Emission 0.6"),
            new Stuff("helpful glow base", 167, "Roughness 0.0 Reflection 0.0 Transparency 0.5 Emission 0.8"),
            new Stuff("helpful glow high", 168, "Roughness 0.0 Reflection 0.0 Transparency 0.4 Emission 0.9"),
            new Stuff("tinted glass", 169, "Transparency 0.15 Roughness 0.0 Reflection 0.8 Damage 54"), /*row 22; dark green cyan*/
            new Stuff("patina", 170, "Roughness 0.7 Reflection 0.2 Vary -0.4"),
            new Stuff("clear glass", 171, "Transparency 0.25 Roughness 0.0 Reflection 0.65 Damage 54"),
            new Stuff("rough gem", 172, "Roughness 0.8 Reflection 0.4 Transparency 0.1 Dapple -0.06"),
            new Stuff("chill spawner", 173, "Transparency 1.0", 173, 5, 174, 2),
            new Stuff("chill particle", 174, "Roughness 0.8 Reflection 0.0 Missing 0.2 Transparency 0.5 Rise -0.1", 174, 7, 173, 1),
            new Stuff("shiny carapace low", 175, "Roughness 0.15 Reflection 0.8"),
            new Stuff("shiny carapace base", 176, "Roughness 0.1 Reflection 0.85"),
            new Stuff("shiny carapace high", 177, "Roughness 0.05 Reflection 0.9"), /*row 23; light cyan*/
            new Stuff("glossy scales low", 178, "Roughness 0.3 Reflection 0.6"),
            new Stuff("glossy scales base", 179, "Roughness 0.2 Reflection 0.75"),
            new Stuff("glossy scales high", 180, "Roughness 0.2 Reflection 0.85"),
            new Stuff("durable fabric low", 181,  "Roughness 0.15 Reflection 0.04"),
            new Stuff("durable fabric base", 182, "Roughness 0.2 Reflection 0.03"),
            new Stuff("durable fabric high", 183, "Roughness 0.3 Reflection 0.02"),
            new Stuff("glossy plastic low", 184,  "Roughness 0.3 Reflection 0.6"),
            new Stuff("glossy plastic base", 185, "Roughness 0.2 Reflection 0.7"), /*row 24; middle blue*/
            new Stuff("glossy plastic high", 186, "Roughness 0.1 Reflection 0.8"),
            new Stuff("dyed fabric low", 187,  "Roughness 0.2 Reflection 0.03"),
            new Stuff("dyed fabric base", 188, "Roughness 0.15 Reflection 0.04"),
            new Stuff("dyed fabric high", 189, "Roughness 0.1 Reflection 0.05"),
            new Stuff("ink low", 190,  "Roughness 0.0 Reflection 0.1"),
            new Stuff("ink base", 191, "Roughness 0.0 Reflection 0.2"),
            new Stuff("ink high", 192, "Roughness 0.0 Reflection 0.3"),
            new Stuff("contrast metal low", 193,  "Roughness 0.15 Reflection 0.5 Damage 7"), /*row 25; dark violet*/
            new Stuff("contrast metal base", 194, "Roughness 0.15 Reflection 0.6 Damage 7"),
            new Stuff("contrast metal high", 195, "Roughness 0.15 Reflection 0.7 Damage 7"),
            new Stuff("dark matter low", 196,  1, "Roughness 0.0 Reflection 0.0 Transparency 0.5 Emission -0.2"),
            new Stuff("dark matter base", 197, 1, "Roughness 0.0 Reflection 0.0 Transparency 0.3 Emission -0.4"),
            new Stuff("dark matter high", 198, 1, "Roughness 0.0 Reflection 0.0 Transparency 0.1 Emission -0.6"),
            new Stuff("dread particle", 199, "Emission -0.4 Roughness 0.0 Reflection 0.0 Swirl 0.45"),
            new Stuff("dread spawner", 200, "Transparency 1.0", 199, 1, 200, 11),
            new Stuff("translucent plastic", 201, "Roughness 0.1 Reflection 0.6 Transparency 0.5"), /*row 26; light purple*/
            new Stuff("toxic sludge", 202, "Roughness 0.6 Reflection 0.2 Flow 0.15 Vary -0.3 Dapple 0.15", 202, 6, 203, 1),
            new Stuff("sludge bubble", 203, "Roughness 0.6 Reflection 0.2 Vary -0.3 Dapple 0.15", 202, 1),
            new Stuff("poison dust", 204, "Roughness 0.9 Reflection 0.01 Vary -0.1"),
            new Stuff("hard light low", 205,  "Roughness 0.0 Reflection 0.0 Transparency 0.7 Emission 0.5"),
            new Stuff("hard light base", 206, "Roughness 0.0 Reflection 0.0 Transparency 0.5 Emission 0.7"),
            new Stuff("hard light high", 207, "Roughness 0.0 Reflection 0.0 Transparency 0.3 Emission 0.9"),
            new Stuff("flower low", 208,  "Roughness 0.5 Reflection 0.1"),
            new Stuff("flower base", 209, "Roughness 0.6 Reflection 0.1"), /*row 27; middle magenta*/
            new Stuff("flower high", 210, "Roughness 0.7 Reflection 0.1"),
            new Stuff("magic hot fire", 211, "Roughness 0.0 Reflection 0.0 Emission 0.6 Missing 0.15 Dapple 0.15 Flow 0.18 Rise 0.06 Vary 0.4", 211, 11, 212, 8, 31, 3, 219, 2),
            new Stuff("magic bright fire", 212, "Roughness 0.0 Reflection 0.0 Emission 0.8 Missing 0.1 Flow 0.15 Rise 0.08 Vary 0.5", 211, 7, 212, 8, 219, 3),
            new Stuff("magic spark", 213, "Emission 0.9 Roughness 0.4 Reflection 0.0 Missing 0.6 Vary 0.3", 213, 2, 0, 3),
            new Stuff("harmful glow low", 214,  "Roughness 0.0 Reflection 0.0 Transparency 0.1 Emission 0.4"),
            new Stuff("harmful glow base", 215, "Roughness 0.0 Reflection 0.0 Transparency 0.1 Emission 0.5"),
            new Stuff("harmful glow high", 216, "Roughness 0.0 Reflection 0.0 Transparency 0.1 Emission 0.6"),
            new Stuff("wine", 217, "Roughness 0.0 Reflection 0.5"), /*row 28; dark brick red*/
            new Stuff("magic ember spawner", 218, "Transparency 1.0", 219, 1, 218, 9),
            new Stuff("magic ember", 219, "Roughness 0.0 Reflection 0.2 Emission 0.45 Missing 0.3 Rise 0.3 Dapple 0.3 Vary 0.4 Disperse -0.1", 219, 8, 218, 7, 31, 1),
            new Stuff("constant red", 220, "Damage 220"), /*start of bold saturation, ungrouped; red*/
            new Stuff("head to neck", 221, "Transparency 1.0 Damage 221 Marker 1"),
            new Stuff("unused 222", 222, "Transparency 1.0"),
            new Stuff("unused 223", 223, "Transparency 1.0"),
            new Stuff("unused 224", 224, "Transparency 1.0"),
            new Stuff("unused 225", 225, "Transparency 1.0"), /*row 29; orange*/
            new Stuff("constant orange", 226, "Damage 226"),
            new Stuff("glowing mark 0", 227, 195, "Roughness 0.0 Reflection 0.0 Emission 0.1", 228, 1),
            new Stuff("glowing mark 1", 228, 195, "Roughness 0.0 Reflection 0.0 Emission 0.2", 229, 1),
            new Stuff("glowing mark 2", 229, 195, "Roughness 0.0 Reflection 0.0 Emission 0.3", 230, 1),
            new Stuff("glowing mark 3", 230, 195, "Roughness 0.0 Reflection 0.0 Emission 0.2", 227, 1),
            new Stuff("unused 231", 231, "Transparency 1.0"),
            new Stuff("constant yellow", 232, "Damage 232"),
            new Stuff("primary weapon front", 233, "Transparency 1.0 Damage 233 Marker 1"), /*row 30; lime yellow*/
            new Stuff("primary weapon rear", 234, "Transparency 1.0 Damage 234 Marker 1"),
            new Stuff("miasma", 235, "Roughness 0.6 Reflection 0.0 Swirl 0.35 Transparency 0.3"),
            new Stuff("secondary weapon front", 236, "Transparency 1.0 Damage 236 Marker 1"),
            new Stuff("secondary weapon rear", 237, "Transparency 1.0 Damage 237 Marker 1"),
            new Stuff("constant green", 238, "Damage 238"),
            new Stuff("unused 239", 239, "Transparency 1.0"),
            new Stuff("floor reserved", 240, 0, "Transparency 1.0 Damage 240 Marker 1"),
            new Stuff("cloud", 241, 15, "Roughness 0.6 Reflection 0.0 Swirl 0.2 Transparency 0.4"), /*row 31; cyan*/
            new Stuff("unused 242", 242, "Transparency 1.0"),
            new Stuff("dissipating magic", 243, "Roughness 0.5 Reflection 0.0 Missing 0.05 Rise 0.4 Dapple 0.1 Vary -0.1 Disperse 0.3 Emission 0.07", 0, 2, 243, 7),
            new Stuff("constant blue", 244, "Damage 244"),
            new Stuff("glowing base 0", 245, 101, "Roughness 0.0 Reflection 0.0 Emission 0.2", 246, 1),
            new Stuff("glowing base 1", 246, 101, "Roughness 0.0 Reflection 0.0 Emission 0.3", 247, 1),
            new Stuff("glowing base 2", 247, 101, "Roughness 0.0 Reflection 0.0 Emission 0.4", 248, 1),
            new Stuff("glowing base 3", 248, 101, "Roughness 0.0 Reflection 0.0 Emission 0.3", 245, 1),
            new Stuff("constant purple", 249, "Damage 249"), /*row 32; violet purple*/
            new Stuff("unused 250", 250, "Transparency 1.0"),
            new Stuff("unused 251", 251, "Transparency 1.0"),
            new Stuff("unused 252", 252, "Transparency 1.0"),
            new Stuff("unused 253", 253, "Transparency 1.0"),
            new Stuff("unused 254", 254, "Transparency 1.0"),
            new Stuff("connector sentinel", 255, "Transparency 1.0 Damage 255 Marker 1"),
    };
    public static final IntObjectMap<VoxMaterial> MATERIALS_A = new IntObjectMap<>(256);
    public static final IntObjectMap<VoxMaterial> MATERIALS_B = new IntObjectMap<>(256);
    public static final IntObjectMap<VoxMaterial> MATERIALS_C = new IntObjectMap<>(256);

    public static final BitSet INVISIBLE_C = new BitSet(256);

    static {
        for (int i = 0; i < STUFFS.length; i++) {
            MATERIALS_A.put(i, STUFFS[i].material);
        }
        for (int i = 0; i < STUFFS_B.length; i++) {
            MATERIALS_B.put(i, STUFFS_B[i].material);
        }
        for (int i = 0; i < STUFFS_C.length; i++) {
            VoxMaterial m = STUFFS_C[i].material;
            MATERIALS_C.put(i, m);
            if(m.getTrait(VoxMaterial.MaterialTrait._alpha) >= 1f
                    || m.getTrait(VoxMaterial.MaterialTrait._frame) >= 1f)
                INVISIBLE_C.set(i);
        }
    }

    public static final IntIntMap REMAP_B_TO_C = IntIntMap.withPrimitive(
              0,   0, /* transparent */
              1,  16, /* glossy leather */
              2,   3, /* matte leather */
              3,  27, /* rusted metal */
              4,   7, /* dull metal */
              5,  10, /* scratched metal */
              6,  13, /* polished metal */
              7,  50, /* snow */
              8, 149, /* sickly leaf */
              9, 159, /* unripe fruit or bud */
             10, 204, /* acid */
             11, 110, /* mold */
             12,  94, /* moss */
             13,  96, /* cactus plant */
             14,  96, /* matte leaf */
             15,  95, /* glossy leaf */
             16, 208, /* succulent plant */
             17, 241, /* gas */
             18, 165, /* fine scales */
             19, 164, /* base scales */
             20, 180, /* accented scales */
             21,  51, /* deep water */
             22,  52, /* slow water */
             23,  53, /* fast water */
             24,  62, /* wet stone */
             25,  60, /* ice */
             26,  99, /* shining mark */
             27, 195, /* accented mark */
             28, 101, /* bold mark */
             29, 100, /* deep mark */
             30,   5, /* coal */
             31,  34, /* ore */
             32,  91, /* raw stone */ // misused intentionally as camo
             33, 194, /* worked stone */ // misused intentionally in Color Guard assets
             34,  93, /* chipped stone */ // misused intentionally as camo
             35,  74, /* magic crystal */
             36, 198, /* ectoplasm */
             37, 104, /* tentacle */
             38, 197, /* apparition */
             39, 139, /* drink */
             40, 187, /* marked cloth */
             41,  28, /* base cloth */
             42, 188, /* highlight cloth */
             43, 135, /* shiny cloth */
             44,  20, /* sand */
             45,  19, /* rubble */
             46,  18, /* dry dirt */
             47,  17, /* wet dirt or mud */
             48,  76, /* marked fluff */
             49,  83, /* base fluff */
             50,  78, /* highlight fluff */
             51, 126, /* scar */
             52, 123, /* base skin */
             53, 122, /* nose */
             54, 124, /* freckle */
             55, 125, /* ears */
             56, 109, /* overripe fruit or rot */
             57, 114, /* lips blood gore */
             58,  21, /* knotted wood */
             59,  23, /* old wood */
             60,  24, /* fresh wood */
             61, 142, /* gold */
             62, 158, /* ripe fruit or flower */
             63,  90, /* bone beak claw */

             64,   6, /* dark glass */
             65,   4, /* dark eye */
             66,   2, /* shadow */
             67,  31, /* smoke */
             68,  12, /* gray glass */
             69,  11, /* dead eye */
             70, 241, /* steam */
             71,  25, /* light eye */
             72, 161, /* radioactive glow */
             73, 235, /* miasma */
             74,  92, /* rustling leaf */
             75,   0, /* miasma spawner */
             76, 160, /* strobe off */
             77,   0, /* vigor spawner */
             78, 238, /* green glass */
             79, 168, /* vigor particle */
             80, 162, /* strobe on */
             81, 153, /* constant light */
             82,  55, /* ice glint */
             83, 174, /* chill particle */
             84, 173, /* chill spawner */
             85,  56, /* splash lowest */
             86,  57, /* splash rise */
             87,  58, /* splash highest */
             88,  59, /* splash curl */
             89,  70, /* metal glint */
             90, 244, /* blue glass */
             91, 219, /* speech particle */
             92,   0, /* speech spawner */
             93, 200, /* dread spawner */
             94, 199, /* dread particle */
             95, 207, /* stored energy */
             96, 107, /* shock spawner */
             97, 108, /* shock particle */
             98,  75, /* crystal glint */
             99, 203, /* sludge bubble */
            100, 249, /* purple glass */
            101, 202, /* toxic sludge */
            102, 196, /* void */
            103, 113, /* evil eye */
            104, 220, /* red glass */
            105,   0, /* love spawner */
            106, 156, /* love particle */
            107, 209, /* flower petals */
            108, 171, /* clear glass */
            109,  20, /* sand particle */
            110,   0, /* sand spawner */
            111,  80, /* dirt splatter */
            112, 115, /* lava */
            113, 131, /* ember */
            114, 132, /* hot fire */
            115, 141, /* bright fire */
            116, 226, /* orange glass */
            117,  84, /* fluff pieces */
            118, 123, /* flailing limbs */
            119, 130, /* ember spawner */
            120, 169, /* brown glass */
            121, 112, /* gore splatter */
            122,  23, /* wood pieces */
            123,  35, /* stone pieces */
            124, 120, /* cloth pieces */
            125, 232, /* yellow glass */
            126, 143, /* gold glint */
            127, 144, /* fiery spark */

            128,   8, /* vanishing shadow */
            129,   3, /* matte leather swap 0 */
            130,   3, /* matte leather swap 1 */
            131,  46, /* dull metal swap 0 */
            132,  47, /* dull metal swap 1 */
            133,  48, /* scratched metal swap 0 */
            134,  49, /* scratched metal swap 1 */
            135, 153, /* vanishing flash */
            136,  42, /* radiation pulse 0 */
            137,  43, /* radiation pulse 1 */
            138,  44, /* radiation pulse 2 */
            139,  45, /* radiation pulse 3 */
            140,  40, /* flickering light off */
            141,  41, /* flickering light on */
            142,  36, /* cycling light 0 */
            143,  37, /* cycling light 1 */
            144,  38, /* cycling light 2 */
            145,  39, /* cycling light 3 */
            146,  14, /* gleaming metal */
            147, -1, /* unused 147 */
            148, -1, /* unused 148 */
            149, -1, /* unused 149 */
            150, -1, /* unused 150 */
            151, -1, /* unused 151 */
            152, -1, /* unused 152 */
            153,  54, /* broken glass */
            154, 227, /* glowing mark 0 */
            155, 228, /* glowing mark 1 */
            156, 229, /* glowing mark 2 */
            157, 230, /* glowing mark 3 */
            158, -1, /* unused 158 */
            159, -1, /* unused 159 */
            160, -1, /* unused 160 */
            161, -1, /* unused 161 */
            162, -1, /* unused 162 */
            163,  66, /* terminal space 0 */
            164,  67, /* terminal space 1 */
            165,  68, /* terminal space 2 */
            166,  69, /* terminal space 3 */
            167, -1, /* unused 167 */
            168, -1, /* unused 168 */
            169, -1, /* unused 169 */
            170, -1, /* unused 170 */
            171, -1, /* unused 171 */
            172, 245, /* glowing base 0 */
            173, 246, /* glowing base 1 */
            174, 247, /* glowing base 2 */
            175, 248, /* glowing base 3 */
            176, -1, /* unused 176 */
            177, -1, /* unused 177 */
            178, -1, /* unused 178 */
            179, -1, /* unused 179 */
            180, -1, /* unused 180 */
            181, -1, /* unused 181 */
            182, -1, /* unused 182 */
            183, -1, /* unused 183 */
            184, -1, /* unused 184 */
            185, -1, /* unused 185 */
            186, -1, /* unused 186 */
            187, -1, /* unused 187 */
            188, -1, /* unused 188 */
            189, -1, /* unused 189 */
            190, -1, /* unused 190 */
            191, -1, /* unused 191 */

            192, -1, /* unused 192 */
            193, 221, /* head to neck */
            194, -1, /* unused 194 */
            195, -1, /* unused 195 */
            196, -1, /* unused 196 */
            197, -1, /* unused 197 */
            198, -1, /* unused 198 */
            199, -1, /* unused 199 */
            200, -1, /* unused 200 */
            201, 233, /* primary weapon front */
            202, 234, /* primary weapon rear */
            203, -1, /* unused 203 */
            204, -1, /* unused 204 */
            205, -1, /* unused 205 */
            206, -1, /* unused 206 */
            207, -1, /* unused 207 */
            208, -1, /* unused 208 */
            209, 236, /* secondary weapon front */
            210, 237, /* secondary weapon rear */
            211, -1, /* unused 211 */
            212, -1, /* unused 212 */
            213, -1, /* unused 213 */
            214, -1, /* unused 214 */
            215, -1, /* unused 215 */
            216, -1, /* unused 216 */
            217, -1, /* unused 217 */
            218, -1, /* unused 218 */
            219, -1, /* unused 219 */
            220, -1, /* unused 220 */
            221, -1, /* unused 221 */
            222, -1, /* unused 222 */
            223, -1, /* unused 223 */
            224, -1, /* unused 224 */
            225, -1, /* unused 225 */
            226, -1, /* unused 226 */
            227, -1, /* unused 227 */
            228, -1, /* unused 228 */
            229, -1, /* unused 229 */
            230, -1, /* unused 230 */
            231, -1, /* unused 231 */
            232, -1, /* unused 232 */
            233, -1, /* unused 233 */
            234, -1, /* unused 234 */
            235, -1, /* unused 235 */
            236, -1, /* unused 236 */
            237, -1, /* unused 237 */
            238, -1, /* unused 238 */
            239, -1, /* unused 239 */
            240, 240, /* floor reserved */
            241, -1, /* unused 241 */
            242, -1, /* unused 242 */
            243, -1, /* unused 243 */
            244, -1, /* unused 244 */
            245, -1, /* unused 245 */
            246, -1, /* unused 246 */
            247, -1, /* unused 247 */
            248, -1, /* unused 248 */
            249, -1, /* unused 249 */
            250, -1, /* unused 250 */
            251, -1, /* unused 251 */
            252, -1, /* unused 252 */
            253, -1, /* unused 253 */
            254, -1, /* unused 254 */
            255, 255 /* connector sentinel */
    );

    public static final Stuff[] STUFFS_YAM = new Stuff[256];

    static {
        for (int i = 0; i < 256; i++) {
            STUFFS_YAM[i] = new Stuff(Yam4RGBPalette.NAMES.get(i).replace('_', ' '), i, "Metal", "Roughness 0.6 Reflection 0.4");
        }
    }

    public static void evolve(byte[][][] model, int frame){
        evolve(STUFFS, model, frame);
    }

    public static void evolve(Stuff[] stuffs, byte[][][] model, int frame){
        for (int x = 0; x < model.length; x++) {
            for (int y = 0; y < model[x].length; y++) {
                for (int z = 0; z < model[x][y].length; z++) {
                    int v = model[x][y][z] & 255;
                    float rate = stuffs[v].material.traits.getOrDefault(VoxMaterial.MaterialTrait._rate.ordinal(), 1f);
                    int rf = (int)(rate * frame);
                    if(rf != (int)(rate * (frame + 1)))
                        model[x][y][z] = stuffs[v].transitionIDs[stuffs[v].transitions.random(LongPointHash.hashAll(x, y, z, rf))];
                }
            }
        }
    }

    public static void damage(Stuff[] stuffs, byte[][][] model, float amount){
        noise.setFrequency(0.75f);
        long seed = noise.getSeed();
        amount += amount;
        for (int x = 0; x < model.length; x++) {
            for (int y = 0; y < model[x].length; y++) {
                for (int z = 0; z < model[x][y].length; z++) {
                    int v = model[x][y][z] & 255;
                    if (v == 0) continue;
                    if ((noise.getNoise(x, y, z) + (LongPointHash.hash32(x, y, z, seed) & 2)) < amount) {
                        model[x][y][z] = (byte) stuffs[v].material.traits.getOrDefault(VoxMaterial.MaterialTrait._damage.ordinal(), 0);
//                            if (0 == (model[x][y][z] = (byte) stuffs[v].material.traits.getOrDefault(VoxMaterial.MaterialTrait._damage.ordinal(), 0)))
//                                damageCounter++;
//                            else System.out.print(model[x][y][z] + " ");
                    }
                }
            }
        }
//        System.out.println("\nFrame " + frame + " had " + damageCounter + " removed voxels out of " + checkCounter + " checked.");
        noise.setFrequency(0.125f);
    }
}
