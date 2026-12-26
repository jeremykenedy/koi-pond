precision highp float;
attribute vec4 path;
uniform vec4 pose;
uniform vec4 action;
uniform float width;
uniform float shade;
varying mediump vec4 skin;
varying mediump vec3 normal;
varying mediump vec2 world;
const float PI=3.14159265;
float radius(float s){
 return .106*pow(max(.0001,sin(PI*pow(max(0.,s),.7))),.56)*(1.-.54*s)+.009;
}
void main(){
 float s=path.x, u=path.y, kind=path.z, side=path.w;
 float ph=action.x, curl=action.y, depth=action.z, gait=action.w;
 float y,z; vec3 n;
 if(kind<.5){
   float angle=u*1.64;
   float r=radius(s);
   y=r*sin(angle);
   z=r*1.14*cos(angle);
   n=normalize(vec3((radius(s-.003)-radius(s+.003))*166.,sin(angle),cos(angle)));
 }else if(kind<1.5){
   float fan=abs(u);
   s=.935+s*(.22+.113*fan-.028*pow(fan,8.));
   y=u*(.014+.46*(s-.935))*(.86+.14*sin(ph));
   z=.007*cos(u*15.)+.017*sin(s*15.-ph);
   n=normalize(vec3(.1,.34*cos(u*32.),1.));
 }else if(kind<3.5){
   float v=(u+1.)*.5;
   float end=kind<2.5?1.:.63;
   float flare=1.+.18*cos(ph+side);
   float q=sin(v*PI);
   y=side*(.032+end*s*(.087+.055*q)*flare);
   z=.009*s*sin(9.*s-ph)+.009*cos(u*3.);
   s=(kind<2.5?.245:.60)+end*(v*.105+s*(.019+.154*v+.028*q));
   n=normalize(vec3(.2,.28*side*cos(u*17.),1.));
 }else if(kind<4.5){
   s=.32+.48*s;
   y=.011*u+.013*sin(ph-7.*s);
   z=radius(s)*1.13+.013*(1.-abs(u));
   n=normalize(vec3(.1,u*.7,1.));
 }else if(kind<5.5){
   float a=u*PI;
   y=side*(.064+.010*s*cos(a));z=.05+.01*sqrt(max(0.,1.-s*s));
   s=.12+.012*s*sin(a);
   n=vec3(0.,0.,1.);
 }else{
   y=side*(.029+.045*s+.003*u*(1.-s)+.009*s*sin(ph+s*2.));
   s=.033+.064*s*s; z=.024; n=vec3(0.,0.,1.);
 }
 float along=s-.3;
 float bend=along*along*(.074+.099*gait)*sin(6.2*s-ph)+clamp(curl,-1.,1.)*along*along*.20;
 vec2 direction=vec2(cos(pose.z),sin(pose.z));
 vec2 across=vec2(-direction.y,direction.x);
 vec2 pos=pose.xy+pose.w*((.38-s+.018*bend)*direction+(y+bend)*across);
 pos+=shade*vec2(.034,-.058)*(1.18-depth);
 world=pos;
 normal=vec3(-direction*n.x+across*n.y,n.z);
 skin=vec4(s,u,kind,path.x);
 gl_Position=vec4(pos*2./vec2(width,1.)-1.,.78*depth+pose.w*(-z*.8+.004*kind-.01*step(3.5,kind)-.04*step(4.5,kind)),1.);
}
