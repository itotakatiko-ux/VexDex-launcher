package com.lukagejak.horizon;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.MotionEvent;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Lightweight animated Minecraft-style 3D player preview using OpenGL ES 2.0. */
public final class Steve3DView extends GLSurfaceView {
    private final PlayerRenderer player;
    public Steve3DView(Context context) {
        super(context);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8,8,8,8,16,0);
        getHolder().setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        setZOrderMediaOverlay(true);
        player=new PlayerRenderer();
        setRenderer(player);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }
    public void setSkinPath(String path){player.skinPath=path;player.reload=true;requestRender();}
    private float lastX,lastY;
    private boolean dragging;
    @Override public boolean onTouchEvent(MotionEvent event){
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                lastX=event.getX();lastY=event.getY();dragging=true;return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                lastX=event.getX(0);lastY=event.getY(0);return true;
            case MotionEvent.ACTION_MOVE:
                if(dragging&&event.getPointerCount()>0){
                    float x=event.getX(0),y=event.getY(0);
                    player.rotateBy((x-lastX)*0.55f,(y-lastY)*0.45f);
                    lastX=x;lastY=y;return true;
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging=false;performClick();return true;
            default:return true;
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}

    private static final class PlayerRenderer implements Renderer {
        private static final String VS="attribute vec3 aPos;attribute vec2 aUv;uniform mat4 uMvp;varying vec2 vUv;void main(){gl_Position=uMvp*vec4(aPos,1.0);vUv=aUv;}";
        private static final String FS="precision mediump float;uniform sampler2D uTex;varying vec2 vUv;void main(){gl_FragColor=texture2D(uTex,vUv);}";
        private int program,texture;
        private int posLoc,uvLoc,mvpLoc,texLoc;
        private FloatBuffer vertices;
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
            posLoc=GLES20.glGetAttribLocation(program,"aPos");uvLoc=GLES20.glGetAttribLocation(program,"aUv");
            mvpLoc=GLES20.glGetUniformLocation(program,"uMvp");texLoc=GLES20.glGetUniformLocation(program,"uTex");
            texture=makeTexture();
            start=System.currentTimeMillis();
        }
        private int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);return s;}
        private int makeTexture(){
            int[] ids=new int[1];GLES20.glGenTextures(1,ids,0);texture=ids[0];GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texture);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_NEAREST);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_NEAREST);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);
            uploadSkin();return ids[0];
        }
        private void uploadSkin(){
            Bitmap bmp=null;
            try{if(skinPath!=null&&new File(skinPath).isFile())bmp=BitmapFactory.decodeFile(skinPath);}catch(Exception ignored){}
            if(bmp==null)bmp=defaultSkin();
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
            box(-.0f,1.20f,0,.72f,.72f,.68f,headUv());
            box(0,.25f,0,.78f,1.12f,.38f,bodyUv());
            box(-.57f,.28f,0,.34f,1.05f,.36f,rightArmUv());
            box(.57f,.28f,0,.34f,1.05f,.36f,leftArmUv());
            box(-.20f,-.82f,0,.38f,1.05f,.38f,rightLegUv());
            box(.20f,-.82f,0,.38f,1.05f,.38f,leftLegUv());
        }
        private float[][] headUv(){return rects(new int[][]{{8,8,16,16},{24,8,32,16},{8,0,16,8},{16,0,24,8},{0,8,8,16},{16,8,24,16}});}
        private float[][] bodyUv(){return rects(new int[][]{{20,20,28,32},{32,20,40,32},{20,16,28,20},{28,16,36,20},{16,20,20,32},{28,20,32,32}});}
        private float[][] rightArmUv(){return rects(new int[][]{{44,20,48,32},{52,20,56,32},{44,16,48,20},{48,16,52,20},{40,20,44,32},{48,20,52,32}});}
        private float[][] leftArmUv(){return rects(new int[][]{{36,52,40,64},{44,52,48,64},{36,48,40,52},{40,48,44,52},{32,52,36,64},{40,52,44,64}});}
        private float[][] rightLegUv(){return rects(new int[][]{{4,20,8,32},{12,20,16,32},{4,16,8,20},{8,16,12,20},{0,20,4,32},{8,20,12,32}});}
        private float[][] leftLegUv(){return rects(new int[][]{{20,52,24,64},{28,52,32,64},{20,48,24,52},{24,48,28,52},{16,52,20,64},{24,52,28,64}});}
        private float[][] rects(int[][] r){float[][] out=new float[6][4];for(int i=0;i<6;i++){out[i][0]=r[i][0]/64f;out[i][1]=1f-r[i][3]/64f;out[i][2]=r[i][2]/64f;out[i][3]=1f-r[i][1]/64f;}return out;}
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
            ByteBuffer bb=ByteBuffer.allocateDirect(data.length*4).order(ByteOrder.nativeOrder());
            vertices=bb.asFloatBuffer();vertices.put(data).position(0);
            GLES20.glVertexAttribPointer(posLoc,3,GLES20.GL_FLOAT,false,20,vertices);
            vertices.position(3);GLES20.glVertexAttribPointer(uvLoc,2,GLES20.GL_FLOAT,false,20,vertices);
            GLES20.glEnableVertexAttribArray(posLoc);GLES20.glEnableVertexAttribArray(uvLoc);
            GLES20.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36);
            GLES20.glDisableVertexAttribArray(posLoc);GLES20.glDisableVertexAttribArray(uvLoc);
        }
    }
}
