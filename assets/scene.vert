attribute vec4 path;
varying highp vec2 uv;
void main(){uv=path.xy*.5+.5;gl_Position=vec4(path.xy,0.,1.);}
