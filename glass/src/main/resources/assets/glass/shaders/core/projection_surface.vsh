#version 330
//? if >=26.4 {
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;

layout(location = 0) noperspective out vec2 screenUv;
layout(location = 1) out vec3 surfacePosition;
layout(location = 2) flat out vec4 revealDistances;
layout(location = 3) flat out vec4 projectionMask;
//?} else {
//in vec3 Position;
//in vec2 UV0;
//in vec4 Color;
//
//#moj_import <minecraft:dynamictransforms.glsl>
//#moj_import <minecraft:projection.glsl>
//
//noperspective out vec2 screenUv;
//out vec3 surfacePosition;
//flat out vec4 revealDistances;
//flat out vec4 projectionMask;
//?}

void main() {
    vec4 clipPosition = ProjMat * ModelViewMat * vec4(Position, 1.0);
    gl_Position = clipPosition;
    screenUv = clipPosition.xy / clipPosition.w * 0.5 + 0.5;
    surfacePosition = Position;
    revealDistances = vec4(mod(UV0.x, 4096.0), floor(UV0.x / 4096.0), mod(UV0.y, 4096.0), floor(UV0.y / 4096.0));
    projectionMask = Color;
}
