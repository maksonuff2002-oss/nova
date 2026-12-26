#version 150

in vec2 local;
in vec4 vertexColor;

uniform vec2 HalfSize;
uniform float Radius;
uniform float Softness;
uniform float Thickness;

out vec4 fragColor;

void main() {
    vec2 q = abs(local) - HalfSize + Radius;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - Radius;
    float alpha;
    if (Softness > 0.0) {
        alpha = 1.0 - smoothstep(-Softness, Softness, d);
    } else {
        if (Thickness > 0.0) d = abs(d + Thickness * 0.5) - Thickness * 0.5;
        alpha = clamp(0.5 - d / max(fwidth(d), 0.0001), 0.0, 1.0);
    }
    if (alpha <= 0.0) discard;
    fragColor = vec4(vertexColor.rgb, vertexColor.a * alpha);
}
