plugins {
    id("imb11.neoforge-mod")
}

neoForge {
    accessTransformers.from(project.parent!!.file("src/main/resources/META-INF/accesstransformer.cfg"))
}

dependencies {
    implementation(mcLibrary("yacl-neoforge"))
    jarJar(mcLibrary("yacl-neoforge"))
    implementation(mcLibrary("spruceui")) {
        isTransitive = false
    }
    jarJar(mcLibrary("spruceui")) {
        isTransitive = false
    }
    implementation(mcLibrary("yumi-mc-foundation"))
    jarJar(mcLibrary("yumi-mc-foundation"))

    compileOnly(mcLibrary("minecraftcapes-neoforge"))
    compileOnly(mcLibrary("capes"))
    compileOnly(mcLibrary("entity-texture-features"))

    implementation(variantOf(libs.unirest) { classifier("standalone") })
    jarJar(variantOf(libs.unirest) { classifier("standalone") })
    implementation(libs.jsoup)
    jarJar(libs.jsoup)
    implementation(libs.commons.validator)
    jarJar(libs.commons.validator)
    implementation(libs.metadata.extractor)
    jarJar(libs.metadata.extractor)

    runtimeOnly(libs.devauth.neoforge)
}
