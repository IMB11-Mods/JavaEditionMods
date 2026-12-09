plugins {
    id("imb11.neoforge-mod")
}

neoForge {
    accessTransformers.from(project.parent!!.file("src/main/resources/META-INF/accesstransformer.cfg"))
}

dependencies {
    implementation(mcLibrary("yacl-neoforge"))
    jarJar(mcLibrary("yacl-neoforge"))
    implementation(mcLibrary("yumi-mc-foundation"))
    jarJar(mcLibrary("yumi-mc-foundation"))

    compileOnly(mcLibrary("minecraftcapes-neoforge"))
    compileOnly(mcLibrary("entity-texture-features"))
    compileOnly(mcLibrary("fancymenu-neoforge"))
    compileOnly(mcLibrary("entity-model-features-neoforge"))
    compileOnly(mcLibrary("waveycapes-neoforge"))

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
