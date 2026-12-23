#version 150

uniform sampler2D Sampler0;

in vec2 texCoord;
flat in float smoothAlpha;

out vec4 fragColor;

void main() {
    if (textureLod(Sampler0, texCoord, 0.0).a < mix(0.1, 0.5, smoothAlpha)) discard;
    fragColor = vec4(1.0);
}
