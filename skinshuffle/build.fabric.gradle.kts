plugins {
    id("imb11.fabric-mod")
}

loom {
    accessWidenerPath = project.parent!!.file("src/main/resources/skinshuffle.classtweaker")
}

dependencies {
    implementation(mcLibrary("yacl-fabric"))
    include(mcLibrary("yacl-fabric"))
    implementation(mcLibrary("modmenu"))
    implementation(mcLibrary("yumi-mc-foundation"))
    include(mcLibrary("yumi-mc-foundation"))

    compileOnly(mcLibrary("minecraftcapes-fabric"))
    compileOnly(mcLibrary("capes"))
    compileOnly(mcLibrary("entity-texture-features"))
    compileOnly(mcLibrary("fancymenu-fabric"))
    compileOnly(mcLibrary("entity-model-features-fabric"))
    compileOnly(mcLibrary("waveycapes-fabric"))

    implementation(variantOf(libs.unirest) { classifier("standalone") })
    include(variantOf(libs.unirest) { classifier("standalone") })
    implementation(libs.jsoup)
    include(libs.jsoup)
    implementation(libs.commons.validator)
    include(libs.commons.validator)
    implementation(libs.metadata.extractor)
    include(libs.metadata.extractor)

    "localRuntime"(libs.devauth.fabric)
}

if (providers.gradleProperty("gametest").isPresent) {
    loom.runs.matching { it.name == "clientGameTest" }.configureEach {
        if (providers.gradleProperty("auth").isPresent) {
            vmArg("-Ddevauth.enabled=true")
            vmArg("-Dskinshuffle.gametest.auth=true")
        } else {
            programArg("--offlineDeveloperMode")
        }
    }
}
