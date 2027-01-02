package com.lukagejak.horizon;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.MotionEvent;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.EGL14;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.view.Surface;
import android.view.TextureView;
import android.util.Log;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Lightweight animated Minecraft-style 3D player preview using OpenGL ES 2.0. */
public final class Steve3DView extends TextureView implements TextureView.SurfaceTextureListener {
    private final PlayerRenderer player;
    private RenderThread renderThread;
    private volatile boolean resumed = true;

    public Steve3DView(Context context) {
        super(context);
        setOpaque(false);
        setAlpha(1f);
        player = new PlayerRenderer();
        setSurfaceTextureListener(this);
    }

    public void setSkinPath(String path) { player.skinPath=path; player.reload=true; }
    public void onPause() { resumed=false; }
    public void onResume() { resumed=true; }
    private float lastX,lastY;
    private boolean dragging;
    @Override public boolean onTouchEvent(MotionEvent event) {
        switch(event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: lastX=event.getX(); lastY=event.getY(); dragging=true; return true;
            case MotionEvent.ACTION_MOVE:
                if(dragging) { player.rotateBy((event.getX()-lastX)*.55f,(event.getY()-lastY)*.45f); lastX=event.getX(); lastY=event.getY(); }
                return true;
            case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL: dragging=false; performClick(); return true;
            default: return true;
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}

    @Override public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture texture,int width,int height) {
        renderThread=new RenderThread(texture,width,height,player); renderThread.start();
    }
    @Override public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture texture,int width,int height) {
        if(renderThread!=null) renderThread.resize(width,height);
    }
    @Override public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture texture) {
        RenderThread t=renderThread; renderThread=null;
        if(t!=null) { t.finish(); try { t.join(1500); } catch(InterruptedException e) { Thread.currentThread().interrupt(); } }
        return true;
    }
    @Override public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture texture) {}

    private static final class RenderThread extends Thread {
        private final android.graphics.SurfaceTexture texture;
        private final PlayerRenderer renderer;
        private volatile boolean running=true;
        private volatile int width,height;
        RenderThread(android.graphics.SurfaceTexture texture,int width,int height,PlayerRenderer renderer) {
            super("TURBO-Steve-TextureRenderer"); this.texture=texture; this.width=width; this.height=height; this.renderer=renderer;
        }
        void resize(int w,int h){width=w;height=h;}
        void finish(){running=false;interrupt();}
        @Override public void run() {
            EGLDisplay display=EGL14.EGL_NO_DISPLAY; EGLContext context=EGL14.EGL_NO_CONTEXT; EGLSurface surface=EGL14.EGL_NO_SURFACE;
            try {
                display=EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
                int[] versions=new int[2];
                if(display==EGL14.EGL_NO_DISPLAY||!EGL14.eglInitialize(display,versions,0,versions,1)) throw new RuntimeException("EGL initialize failed");
                int[] attrs={EGL14.EGL_RED_SIZE,8,EGL14.EGL_GREEN_SIZE,8,EGL14.EGL_BLUE_SIZE,8,EGL14.EGL_ALPHA_SIZE,8,EGL14.EGL_DEPTH_SIZE,16,EGL14.EGL_RENDERABLE_TYPE,4,EGL14.EGL_NONE};
                android.opengl.EGLConfig[] configs=new android.opengl.EGLConfig[1]; int[] count=new int[1];
                if(!EGL14.eglChooseConfig(display,attrs,0,configs,0,1,count,0)||count[0]==0) throw new RuntimeException("No translucent EGL config");
                int[] ctxAttrs={EGL14.EGL_CONTEXT_CLIENT_VERSION,2,EGL14.EGL_NONE};
                context=EGL14.eglCreateContext(display,configs[0],EGL14.EGL_NO_CONTEXT,ctxAttrs,0);
                int[] winAttrs={EGL14.EGL_NONE};
                surface=EGL14.eglCreateWindowSurface(display,configs[0],texture,winAttrs,0);
                if(context==EGL14.EGL_NO_CONTEXT||surface==EGL14.EGL_NO_SURFACE||!EGL14.eglMakeCurrent(display,surface,surface,context)) throw new RuntimeException("EGL surface creation failed");
                renderer.onSurfaceCreated(null,null);
                renderer.onSurfaceChanged(null,Math.max(1,width),Math.max(1,height));
                while(running) {
                    if(width>0&&height>0) {
                        GLES20.glViewport(0,0,width,height);
                        renderer.onDrawFrame(null);
                        if(!EGL14.eglSwapBuffers(display,surface)) throw new RuntimeException("EGL swap failed: 0x"+Integer.toHexString(EGL14.eglGetError()));
                    }
                    try { Thread.sleep(16); } catch(InterruptedException ignored) {}
                }
            } catch(Throwable e) { Log.e("TURBO","Transparent Steve renderer stopped",e); }
            finally {
                if(display!=EGL14.EGL_NO_DISPLAY) {
                    EGL14.eglMakeCurrent(display,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_CONTEXT);
                    if(surface!=EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display,surface);
                    if(context!=EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display,context);
                    EGL14.eglTerminate(display);
                }
            }
        }
    }

    private static final class PlayerRenderer implements GLSurfaceView.Renderer {
        private static final String VS="attribute vec3 aPos;attribute vec2 aUv;uniform mat4 uMvp;varying vec2 vUv;void main(){gl_Position=uMvp*vec4(aPos,1.0);vUv=aUv;}";
        private static final String FS="precision mediump float;uniform sampler2D uTex;varying vec2 vUv;void main(){gl_FragColor=texture2D(uTex,vUv);}";
        private int program,texture;
        private int posLoc,uvLoc,mvpLoc,texLoc;
        private FloatBuffer vertices=ByteBuffer.allocateDirect(180*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        private float[] projection=new float[16],view=new float[16],model=new float[16],mvp=new float[16],tmp=new float[16];
        volatile String skinPath;
        volatile boolean reload=true;
        volatile float touchYaw=0f,touchPitch=0f;
        void rotateBy(float dx,float dy){touchYaw+=dx;touchPitch=Math.max(-65f,Math.min(65f,touchPitch+dy));}
        private long start;

        @Override public void onSurfaceCreated(GL10 gl,EGLConfig cfg){
            GLES20.glClearColor(0,0,0,0);GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glEnable(GLES20.GL_BLEND);GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA,GLES20.GL_ONE_MINUS_SRC_ALPHA);
            int v=shader(GLES20.GL_VERTEX_SHADER,VS),f=shader(GLES20.GL_FRAGMENT_SHADER,FS);
            program=GLES20.glCreateProgram();GLES20.glAttachShader(program,v);GLES20.glAttachShader(program,f);GLES20.glLinkProgram(program);
            int[] linked=new int[1]; GLES20.glGetProgramiv(program,GLES20.GL_LINK_STATUS,linked,0);
            if(linked[0]==0){String log=GLES20.glGetProgramInfoLog(program);GLES20.glDeleteProgram(program);throw new IllegalStateException("Program link failed: "+log);}
            GLES20.glDeleteShader(v); GLES20.glDeleteShader(f);
            posLoc=GLES20.glGetAttribLocation(program,"aPos");uvLoc=GLES20.glGetAttribLocation(program,"aUv");
            mvpLoc=GLES20.glGetUniformLocation(program,"uMvp");texLoc=GLES20.glGetUniformLocation(program,"uTex");
            texture=makeTexture();
            start=System.currentTimeMillis();
        }
        private int shader(int type,String src){
            int s=GLES20.glCreateShader(type); GLES20.glShaderSource(s,src); GLES20.glCompileShader(s);
            int[] ok=new int[1]; GLES20.glGetShaderiv(s,GLES20.GL_COMPILE_STATUS,ok,0);
            if(ok[0]==0){String log=GLES20.glGetShaderInfoLog(s);GLES20.glDeleteShader(s);throw new IllegalStateException("Shader compile failed: "+log);}
            return s;
        }
        private int makeTexture(){
            int[] ids=new int[1];GLES20.glGenTextures(1,ids,0);texture=ids[0];GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texture);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_NEAREST);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_NEAREST);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);
            uploadSkin();return ids[0];
        }
        private boolean legacySkin;
        private void uploadSkin(){
            Bitmap bmp=null;
            try{
                if(skinPath!=null&&new File(skinPath).isFile()){
                    BitmapFactory.Options bounds=new BitmapFactory.Options(); bounds.inJustDecodeBounds=true; BitmapFactory.decodeFile(skinPath,bounds);
                    if((bounds.outWidth==64&&bounds.outHeight==64)||(bounds.outWidth==64&&bounds.outHeight==32)) bmp=BitmapFactory.decodeFile(skinPath);
                    legacySkin=bounds.outWidth==64&&bounds.outHeight==32;
                    if(legacySkin&&bmp!=null){Bitmap expanded=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);android.graphics.Canvas canvas=new android.graphics.Canvas(expanded);canvas.drawBitmap(bmp,0,0,null);bmp.recycle();bmp=expanded;}
                }
            }catch(Exception ignored){}
            if(bmp==null){legacySkin=false;bmp=defaultSkin();}
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texture);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D,0,bmp,0);
            bmp.recycle();reload=false;
        }
        private Bitmap defaultSkin(){
            Bitmap b=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);
            android.graphics.Canvas c=new android.graphics.Canvas(b);
            android.graphics.Paint p=new android.graphics.Paint();
            p.setColor(0xffb77a52);c.drawRect(0,0,64,64,p);
            p.setColor(0xff2d78bd);c.drawRect(16,16,40,48,p);
            p.setColor(0xff315b9b);c.drawRect(0,32,16,64,p);c.drawRect(40,32,56,64,p);
            p.setColor(0xff315b9b);c.drawRect(0,16,16,32,p);c.drawRect(40,16,56,32,p);
            p.setColor(0xff5a3828);c.drawRect(0,0,32,8,p);
            p.setColor(0xffe0a77a);c.drawRect(8,8,16,16,p);c.drawRect(24,8,32,16,p);
            p.setColor(0xff29221d);c.drawRect(10,11,12,13,p);c.drawRect(20,11,22,13,p);
            p.setColor(0xff7a4035);c.drawRect(12,14,20,15,p);
            return b;
        }
        @Override public void onSurfaceChanged(GL10 gl,int w,int h){
            GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0,34f,(float)w/Math.max(1,h),1f,30f);
            Matrix.setLookAtM(view,0,0,0,7.2f,0,0,0,0,1,0);
        }
        @Override public void onDrawFrame(GL10 gl){
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
            if(reload)uploadSkin();
            GLES20.glUseProgram(program);GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texture);GLES20.glUniform1i(texLoc,0);
            float turn=(float)((System.currentTimeMillis()-start)*0.00022);
            Matrix.setIdentityM(model,0);Matrix.translateM(model,0,0,-.08f,0);Matrix.rotateM(model,0,touchYaw+(float)Math.sin(turn)*2f,0,1,0);Matrix.rotateM(model,0,touchPitch,1,0,0);
            Matrix.multiplyMM(tmp,0,view,0,model,0);Matrix.multiplyMM(mvp,0,projection,0,tmp,0);
            // Head, torso, arms and legs, each a textured cuboid.
            box(0,1.20f,0,.72f,.72f,.68f,headUv());
            box(0,.25f,0,.78f,1.12f,.38f,bodyUv());
            box(-.57f,.28f,0,.34f,1.05f,.36f,legacySkin?rightArmUv():rightArmUv());
            box(.57f,.28f,0,.34f,1.05f,.36f,legacySkin?rightArmUv():leftArmUv());
            box(-.20f,-.82f,0,.38f,1.05f,.38f,rightLegUv());
            box(.20f,-.82f,0,.38f,1.05f,.38f,legacySkin?rightLegUv():leftLegUv());
            if(!legacySkin){
                box(0,1.20f,0,.76f,.76f,.72f,offset(headUv(),32,0));
                box(0,.25f,0,.82f,1.16f,.42f,offset(bodyUv(),0,16));
                box(-.57f,.28f,0,.38f,1.09f,.40f,offset(rightArmUv(),0,16));
                box(.57f,.28f,0,.38f,1.09f,.40f,offset(leftArmUv(),16,0));
                box(-.20f,-.82f,0,.42f,1.09f,.42f,offset(rightLegUv(),0,16));
                box(.20f,-.82f,0,.42f,1.09f,.42f,offset(leftLegUv(),-16,0));
            }
        }
        private float[][] headUv(){return rects(new int[][]{{8,8,16,16},{24,8,32,16},{8,0,16,8},{16,0,24,8},{0,8,8,16},{16,8,24,16}});}
        private float[][] bodyUv(){return rects(new int[][]{{20,20,28,32},{32,20,40,32},{20,16,28,20},{28,16,36,20},{16,20,20,32},{28,20,32,32}});}
        private float[][] rightArmUv(){return rects(new int[][]{{44,20,48,32},{52,20,56,32},{44,16,48,20},{48,16,52,20},{40,20,44,32},{48,20,52,32}});}
        private float[][] leftArmUv(){return rects(new int[][]{{36,52,40,64},{44,52,48,64},{36,48,40,52},{40,48,44,52},{32,52,36,64},{40,52,44,64}});}
        private float[][] rightLegUv(){return rects(new int[][]{{4,20,8,32},{12,20,16,32},{4,16,8,20},{8,16,12,20},{0,20,4,32},{8,20,12,32}});}
        private float[][] leftLegUv(){return rects(new int[][]{{20,52,24,64},{28,52,32,64},{20,48,24,52},{24,48,28,52},{16,52,20,64},{24,52,28,64}});}
        private float[][] offset(float[][] source,int dx,int dy){float[][] out=new float[6][4];for(int i=0;i<6;i++){out[i][0]=source[i][0]+dx/64f;out[i][1]=source[i][1]+dy/64f;out[i][2]=source[i][2]+dx/64f;out[i][3]=source[i][3]+dy/64f;}return out;}
        private float[][] rects(int[][] r){float[][] out=new float[6][4];for(int i=0;i<6;i++){out[i][0]=r[i][0]/64f;out[i][1]=r[i][1]/64f;out[i][2]=r[i][2]/64f;out[i][3]=r[i][3]/64f;}return out;}
        private void box(float cx,float cy,float cz,float w,float h,float d,float[][] uv){
            float x0=cx-w/2,x1=cx+w/2,y0=cy-h/2,y1=cy+h/2,z0=cz-d/2,z1=cz+d/2;
            float[][] p={
                {x0,y0,z1,x1,y0,z1,x1,y1,z1,x0,y1,z1},
                {x1,y0,z0,x0,y0,z0,x0,y1,z0,x1,y1,z0},
                {x0,y1,z1,x1,y1,z1,x1,y1,z0,x0,y1,z0},
                {x0,y0,z0,x1,y0,z0,x1,y0,z1,x0,y0,z1},
                {x0,y0,z0,x0,y0,z1,x0,y1,z1,x0,y1,z0},
                {x1,y0,z1,x1,y0,z0,x1,y1,z0,x1,y1,z1}
            };
            float[] data=new float[6*6*5];int k=0;
            for(int face=0;face<6;face++){
                float[][] corners={{uv[face][0],uv[face][3]},{uv[face][2],uv[face][3]},{uv[face][2],uv[face][1]},{uv[face][0],uv[face][1]}};
                int[] ix={0,1,2,0,2,3};
                for(int n:ix){data[k++]=p[face][n*3];data[k++]=p[face][n*3+1];data[k++]=p[face][n*3+2];data[k++]=corners[n][0];data[k++]=corners[n][1];}
            }
            vertices.clear();vertices.put(data).position(0);
            GLES20.glVertexAttribPointer(posLoc,3,GLES20.GL_FLOAT,false,20,vertices);
            vertices.position(3);GLES20.glVertexAttribPointer(uvLoc,2,GLES20.GL_FLOAT,false,20,vertices);
            GLES20.glEnableVertexAttribArray(posLoc);GLES20.glEnableVertexAttribArray(uvLoc);
            GLES20.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36);
            GLES20.glDisableVertexAttribArray(posLoc);GLES20.glDisableVertexAttribArray(uvLoc);
        }
    }
}
