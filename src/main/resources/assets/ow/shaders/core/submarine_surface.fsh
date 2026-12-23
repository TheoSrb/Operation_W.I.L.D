#version 150

#moj_import <ow:submarine_beam.glsl>

uniform sampler2D Sampler0;
uniform vec3 AmbientCenter;
uniform vec2 AmbientLight;
uniform vec2 FogRange;
uniform sampler2D DepthMap;
uniform sampler2D FrontMap;
uniform float ManualDepth;
uniform vec2 ScreenSize;
uniform mat4 ProjMat;

in vec3 position;
in vec2 texCoord;
in vec3 tint;
in vec3 existing;
flat in vec3 normal;
flat in float smoothAlpha;

out vec4 fragColor;

float soft_shadow(sampler2DShadow map, vec3 coord) {
    float total = 0.0;
    float texel = 1.25 / 1024.0;
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            total += texture(map, vec3(coord.xy + vec2(x, y) * texel, coord.z));
        }
    }
    return total / 9.0;
}

float facing(vec3 toLight, float foliage) {
    return mix(max(dot(normal, toLight), 0.0) * 0.85 + 0.15 * step(0.0, dot(normal, toLight)), 0.75, foliage);
}

vec3 lamp_light(vec4 lamp, vec4 axis, mat4 shadowMat, sampler2DShadow map, float foliage) {
    vec3 offset = position - lamp.xyz;
    float distance = length(offset);
    float beam = lamp.w * beam_profile(offset, distance, axis) * beam_falloff(distance);
    if (beam <= 0.001) return vec3(0.0);
    beam *= facing(-offset / distance, foliage);
    if (beam <= 0.001) return vec3(0.0);
    vec3 coord = shadow_coord(shadowMat, position + normal * (0.02 + distance * 0.002));
    return BeamColor * beam * soft_shadow(map, coord) * exp(-Absorption * distance);
}

float view_depth(float depth) {
    return ProjMat[3][2] / (depth * 2.0 - 1.0 + ProjMat[2][2]);
}

void main() {
    float veil = 1.0;
    if (ManualDepth > 0.5) {
        vec2 pixel = gl_FragCoord.xy / ScreenSize;
        float own = view_depth(gl_FragCoord.z);
        float tolerance = 0.03 + abs(own) * 0.004 + fwidth(own);
        if (abs(own) > abs(view_depth(texture(DepthMap, pixel).r)) + tolerance) discard;
        if (abs(own) > abs(view_depth(texture(FrontMap, pixel).r)) + tolerance) veil = 0.55;
    }

    vec4 mipped = texture(Sampler0, texCoord);
    vec4 sharp = textureLod(Sampler0, texCoord, 0.0);
    vec4 albedo = smoothAlpha > 0.5 ? mipped : sharp;
    if (albedo.a < (smoothAlpha > 0.5 ? 0.5 : 0.1)) discard;

    vec3 axis = abs(normal);
    float foliage = 1.0 - step(0.98, max(axis.x, max(axis.y, axis.z)));

    vec3 light = lamp_light(Lamp0, Beam0, ShadowMat0, ShadowMap0, foliage) + lamp_light(Lamp1, Beam1, ShadowMat1, ShadowMap1, foliage);
    light *= 5.2;

    vec3 toHull = AmbientCenter - position;
    float hullDistance = length(toHull);
    float glow = clamp(1.0 - hullDistance / AmbientLight.x, 0.0, 1.0);
    light += BeamColor * glow * glow * AmbientLight.y * 1.3 * Lamp0.w * facing(toHull / max(hullDistance, 0.001), foliage);

    light = 1.0 - exp(-light);
    light *= 1.0 - 0.85 * clamp(existing, 0.0, 1.0);

    float fog = 1.0 - smoothstep(FogRange.x, FogRange.y, length(position));
    fragColor = vec4(albedo.rgb * tint * light * fog * veil, 1.0);
}
