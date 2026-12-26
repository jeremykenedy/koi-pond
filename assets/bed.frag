precision mediump float;
varying highp vec2 uv;
uniform sampler2D bed;
uniform sampler2D waves;
uniform highp float t;
uniform vec3 water;
uniform vec3 light;
uniform float clarity;
uniform float caustic;
void main(){
 vec2 p=uv*vec2(2.4,1.35);
 vec4 a=texture2D(waves,p+vec2(t*.011,0.));
 vec4 b=texture2D(waves,p*1.27+vec2(.07,-t*.014)+(a.rg-.5)*.034);
 vec3 rock=texture2D(bed,vec2(uv.x,1.-uv.y)+(b.rg-.5)*.004).rgb;
 vec2 edge=uv-.5;
 float pool=clamp(1.17-2.7*dot(edge,edge),0.,1.);
 vec3 base=water*(.49+.49*pool)+rock*clarity*(.35+pool)*(.3+water*2.2);
 base+=caustic*pool*(.015+base)*(.54*a.b+.58*b.b+1.3*a.b*b.b);
 gl_FragColor=vec4(base*light,1.);
}
