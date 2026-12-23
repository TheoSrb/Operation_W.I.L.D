#version 150

uniform sampler2DShadow ShadowMap0;
uniform sampler2DShadow ShadowMap1;
uniform mat4 ShadowMat0;
uniform mat4 ShadowMat1;
uniform vec4 Lamp0;
uniform vec4 Lamp1;
uniform vec4 Beam0;
uniform vec4 Beam1;
uniform vec3 BeamShape;
uniform vec3 BeamColor;
uniform vec3 Absorption;

float beam_profile(vec3 offset, float distance, vec4 axis) {
    float along = dot(offset, axis.xyz);
    if (along <= 0.0 || distance >= BeamShape.z) return 0.0;
    float slope = sqrt(max(distance * distance - along * along, 0.0)) / (along + axis.w);
    float edge = 1.0 - smoothstep(BeamShape.x * 0.35, BeamShape.y, slope);
    float core = slope / BeamShape.x;
    return edge * edge * 0.6 + exp(-core * core * 1.4) * edge * 0.7;
}

float beam_falloff(float distance) {
    float ratio = distance / BeamShape.z;
    float window = 1.0 - ratio * ratio * ratio * ratio;
    return window * window / (1.0 + 3.5 * ratio * ratio);
}

vec3 shadow_coord(mat4 shadowMat, vec3 point) {
    vec4 clip = shadowMat * vec4(point, 1.0);
    return clip.xyz / clip.w * 0.5 + 0.5;
}
