#version 150

uniform sampler2D DiffuseSampler;

uniform vec2 InSize;
uniform float Clock;

in vec2 texCoord;

out vec4 fragColor;

const int TAPS = 40;
const float GOLDEN_ANGLE = 2.39996323;
const float HALO_RADIUS = 0.055;
const float GAIN = 2.7;

float luminance(vec3 color) {
    return dot(color, vec3(0.34, 0.5, 0.16));
}

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}

float halo(vec2 uv, float aspect) {
    float sum = 0.0;
    float weights = 0.0;
    for (int i = 0; i < TAPS; i++) {
        float t = (float(i) + 0.5) / float(TAPS);
        float angle = float(i) * GOLDEN_ANGLE;
        vec2 offset = vec2(cos(angle) / aspect, sin(angle)) * sqrt(t) * HALO_RADIUS;
        float weight = 1.0 - t * 0.8;
        float light = luminance(texture(DiffuseSampler, clamp(uv + offset, 0.001, 0.999)).rgb);
        sum += smoothstep(0.62, 1.0, light) * weight;
        weights += weight;
    }
    return sum / weights;
}

void main() {
    float aspect = InSize.x / InSize.y;
    float light = luminance(texture(DiffuseSampler, texCoord).rgb);
    float glow = halo(texCoord, aspect);

    float level = pow(1.0 - exp(-light * GAIN), 0.85) + glow * 0.75;

    vec2 cell = floor(texCoord * InSize / max(1.0, floor(InSize.y / 270.0)));
    float frame = floor(Clock * 1.5);
    float grain = hash(cell + frame * vec2(17.13, 41.7)) + hash(cell * 1.7 + frame * vec2(29.3, 11.9)) - 1.0;
    float darkness = 1.0 - clamp(level, 0.0, 1.0);
    level += grain * (0.025 + 0.13 * darkness * darkness);
    level += step(0.99945, hash(floor(cell * 0.5) + frame * vec2(7.7, 3.1))) * 0.35 * darkness;

    level = clamp(level, 0.0, 1.3);

    vec3 phosphor = mix(vec3(0.012, 0.055, 0.024), vec3(0.26, 0.95, 0.36), min(level, 1.0));
    phosphor = mix(phosphor, vec3(0.86, 1.0, 0.86), smoothstep(0.82, 1.3, level));

    fragColor = vec4(phosphor, 1.0);
}
