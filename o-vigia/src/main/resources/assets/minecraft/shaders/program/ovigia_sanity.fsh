#version 150
uniform sampler2D DiffuseSampler;
uniform float Strength;
uniform float Clock;
in vec2 texCoord;
out vec4 fragColor;
void main() {
    float amount = clamp(Strength, 0.0, 1.0);
    vec2 tremor = vec2(sin(Clock * 23.0) + 0.35 * sin(Clock * 41.0),
                      cos(Clock * 19.0) + 0.35 * sin(Clock * 37.0)) * 0.0018 * amount;
    vec2 uv = clamp(texCoord + tremor, vec2(0.003), vec2(0.997));
    vec4 original = texture(DiffuseSampler, uv);
    float gray = dot(original.rgb, vec3(0.2126, 0.7152, 0.0722));
    fragColor = vec4(mix(original.rgb, vec3(gray), amount * 0.75), original.a);
}
