package com.jeremykenedy.koipond;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.opengl.GLSurfaceView;
import java.io.*;
import java.nio.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class PondRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private PondOptions options;
  volatile float seconds;
  volatile LiveWeather liveWeather = LiveWeather.NONE;
  private int weather;

  PondRenderer(Context context, PondOptions options) {
    this.context = context;
    this.options = options;
  }

  void changeLook(PondOptions next) {
    options = next;
    ripple = new Ripples();
    if (w > 0 && h > 0) school = new School(options, (float) w / h, rng);
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private final java.util.Random rng = new java.util.Random();
  private Ripples ripple = new Ripples();
  private final int[] textures = new int[4], frame = new int[1], depth = new int[1];
  private final float[][] water = {
    {.025f, .16f, .165f}, {.013f, .185f, .264f}, {.046f, .085f, .212f}, {.20f, .121f, .051f}
  };
  private School school;
  private int bed, fish, garden, finish, w, h, active;
  private float last, day;
  private final java.util.Map<Integer, java.util.Map<String, Integer>> uniforms =
      new java.util.HashMap<>();
  private FloatBuffer quad;
  private Mesh body, minnow, pad, flower, petal;

  private static FloatBuffer buffer(int n) {
    return ByteBuffer.allocateDirect(n * 16).order(ByteOrder.nativeOrder()).asFloatBuffer();
  }

  private static final class Mesh {
    final FloatBuffer vertices;
    final ShortBuffer indices;

    Mesh(int triangles) {
      vertices = buffer(triangles * 2);
      indices =
          ByteBuffer.allocateDirect(triangles * 6).order(ByteOrder.nativeOrder()).asShortBuffer();
    }

    void add(int m, int n, int kind, int side) {
      int first = vertices.position() / 4;
      for (int i = 0; i <= m; i++)
        for (int j = 0; j <= n; j++) {
          vertices.put(i / (float) m).put(j * 2f / n - 1).put(kind).put(side);
          if (i == m || j == n) continue;
          int a = first + i * (n + 1) + j, b = a + n + 1;
          indices.put((short) a).put((short) b).put((short) (a + 1));
          indices.put((short) (a + 1)).put((short) b).put((short) (b + 1));
        }
    }
  }

  private static void draw(Mesh mesh) {
    int count = mesh.indices.position();
    mesh.indices.position(0);
    mesh.vertices.position(0);
    glVertexAttribPointer(0, 4, GL_FLOAT, false, 0, mesh.vertices);
    glDrawElements(GL_TRIANGLES, count, GL_UNSIGNED_SHORT, mesh.indices);
    mesh.indices.position(count);
  }

  private static Mesh fishMesh(int scale) {
    Mesh b = new Mesh(scale == 1 ? 500 : 3000);
    b.add(12 * scale, 5 * scale, 0, 0);
    b.add(4 * scale, 6 * scale, 1, 0);
    for (int side : new int[] {-1, 1}) {
      b.add(3 * scale, 4 * scale, 2, side);
      b.add(3 * scale, 4 * scale, 3, side);
      b.add(2, 12, 5, side);
      if (scale > 1) b.add(6, 1, 6, side);
    }
    b.add(9 * scale, 3, 4, 0);
    return b;
  }

  private int uniform(String name) {
    java.util.Map<String, Integer> map = uniforms.get(active);
    Integer u = map.get(name);
    if (u == null) {
      u = glGetUniformLocation(active, name);
      map.put(name, u);
    }
    return u;
  }

  private void val(String name, float v) {
    glUniform1f(uniform(name), v);
  }

  private int link(String vertex, String fragment) {
    int p = glCreateProgram(),
        vs = shader(GL_VERTEX_SHADER, vertex),
        fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "path");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] ok = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, ok, 0);
    if (ok[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    active = p;
    uniforms.put(p, new java.util.HashMap<>());
    glUseProgram(p);
    int unit = 0;
    for (String s : new String[] {"bed", "waves", "rings", "pond"}) glUniform1i(uniform(s), unit++);
    return p;
  }

  private void bind(int i) {
    glActiveTexture(GL_TEXTURE0 + i);
    glBindTexture(GL_TEXTURE_2D, textures[i]);
  }

  private void load(int i, String file) {
    bind(i);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, i == 1 ? GL_REPEAT : GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, i == 1 ? GL_REPEAT : GL_CLAMP_TO_EDGE);
    if (i == 2)
      glTexImage2D(
          GL_TEXTURE_2D,
          0,
          GL_RGB,
          Ripples.W,
          Ripples.H,
          0,
          GL_RGB,
          GL_UNSIGNED_BYTE,
          ripple.pixels);
    if (file == null) return;
    try (InputStream in = context.getAssets().open(file)) {
      android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
      o.inPremultiplied = false;
      android.graphics.Bitmap img = android.graphics.BitmapFactory.decodeStream(in, null, o);
      android.opengl.GLUtils.texImage2D(GL_TEXTURE_2D, 0, img, 0);
      img.recycle();
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
    uniforms.clear();
    bed = link("scene.vert", "bed.frag");
    fish = link("fish.vert", "fish.frag");
    garden = link("garden.vert", "garden.frag");
    finish = link("scene.vert", "scene.frag");
    glEnableVertexAttribArray(0);
    glGenTextures(4, textures, 0);
    load(0, "riverbed.jpg");
    load(1, "surface.png");
    load(2, null);
    load(3, null);
    glGenFramebuffers(1, frame, 0);
    glGenRenderbuffers(1, depth, 0);
    quad = buffer(6);
    for (int corner : new int[] {0, 1, 2, 2, 1, 3})
      quad.put((corner % 2) * 2 - 1).put((corner / 2) * 2 - 1).put(0).put(0);
    body = fishMesh(3);
    minnow = fishMesh(1);
    pad = new Mesh(1100);
    pad.add(6, 88, 0, 0);
    flower = new Mesh(2600);
    for (int i = 1; i <= 27; i++) flower.add(8, 6, i, 0);
    petal = new Mesh(100);
    petal.add(8, 6, 1, 0);
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int width, int height) {
    w = width;
    h = height;
    school = new School(options, (float) w / h, rng);
    glViewport(0, 0, w, h);
    bind(3);
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, null);
    glBindFramebuffer(GL_FRAMEBUFFER, frame[0]);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, textures[3], 0);
    glBindRenderbuffer(GL_RENDERBUFFER, depth[0]);
    glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT16, w, h);
    glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depth[0]);
    if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE)
      throw new IllegalStateException("Pond framebuffer incomplete");
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
  }

  private void use(int p) {
    glUseProgram(p);
    active = p;
    val("width", school.width);
    val("t", school.time);
    val("daylight", day);
    glUniform3fv(uniform("water"), 1, water[options.water], 0);
    val("clarity", options.clarity);
    val("haze", weather == 1 ? 1 : weather == 4 ? .4f : 0);
    val("motion", options.motion);
    val("rippleMode", options.ripples);
    val("brightness", options.brightness);

    float warmth = 1 - Math.abs(day * 2 - 1);
    float overcast = weather >= 2 ? .78f : 1;
    glUniform3f(
        uniform("light"),
        (.36f + .71f * day + .53f * warmth) * overcast,
        (.54f + .49f * day) * overcast,
        (.84f + .15f * day - .36f * warmth) * overcast);
    val("caustic", options.light * (.15f + .85f * day) * overcast);
  }

  private void draw(FloatBuffer b) {
    int count = b.position() / 4;
    b.position(0);
    glVertexAttribPointer(0, 4, GL_FLOAT, false, 0, b);
    glDrawArrays(GL_TRIANGLES, 0, count);
    b.position(count * 4);
  }

  private void swim(boolean shadow) {
    val("shade", shadow ? 1 : 0);
    for (School.Fish f : school.fish) {
      glUniform4f(uniform("pose"), f.x, f.y, f.heading, f.length);
      glUniform4f(uniform("action"), f.phase, f.turn, f.depth, f.gait);
      glUniform2f(uniform("breed"), f.type, f.seed);
      draw(shadow || f.type >= 6 ? minnow : body);
    }
  }

  void point(float fx, float fy) {
    if (school != null && options.ripples > 0) ripple.hit(fx, fy, 120);
  }

  void gather(float fx, float fy) {
    if (school == null) return;
    school.feed(fx * school.width, fy);
    if (options.ripples > 0) ripple.hit(fx, fy, 440);
  }

  private final float[] groupX = {.127f, .915f, .026f, .838f};
  private final float[] groupY = {.87f, .15f, .082f, .965f};

  private void plants() {
    use(garden);
    float t = school.time;
    if (options.lilies) {
      for (int i = 0; i < options.leaves + 2; i++) {
        float cx = groupX[i] * school.width, cy = groupY[i];
        for (int j = 0; j < 8 - i; j++) {
          float a = i * 8.4f + j * 2.4f;
          float r = .061f + .022f * (float) Math.sin(a * 1.72);
          float x = cx + (.126f + .043f * (j % 3)) * (float) Math.cos(a),
              y = cy + .127f * (float) Math.sin(a);
          glUniform4f(uniform("pose"), x, y, a, r);
          draw(pad);
        }
        if (options.flowers != 0 && i != 2) {
          val("pink", options.flowers == 2 || options.flowers == 3 && i % 2 == 1 ? 0 : 1);
          glUniform4f(uniform("pose"), cx, cy, i * 2, .081f - .014f * i);
          draw(flower);
        }
      }
    }
    val("pink", 1);
    for (int i = 0; i < options.petals * 13; i++) {
      float x = (i * .618f + t * (.005f + .001f * (i % 4))) % 1;
      float y = (i * .415f + 1 + .063f * (float) Math.sin(t * .14f + i)) % 1;
      glUniform4f(uniform("pose"), school.width * x, y, i * 10 + t * .12f, .019f);
      draw(petal);
    }
  }

  private final java.util.Calendar clock = java.util.Calendar.getInstance();

  @Override
  public void onDrawFrame(GL10 gl) {
    float now = seconds, dt = Math.min(.08f, now - last) * options.speed;
    last = now;
    long wallTime = System.currentTimeMillis();
    clock.setTimeInMillis(wallTime);
    LiveWeather currentWeather = liveWeather;
    weather = currentWeather.surface(options.weather, wallTime);
    day =
        options.sunlight(
            clock.get(java.util.Calendar.HOUR_OF_DAY) + clock.get(java.util.Calendar.MINUTE) / 60f);
    day = currentWeather.sunlight(day, wallTime);
    school.step(dt);
    if (options.ripples > 0) {
      ripple.update(dt, school, weather);
      bind(2);
      glTexSubImage2D(
          GL_TEXTURE_2D, 0, 0, 0, Ripples.W, Ripples.H, GL_RGB, GL_UNSIGNED_BYTE, ripple.pixels);
    }
    glBindFramebuffer(GL_FRAMEBUFFER, frame[0]);
    glClear(GL_DEPTH_BUFFER_BIT);
    use(bed);
    draw(quad);
    glEnable(GL_BLEND);
    use(fish);
    swim(true);
    glEnable(GL_DEPTH_TEST);
    swim(false);
    glDisable(GL_BLEND);
    glClear(GL_DEPTH_BUFFER_BIT);
    plants();
    glDisable(GL_DEPTH_TEST);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    use(finish);
    draw(quad);
  }
}
