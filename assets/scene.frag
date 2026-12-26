precision mediump float;
varying highp vec2 uv;
uniform highp float t;
uniform sampler2D pond,waves,rings;
uniform vec3 light;
uniform float motion, haze, brightness, daylight, width, rippleMode;
void main(){
 vec2 p=uv*vec2(1.77,1.);
 if(rippleMode>0.) p=uv*vec2(width,1.);
 vec4 a=texture2D(waves,p*.83+vec2(.009*t,.021*t));
 vec4 b=texture2D(waves,p*vec2(1.85,2.46)+vec2(-.021*t,.016*t)+.08*a.rg);
 vec2 w=texture2D(rings,uv).rg*2.-1.;
 if(rippleMode>0.) w=(texture2D(rings,uv).rg*255.-128.)/128.;
 vec2 slope=(a.rg*.65+b.rg*.35-.5)*motion+w;
 vec3 c=texture2D(pond,uv+slope*vec2(.009,.013)).rgb;
 vec2 center=p-vec2(.575,.74)+slope*.224;
 if(rippleMode>0.) center=p-vec2(width*.325,.74)+slope*.224;
 float glow=1./(1.+dot(center,center)*16.);
 float crown=clamp((a.a*.67+b.a*.33-.49)*5.,0.,1.);
 vec3 sky=mix(vec3(.31,.54,.94),vec3(.89,.99,1.),daylight);
 c+=sky*((.026+.155*glow)*crown+glow*glow*.114);
 c+=sky*pow(clamp(.4+glow*.31+dot(slope,vec2(-.82,1.)),0.,1.),16.)*.57;
 c+=sky*.34*length(w);
 c=mix(c,sky,haze*(.08+.6*a.a*a.a+.22*b.a));
 c*=1.05-.81*dot(uv-.5,uv-.5);
 gl_FragColor=vec4(c*brightness,1.);
}
