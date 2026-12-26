#version 150

uniform sampler2D Sampler0;
uniform sampler2D DepthMap;
uniform vec3 GlowColor;
uniform vec2 FogRange;
uniform float ManualDepth;
uniform vec2 ScreenSize;
uniform mat4 ProjMat;

in vec3 position;
in vec2 texCoord;
in vec3 tint;
in vec3 existing;
in float glow;
flat in float smoothAlpha;

out vec4 fragColor;

float view_depth(float depth) {
    return ProjMat[3][2] / (depth * 2.0 - 1.0 + ProjMat[2][2]);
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

    float level = clamp(glow, 0.0, 1.0);
    vec3 light = 1.0 - exp(-GlowColor * level * level);
    light *= 1.0 - 0.85 * clamp(existing, 0.0, 1.0);

    float distance = length(position);
    float fog = (1.0 - smoothstep(FogRange.x, FogRange.y, distance)) * (1.0 - smoothstep(48.0, 60.0, distance));
    fragColor = vec4(albedo.rgb * tint * light * fog, 1.0);
}
