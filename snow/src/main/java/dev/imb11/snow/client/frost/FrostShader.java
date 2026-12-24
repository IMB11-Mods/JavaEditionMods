package dev.imb11.snow.client.frost;

import cc.cassian.mru.Platform;
//? if <26 {
/*import net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader;
*///?}
import net.minecraft.resources.Identifier;
//? if <26 {
/*//? if neoforge {
/^import net.neoforged.neoforge.common.NeoForgeConfig;
^///?}

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
*///?}

public final class FrostShader {
    private static final boolean SODIUM = Platform.INSTANCE.isLoaded("sodium");
    //? if >=26 {
    //? if >=26.3 {
    private static final String IMPORT = "#include ";
    //?} else {
    /*private static final String IMPORT = "#moj_import ";
    *///?}
    private static final Identifier VANILLA_TERRAIN = Identifier.withDefaultNamespace("core/terrain");
    private static final Identifier SODIUM_TERRAIN = Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque");
    private static final String VANILLA_GLOBALS_ANCHOR = "int UseRgss;";
    private static final String SODIUM_GLOBALS_ANCHOR = "bool u_UseRGSS;";
    private static volatile boolean vanillaGlobals;
    private static volatile boolean vanillaVertex;
    private static volatile boolean sodiumGlobals;
    private static volatile boolean sodiumVertex;

    public static boolean ready() {
        return SODIUM ? sodiumGlobals && sodiumVertex : vanillaGlobals && vanillaVertex;
    }

    public static String patchVertex(Identifier id, boolean vertex, String source) {
        if (!vertex) {
            return source;
        }

        if (id.equals(VANILLA_TERRAIN)) {
            //? if >=26.4 {
            String anchor = "vertexColor = vertexData.color * sample_lightmap(Sampler2, vertexData.UV2);";
            String replacement = "vertexColor = snow_applyFrost(vertexData.color, SnowFrost) * sample_lightmap(Sampler2, vertexData.UV2);";
            source = source.replace("vec4 color = vec4(unpackUnorm(colorPacked).yzw * brightness, 1.0f) ;", "vec4 color = vec4(unpackUnorm(colorPacked).yzw * brightness, unpackUnorm(colorPacked).x) ;");
            //?} else {
            /*String anchor = "vertexColor = Color * sample_lightmap(Sampler2, UV2);";
            String replacement = "vertexColor = snow_applyFrost(Color, SnowFrost) * sample_lightmap(Sampler2, UV2);";
            *///?}
            vanillaVertex = source.contains(anchor);
            return patch(source, "<minecraft:globals.glsl>", anchor, replacement);
        }

        if (id.equals(SODIUM_TERRAIN)) {
            String anchor = "_vert_init();";
            sodiumVertex = source.contains(anchor);
            return patch(source, "<sodium:globals.glsl>", anchor, anchor + "\n    _vert_color = snow_applyFrost(_vert_color, u_SnowFrost);");
        }

        return source;
    }

    public static String patchGlobals(String source) {
        if (source.contains(VANILLA_GLOBALS_ANCHOR)) {
            vanillaGlobals = true;
            return source.replace(VANILLA_GLOBALS_ANCHOR, VANILLA_GLOBALS_ANCHOR + "\n    float SnowFrost;");
        }

        if (source.contains(SODIUM_GLOBALS_ANCHOR)) {
            sodiumGlobals = true;
            return source.replace(SODIUM_GLOBALS_ANCHOR, SODIUM_GLOBALS_ANCHOR + "\n    float u_SnowFrost;");
        }

        return source;
    }

    private static String patch(String source, String globals, String anchor, String replacement) {
        return source.replace(IMPORT + globals, IMPORT + globals + "\n" + IMPORT + "<snow:frost.glsl>").replace(anchor, replacement);
    }
    //?} else {
    /*private static final Set<String> VANILLA_TERRAIN = Set.of("rendertype_solid", "rendertype_cutout_mipped", "rendertype_cutout");
    private static final Identifier SODIUM_TERRAIN = Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque.vsh");
    private static final Set<String> PATCHED_TERRAIN = ConcurrentHashMap.newKeySet();

    public static boolean ready() {
        if (SODIUM) {
            return SodiumTerrain.PATCHED;
        }

        //? if neoforge {
        /^if (NeoForgeConfig.CLIENT.experimentalForgeLightPipelineEnabled.getAsBoolean()) {
            return false;
        }
        ^///?}
        return PATCHED_TERRAIN.containsAll(VANILLA_TERRAIN);
    }

    public static String patchVanilla(String name, boolean vertex, String source) {
        if (!vertex || !VANILLA_TERRAIN.contains(name)) {
            return source;
        }

        String include = "#moj_import <light.glsl>";
        String anchor = "vertexColor = Color * minecraft_sample_lightmap(Sampler2, UV2);";
        if (!source.contains(include) || !source.contains(anchor)) {
            PATCHED_TERRAIN.remove(name);
            return source;
        }

        PATCHED_TERRAIN.add(name);
        return source.replace(include, include + "\n#moj_import <snow:frost.glsl>\nuniform float SnowFrost;")
                .replace(anchor, "vertexColor = snow_applyFrost(Color, SnowFrost) * minecraft_sample_lightmap(Sampler2, UV2);");
    }

    public static String patchSodium(Identifier id, String source) {
        String include = "#import <sodium:include/chunk_matrices.glsl>";
        String anchor = "_vert_init();";
        if (!id.equals(SODIUM_TERRAIN) || !source.contains(include) || !source.contains(anchor)) {
            return source;
        }

        return source.replace(include, include + "\n#import <snow:include/frost.glsl>\nuniform float u_SnowFrost;")
                .replace(anchor, anchor + "\n    _vert_color = snow_applyFrost(_vert_color, u_SnowFrost);");
    }

    private static final class SodiumTerrain {
        private static final boolean PATCHED = ShaderLoader.getShaderSource(SODIUM_TERRAIN).contains("u_SnowFrost");
    }
    *///?}
}
