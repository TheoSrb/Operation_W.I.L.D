#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;

out vec3 position;
out vec2 texCoord;
out vec3 tint;
out vec3 existing;
flat out vec3 normal;
flat out float smoothAlpha;

void main() {
    position = Position + ChunkOffset;
    gl_Position = ProjMat * ModelViewMat * vec4(position, 1.0);
    texCoord = UV0;
    tint = Color.rgb;
    smoothAlpha = Color.a;
    normal = Normal;
    existing = texture(Sampler2, clamp(vec2(UV2) / 256.0, vec2(0.5 / 16.0), vec2(15.5 / 16.0))).rgb;
}
