#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;

uniform vec2 InSize;
uniform float BlurStrength;
uniform float FocusDistance;
uniform float NearPlane;
uniform float FarPlane;

in vec2 texCoord;

out vec4 fragColor;

const int TAPS = 64;
const float GOLDEN_ANGLE = 2.39996323;
const float MAX_RADIUS = 0.016;

float distanceAt(vec2 uv) {
    float depth = texture(DepthSampler, uv).r * 2.0 - 1.0;
    return 2.0 * NearPlane * FarPlane / (FarPlane + NearPlane - depth * (FarPlane - NearPlane));
}

float blurAt(float dist) {
    float error = abs(dist - FocusDistance) / max(dist, 0.001);
    return clamp((error - 0.1) / 0.75, 0.0, 1.0) * MAX_RADIUS * InSize.y * BlurStrength;
}

void main() {
    vec3 color = texture(DiffuseSampler, texCoord).rgb;
    if (BlurStrength <= 0.001) {
        fragColor = vec4(color, 1.0);
        return;
    }

    float centerDistance = distanceAt(texCoord);
    float centerBlur = blurAt(centerDistance);
    float widest = MAX_RADIUS * InSize.y * BlurStrength;
    float total = 1.0;

    for (int i = 0; i < TAPS; i++) {
        float radius = sqrt((float(i) + 0.5) / float(TAPS)) * widest;
        float angle = float(i) * GOLDEN_ANGLE;
        vec2 uv = texCoord + vec2(cos(angle), sin(angle)) * radius / InSize;
        vec3 tap = texture(DiffuseSampler, uv).rgb;
        float tapDistance = distanceAt(uv);
        float tapBlur = blurAt(tapDistance);
        if (tapDistance > centerDistance) tapBlur = min(tapBlur, centerBlur * 2.0);
        float reach = smoothstep(radius - 1.0, radius + 1.0, tapBlur);
        color += mix(color / total, tap, reach);
        total += 1.0;
    }
    fragColor = vec4(color / total, 1.0);
}
