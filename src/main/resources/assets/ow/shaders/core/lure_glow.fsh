#version 150

uniform sampler2D Sampler0;
uniform sampler2D DepthMap;
uniform vec3 GlowColor;
uniform float GlowRadius;
uniform vec4 Lure0;
uniform vec4 Lure1;
uniform vec4 Lure2;
uniform vec4 Lure3;
uniform vec4 Lure4;
uniform vec4 Lure5;
uniform vec4 Lure6;
uniform vec4 Lure7;
uniform vec2 FogRange;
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

float view_depth(float depth) {
    return ProjMat[3][2] / (depth * 2.0 - 1.0 + ProjMat[2][2]);
}

float lure_light(vec4 lure, float foliage) {
    vec3 toLure = lure.xyz - position;
    float distance = length(toLure);
    float falloff = clamp(1.0 - distance / GlowRadius, 0.0, 1.0);
    float side = dot(normal, toLure / max(distance, 0.001));
    float facing = mix(max(side, 0.0) * 0.8 + 0.2 * step(0.0, side), 0.75, foliage);
    return lure.w * falloff * falloff * facing;
}

void main() {
    if (ManualDepth > 0.5) {
        float own = view_depth(gl_FragCoord.z);
        float tolerance = 0.03 + abs(own) * 0.004 + fwidth(own);
        if (abs(own) > abs(view_depth(texture(DepthMap, gl_FragCoord.xy / ScreenSize).r)) + tolerance) discard;
    }

    vec4 mipped = texture(Sampler0, texCoord);
    vec4 sharp = textureLod(Sampler0, texCoord, 0.0);
    vec4 albedo = smoothAlpha > 0.5 ? mipped : sharp;
    if (albedo.a < (smoothAlpha > 0.5 ? 0.5 : 0.1)) discard;

    vec3 axis = abs(normal);
    float foliage = 1.0 - step(0.98, max(axis.x, max(axis.y, axis.z)));

    float glow = lure_light(Lure0, foliage) + lure_light(Lure1, foliage) + lure_light(Lure2, foliage) + lure_light(Lure3, foliage)
            + lure_light(Lure4, foliage) + lure_light(Lure5, foliage) + lure_light(Lure6, foliage) + lure_light(Lure7, foliage);
    if (glow <= 0.001) discard;

    vec3 light = 1.0 - exp(-GlowColor * glow);
    light *= 1.0 - 0.85 * clamp(existing, 0.0, 1.0);

    float fog = 1.0 - smoothstep(FogRange.x, FogRange.y, length(position));
    fragColor = vec4(albedo.rgb * tint * light * fog, 1.0);
}
