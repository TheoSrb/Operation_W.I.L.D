#version 150

#moj_import <ow:submarine_beam.glsl>

const int STEPS = 28;

uniform sampler2D DepthMap;
uniform sampler2D FrontMap;
uniform mat4 InverseMat;
uniform vec2 ScreenSize;
uniform float Density;
uniform vec3 NoiseOffset;
uniform vec2 Veil;

in vec2 screen;

out vec4 fragColor;

vec3 unproject(float depth) {
    vec4 point = InverseMat * vec4(screen, depth * 2.0 - 1.0, 1.0);
    return point.xyz / point.w;
}

float hash(vec3 cell) {
    cell = fract(mod(cell, 256.0) * 0.1031);
    cell += dot(cell, cell.zyx + 31.32);
    return fract((cell.x + cell.y) * cell.z);
}

float haze(vec3 point) {
    vec3 cell = floor(point);
    vec3 f = fract(point);
    f = f * f * (3.0 - 2.0 * f);
    float low = mix(mix(hash(cell), hash(cell + vec3(1, 0, 0)), f.x), mix(hash(cell + vec3(0, 1, 0)), hash(cell + vec3(1, 1, 0)), f.x), f.y);
    float high = mix(mix(hash(cell + vec3(0, 0, 1)), hash(cell + vec3(1, 0, 1)), f.x), mix(hash(cell + vec3(0, 1, 1)), hash(cell + vec3(1, 1, 1)), f.x), f.y);
    return mix(low, high, f.z);
}

bool inside_cone(vec3 offset, vec3 axis, float slope) {
    float along = dot(offset, axis);
    return along > 0.0 && length(offset - axis * along) <= along * slope;
}

vec2 cone_span(vec3 origin, vec3 ray, vec3 apex, vec3 axis, float slope, float limit) {
    vec3 offset = origin - apex;
    float b = dot(offset, ray);
    float h = b * b - dot(offset, offset) + BeamShape.z * BeamShape.z;
    if (h <= 0.0) return vec2(1.0, 0.0);
    h = sqrt(h);
    float start = max(-b - h, 0.0);
    float stop = min(-b + h, limit);
    if (stop <= start) return vec2(1.0, 0.0);

    float m = 1.0 / (1.0 + slope * slope);
    float dv = dot(ray, axis);
    float dc = dot(offset, axis);
    float qa = dv * dv - m;
    float qb = dv * dc - m * b;
    float qc = dc * dc - m * dot(offset, offset);
    float disc = qb * qb - qa * qc;
    float first = start;
    float second = stop;
    if (disc > 0.0 && abs(qa) > 1.0e-5) {
        float root = sqrt(disc);
        float r0 = (-qb - root) / qa;
        float r1 = (-qb + root) / qa;
        first = clamp(min(r0, r1), start, stop);
        second = clamp(max(r0, r1), start, stop);
    }

    vec2 span = vec2(stop, start);
    if (inside_cone(offset + ray * (start + first) * 0.5, axis, slope) && first > start) span = vec2(min(span.x, start), max(span.y, first));
    if (inside_cone(offset + ray * (first + second) * 0.5, axis, slope) && second > first) span = vec2(min(span.x, first), max(span.y, second));
    if (inside_cone(offset + ray * (second + stop) * 0.5, axis, slope) && stop > second) span = vec2(min(span.x, second), max(span.y, stop));
    return span;
}

void scatter(vec3 origin, vec3 ray, float limit, float front, float jitter, vec4 lamp, vec4 axis, mat4 shadowMat, sampler2DShadow map, inout vec3 near, inout vec3 veiled) {
    if (lamp.w <= 0.0) return;
    vec2 span = cone_span(origin, ray, lamp.xyz - axis.xyz * axis.w, axis.xyz, BeamShape.y, limit);
    if (span.y <= span.x) return;
    float stride = (span.y - span.x) / float(STEPS);
    float weight = stride * lamp.w;
    for (int i = 0; i < STEPS; i++) {
        float travelled = span.x + (float(i) + jitter) * stride;
        vec3 point = origin + ray * travelled;
        vec3 offset = point - lamp.xyz;
        float distance = length(offset);
        float along = dot(offset, axis.xyz);
        if (along <= 0.0) continue;
        float core = length(offset - axis.xyz * along) / ((along + axis.w) * BeamShape.x);
        float amount = exp(-core * core * 1.1) * beam_falloff(distance);
        amount *= smoothstep(0.0, 0.5, along) * smoothstep(0.3, 4.0, travelled);
        if (amount <= 0.0005) continue;
        amount *= texture(map, shadow_coord(shadowMat, point));
        amount *= 0.7 + 0.6 * haze((point + NoiseOffset) * 0.5);
        vec3 light = amount * weight * exp(-Absorption * (distance + travelled));
        if (travelled > front) veiled += light;
        else near += light;
    }
}

void main() {
    vec3 origin = unproject(0.0);
    vec3 end = unproject(texture(DepthMap, gl_FragCoord.xy / ScreenSize).r);
    vec3 path = end - origin;
    float limit = length(path);
    vec3 ray = path / max(limit, 0.0001);
    float front = length(unproject(texture(FrontMap, gl_FragCoord.xy / ScreenSize).r) - origin) + 0.05;
    float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));

    vec3 near = vec3(0.0);
    vec3 veiled = vec3(0.0);
    scatter(origin, ray, limit, front, jitter, Lamp0, Beam0, ShadowMat0, ShadowMap0, near, veiled);
    scatter(origin, ray, limit, front, jitter, Lamp1, Beam1, ShadowMat1, ShadowMap1, near, veiled);
    vec3 strength = BeamColor * vec3(1.0, 1.0, 0.82) * Density * 0.15;
    vec3 light = 1.0 - exp(-near * strength);
    light += (1.0 - light) * (1.0 - exp(-veiled * strength * Veil.x)) * Veil.y;
    if (max(light.r, max(light.g, light.b)) < 0.002) discard;
    fragColor = vec4(light, 1.0);
}
