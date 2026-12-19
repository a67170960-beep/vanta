#version 120
uniform sampler2D t; uniform vec2 res; uniform float radius; uniform vec4 tint; varying vec2 uv;
void main(){
  vec2 px=radius/res;
  vec4 c=texture2D(t,uv)*0.3+texture2D(t,uv+vec2(px.x,0.))*0.15+texture2D(t,uv-vec2(px.x,0.))*0.15+texture2D(t,uv+vec2(0.,px.y))*0.15+texture2D(t,uv-vec2(0.,px.y))*0.15;
  vec3 col=mix(c.rgb,tint.rgb,tint.a);
  gl_FragColor=vec4(col,1.0);
}
