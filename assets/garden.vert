precision highp float;
attribute vec4 path;
uniform vec4 pose;
uniform float width,t;
varying mediump vec4 leaf;
varying mediump vec3 normal;
void main(){
 float r=path.x, a=path.y, petal=path.z;
 float phase=pose.z+t*.066;
 float angle=phase+.056*sin(t*.54+pose.x*34.);
 vec2 off;
 float z=0.;
 if(petal<.5){
  angle+=a*2.97;
  float edge=1.+.023*sin(17.*angle)+.018*cos(11.*a)+.05*cos(5.*angle);
  off=vec2(cos(angle),sin(angle))*edge*r;
  z=.11*r*r+.04*r*sin(7.*angle);
  normal=normalize(vec3(-off*.42+vec2(.15*cos(12.*a),.09*sin(24.*a)),1.));
 }else{
  float band=floor((petal-1.)/9.);
  angle+=petal*2.39996;
  float lengthScale=1.-.27*band;
  float w=(.03+.18*pow(max(0.,sin(3.14159*pow(r,.84))),.76))*a*lengthScale;
  vec2 e=vec2(cos(angle),sin(angle));
  off=e*(.03+r*lengthScale)+vec2(-e.y,e.x)*w;
  z=.18*(1.+band)+r*r*.24+a*a*.048;
  normal=normalize(vec3(-e*(r*.76+.04*band)+vec2(e.y,-e.x)*a*.64,1.));
 }
 vec2 pos=pose.xy+off*pose.w+vec2(.005*cos(pose.z+t*.32),.006*sin(pose.z+t*.37));
 gl_Position=vec4(pos*2./vec2(width,1.)-1.,.12-.32*z,1.);
 leaf=path;
}
