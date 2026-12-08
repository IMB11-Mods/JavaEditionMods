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
    implementation(mcLibrary("spruceui"))
    include(mcLibrary("spruceui"))
    include(mcLibrary("yumi-mc-foundation"))

    compileOnly(mcLibrary("minecraftcapes-fabric"))
    compileOnly(mcLibrary("capes"))
    compileOnly(mcLibrary("entity-texture-features"))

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
