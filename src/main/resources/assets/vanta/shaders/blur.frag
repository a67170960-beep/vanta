#version 120
uniform sampler2D t; uniform vec2 res; uniform float radius; varying vec2 uv;
void main(){
  vec2 px=radius/res; vec4 c=texture2D(t,uv)*0.227027;
  c+=texture2D(t,uv+vec2(px.x,0.))*0.194595; c+=texture2D(t,uv-vec2(px.x,0.))*0.194595;
  c+=texture2D(t,uv+vec2(0.,px.y))*0.121622; c+=texture2D(t,uv-vec2(0.,px.y))*0.121622;
  c+=texture2D(t,uv+vec2(px.x,px.y))*0.054054; c+=texture2D(t,uv-vec2(px.x,px.y))*0.054054;
  c+=texture2D(t,uv+vec2(px.x,-px.y))*0.054054; c+=texture2D(t,uv-vec2(px.x,-px.y))*0.054054;
  gl_FragColor=c;
}
