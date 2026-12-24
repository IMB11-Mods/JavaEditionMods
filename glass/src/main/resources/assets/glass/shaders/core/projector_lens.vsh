#version 330
//? if >=26.4 {
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:globals.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;

layout(location = 0) out vec2 lensUv;
layout(location = 1) out vec2 shimmerUv;
layout(location = 2) out float vertexDistance;
//?} else {
//in vec3 Position;
//in vec2 UV0;
//
//#moj_import <minecraft:dynamictransforms.glsl>
//#moj_import <minecraft:projection.glsl>
//#moj_import <minecraft:globals.glsl>
//
//out vec2 lensUv;
//out vec2 shimmerUv;
//out float vertexDistance;
//?}

void main() {
    vec4 position = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * position;
    vertexDistance = length(position.xyz);
    lensUv = UV0;
    shimmerUv = UV0 / 8.0 + vec2(GameTime * 16.0, GameTime * 8.0);
}
