#version 150

const float FRONT_BIAS = 0.000001;

uniform sampler2D TerrainMap;
uniform sampler2D FrontMap;
uniform mat4 InverseMat;
uniform vec2 ScreenSize;
uniform vec3 Origin;
uniform vec3 GridOffset;
uniform vec3 Wave;
uniform vec4 Hull;
uniform float EntityPass;

in vec2 screen;

out vec4 fragColor;

vec3 unproject(float depth) {
    vec4 point = InverseMat * vec4(screen, depth * 2.0 - 1.0, 1.0);
    return point.xyz / point.w;
}

vec3 grid_lines(vec3 point, vec3 footprint, float thickness) {
    vec3 gap = abs(fract(point + 0.5) - 0.5);
    vec3 edge = max(vec3(thickness), footprint * 0.5);
    return (1.0 - smoothstep(edge, edge + footprint, gap)) * (1.0 - smoothstep(0.2, 0.55, footprint));
}

void main() {
    vec2 texel = gl_FragCoord.xy / ScreenSize;
    float terrain = texture(TerrainMap, texel).r;
    float front = texture(FrontMap, texel).r;
    bool entity = EntityPass > 0.5;
    float depth = entity ? front : terrain;
    vec3 point = unproject(depth);
    vec3 across = dFdx(point);
    vec3 upward = dFdy(point);
    vec3 footprint = max(abs(across) + abs(upward), vec3(0.0001));
    float distance = length(point - Origin);
    float behind = Wave.x - distance;
    if (depth >= 1.0 || behind < 0.0 || distance > Wave.y) discard;
    if ((front < terrain - FRONT_BIAS) != entity) discard;
    if (entity && length(point - Hull.xyz) < Hull.w) discard;

    vec3 normal = normalize(cross(across, upward) + vec3(0.0, 0.0000001, 0.0));
    if (dot(normal, point) > 0.0) normal = -normal;
    vec3 facing = abs(normal);
    vec3 tangent = 1.0 - step(0.5, facing);
    float flatFace = step(0.95, max(facing.x, max(facing.y, facing.z)));

    vec3 world = point + GridOffset;
    vec3 fine = grid_lines(world, footprint, 0.03) * tangent;
    vec3 wide = grid_lines(world * 0.25, footprint * 0.25, 0.015) * tangent;
    float grid = max(max(fine.x, max(fine.y, fine.z)) * 0.55, max(wide.x, max(wide.y, wide.z))) * flatFace;

    float rim = 1.0 - smoothstep(Wave.y * 0.8, Wave.y, distance);
    float relief = facing.y * (normal.y > 0.0 ? 1.0 : 0.3) + facing.x * 0.6 + facing.z * 0.42;
    float crest = exp(-behind * 0.7);
    float wake = exp(-behind * 0.07);
    float ripple = pow(0.5 + 0.5 * cos(behind * 1.3), 10.0) * exp(-behind * 0.12);

    if (entity) {
        float bands = grid_lines(world * 5.0, footprint * 5.0, 0.14).y;
        float echo = crest + 0.38 + relief * 0.22 + bands * 0.25;
        vec3 heat = mix(vec3(1.0, 0.62, 0.16), vec3(1.0, 0.97, 0.85), crest * 0.8);
        fragColor = vec4(heat * (0.55 + 0.45 * relief), clamp(echo, 0.0, 0.92) * rim * Wave.z);
        return;
    }

    float glow = crest + ripple * 0.3 + grid * (0.3 + 0.45 * wake) + relief * (0.14 + 0.2 * wake);
    vec3 tint = mix(vec3(0.35, 1.0, 0.92), vec3(0.08, 0.45, 1.0), smoothstep(0.0, Wave.y * 0.8, distance));
    vec3 color = mix(tint, vec3(0.9, 1.0, 1.0), crest * 0.7);
    fragColor = vec4(color, clamp(glow, 0.0, 1.0) * rim * Wave.z);
}
