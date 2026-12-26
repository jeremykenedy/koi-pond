precision mediump float;
uniform vec3 light;
uniform sampler2D waves;
uniform float pink;
varying vec4 leaf;
varying vec3 normal;
void main(){
 float r=leaf.x,a=leaf.y,p=leaf.z;
 float sun=dot(normal,vec3(-.4,.54,.72));
 vec4 variation=texture2D(waves,leaf.xy*vec2(.27,.46));
 vec3 c;
 if(p<.5){
   float v=abs(fract(a*8.+.01*sin(r*10.))-.5)*r;
   float vein=1.-smoothstep(.002,.021,v);
   float ribs=sin(a*156.+variation.r*2.3)*.025;
   c=mix(vec3(.025,.15,.093),vec3(.35,.52,.13),.13+.48*r+.35*(variation.a-.5)+ribs);
   c+=vec3(.14,.14,.03)*vein*(1.-r*.66)+vec3(.16,.15,.008)*smoothstep(.97,1.,r);
   c*=.84+.32*variation.g;
 }else{
   vec3 tint=mix(vec3(.79,.81,.98),vec3(.91,.14,.39),pink);
   c=mix(tint,vec3(1.,.93,.85),clamp(.96-.7*r+.17*abs(a)+.05*cos(a*21.),0.,1.));
   c*=.68+.33*r+.06*floor((p-1.)/9.);
   if(r<.22 && p>18.) c=vec3(1.,.64+.25*variation.g,.082);
 }
 gl_FragColor=vec4(c*(.58+sun*.63)*light,1.);
}
