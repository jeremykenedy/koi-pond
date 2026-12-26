precision mediump float;
uniform sampler2D waves;
uniform vec3 light;
uniform vec3 water;
uniform highp vec4 action;
uniform vec2 breed;
uniform highp float shade;
uniform highp float t;
uniform float caustic;
varying vec4 skin;
varying vec3 normal;
varying vec2 world;
void main(){
 float s=skin.x,u=skin.y,k=skin.z,depth=action.z,v=breed.x;
 if(shade>.5){gl_FragColor=vec4(.001,.009,.018,.24+.28*depth);return;}
 vec3 n=normalize(normal);
 vec2 p=vec2(s,u*.116);
 vec4 noise=texture2D(waves,p*.78+fract(breed.y*.213));
 vec4 sun=texture2D(waves,world*1.32+vec2(.011*t,.019*t));
 float scales=0.;
 vec3 ivory=vec3(.97,.922,.81);
 vec3 gold=vec3(1.,.62,.074);
 vec3 red=vec3(.98,.123,.031);
 vec3 ink=vec3(.025,.028,.045);
 vec3 body=ivory;
 float alpha=1.;
 if(k<.5){
   float patch=noise.a+.13*noise.r+.07*noise.g;
   if(v<2.5)body=mix(ivory,red,smoothstep(.577,.60,patch));
   if(v>1.5 && v<2.5)body=mix(body,ink,smoothstep(.605,.65,noise.b+.22*noise.g));
   if(v>2.5 && v<3.5)body=gold+vec3(.04,.19,.09)*(noise.a-.4);
   if(v>3.5 && v<4.5)body=vec3(.86,.918,1.);
   if(v>4.5 && v<5.5)body=mix(red,ivory,smoothstep(.059,.064,length(p-vec2(.138,0.))+.012*(noise.r-.5)));
   if(v>5.5)body=v>7.5?ink:(v>6.5?gold:vec3(.56,.81,.855));
   vec2 cells=p*vec2(29.,38.);
   cells.x+=.5*mod(floor(cells.y),2.);
   vec2 q=fract(cells)-.5;
   float ridge=q.x+.73*q.y*q.y;
   scales=smoothstep(.21,.29,s)*(smoothstep(.24,.43,ridge)-.57*smoothstep(.45,.53,ridge));
   float gill=s-.22+.06*u*u;
   body*=1.-.34*exp(-abs(gill)*160.)*smoothstep(.24,.77,abs(u));
   body*=.9+.13*noise.g+.205*scales;
 }else if(k>5.5){body=vec3(.92,.7,.47);alpha=.74;}else if(k>4.5){
   body=skin.w<.66?ink:gold;
   if(length(vec2(s-.117,abs(u)*.01-.003))<.002)body=vec3(1.);
 }else{
   float ribs=.5+.5*cos(u*(k>3.5?7.:36.)+skin.w*1.7);
   body=mix(ivory,gold,v==3.? .69:.09);
   alpha=(.37+.4*ribs+.12*(1.-skin.w));
   if(k>3.5)alpha*=.56;
 }
 float lambert=max(0.,dot(n,normalize(vec3(-.5,.5,.82))));
 float glint=pow(max(0.,dot(n,normalize(vec3(-.24,.18,1.)))),30.);
 vec3 color=body*(.47+.54*lambert)+glint*(.166+.19*scales);
 color*=1.+caustic*.28*sun.b;
 color=mix(color,water,.075+.63*depth);
 gl_FragColor=vec4(color*light,alpha);
}
