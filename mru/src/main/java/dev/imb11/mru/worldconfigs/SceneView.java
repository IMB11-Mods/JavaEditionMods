package dev.imb11.mru.worldconfigs;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

record SceneView(Matrix4f modelView, float near, float far, @Nullable String outlined, SceneActors actors, float time, float delta) {
    static final float FOV = 26;
    static final int OUTLINE = 0xFFFFC629;
}
