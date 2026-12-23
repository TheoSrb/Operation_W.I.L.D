#version 150

uniform sampler2D DiffuseSampler;

uniform vec2 InSize;
uniform float Saturation;
uniform float Sepia;
uniform float Contrast;
uniform float Brightness;
uniform float Warmth;
uniform float Vignette;
uniform float Grain;
uniform float Aberration;
uniform float Glow;
uniform float Clock;

in vec2 texCoord;

out vec4 fragColor;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);
const int GLOW_TAPS = 24;
const float GOLDEN_ANGLE = 2.39996323;

float noise(vec2 point) {
    vec3 p = fract(vec3(point.xyx) * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

void main() {
    vec2 centered = texCoord - 0.5;
    vec3 color = texture(DiffuseSampler, texCoord).rgb;

    if (Aberration > 0.001) {
        vec2 shift = centered * dot(centered, centered) * 0.02 * Aberration;
        color.r = texture(DiffuseSampler, texCoord + shift).r;
        color.b = texture(DiffuseSampler, texCoord - shift).b;
    }

    if (Glow > 0.001) {
        vec3 halo = vec3(0.0);
        for (int i = 0; i < GLOW_TAPS; i++) {
            float radius = sqrt((float(i) + 0.5) / float(GLOW_TAPS)) * 0.022 * InSize.y;
            float angle = float(i) * GOLDEN_ANGLE;
            vec3 tap = texture(DiffuseSampler, texCoord + vec2(cos(angle), sin(angle)) * radius / InSize).rgb;
            halo += tap * smoothstep(0.45, 0.95, dot(tap, LUMA));
        }
        halo *= 0.55 * Glow / float(GLOW_TAPS);
        color = 1.0 - (1.0 - color) * (1.0 - halo);
    }

    float luma = dot(color, LUMA);
    color = mix(vec3(luma), color, Saturation);
    vec3 aged = vec3(dot(color, vec3(0.393, 0.769, 0.189)), dot(color, vec3(0.349, 0.686, 0.168)), dot(color, vec3(0.272, 0.534, 0.131)));
    color = mix(color, aged * 0.92, Sepia);
    color *= vec3(1.0 + 0.11 * Warmth, 1.0 + 0.015 * Warmth, 1.0 - 0.14 * Warmth);
    color = (color - 0.5) * Contrast + 0.5 + Brightness;

    float edge = length(centered * vec2(1.05, 0.95)) * 1.414;
    color *= 1.0 - Vignette * smoothstep(0.45, 1.1, edge) * 0.85;

    float grain = noise(floor(texCoord * InSize / 1.5) + floor(Clock * 24.0) * 17.31) - 0.5;
    color += grain * Grain;
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
