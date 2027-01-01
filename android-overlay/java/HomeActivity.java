package com.lukagejak.horizon;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Full-screen landscape, Android-native TURBO launcher home. No WebView. */
public final class HomeActivity extends Activity {
    private static final int NAVY=Color.rgb(13,16,32), PANEL=Color.rgb(20,27,49);
    private static final int ORANGE=Color.rgb(255,122,26), CYAN=Color.rgb(31,200,255);
    private TextView accountLabel, versionLabel;
    private String accountMode;
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        prefs=getSharedPreferences("turbo_launcher",MODE_PRIVATE);
        accountMode=prefs.getString("account_mode","Guest (offline)");

        FrameLayout root=new FrameLayout(this);
        root.setBackgroundColor(NAVY);
        root.addView(new WinterScene(this),new FrameLayout.LayoutParams(-1,-1));

        LinearLayout brand=new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        brand.setOrientation(LinearLayout.VERTICAL);
        TextView title=txt("TURBO",30,Color.WHITE,true);
        title.setLetterSpacing(.12f); brand.addView(title);
        TextView sub=txt("MINECRAFT JAVA LAUNCHER",10,ORANGE,true);
        sub.setLetterSpacing(.2f); brand.addView(sub);
        FrameLayout.LayoutParams brandLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);
        brandLp.leftMargin=dp(26);brandLp.topMargin=dp(18);root.addView(brand,brandLp);

        LinearLayout tools=new LinearLayout(this);
        tools.setGravity(Gravity.CENTER_VERTICAL);tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.addView(glassButton("PROFILE",()->showAccounts()));
        tools.addView(gap(8));
        tools.addView(glassButton("SKIN",()->startActivity(new Intent(this,ClothingStoreActivity.class))));
        tools.addView(gap(8));
        tools.addView(glassButton("SETTINGS",()->showSettings()));
        FrameLayout.LayoutParams toolsLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);
        toolsLp.rightMargin=dp(22);toolsLp.topMargin=dp(18);root.addView(tools,toolsLp);

        LinearLayout bottom=new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);bottom.setOrientation(LinearLayout.HORIZONTAL);
        Button play=actionButton("▶  PLAY",true);
        play.setOnClickListener(v->{
            if(!"Guest (offline)".equals(accountMode)){
                Toast.makeText(this,"Choose Guest until Ely.by authentication is integrated.",Toast.LENGTH_LONG).show();return;
            }
            startActivity(new Intent(this,HorizonActivity.class));
        });
        bottom.addView(play,new LinearLayout.LayoutParams(dp(174),dp(54)));
        LinearLayout versionBox=new LinearLayout(this);
        versionBox.setOrientation(LinearLayout.VERTICAL);versionBox.setPadding(dp(14),dp(7),dp(14),dp(7));
        versionBox.setBackground(glassBackground());
        TextView small=txt("VERSION",9,CYAN,true);versionBox.addView(small);
        versionLabel=txt("HORIZON DEFAULT  ▾",12,Color.WHITE,true);versionBox.addView(versionLabel);
        versionBox.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Minecraft version")
            .setMessage("This Horizon Android build does not expose a version installer or selector yet. The runtime's configured version will be launched.")
            .setPositiveButton("OK",null).show());
        LinearLayout.LayoutParams vlp=new LinearLayout.LayoutParams(-2,dp(54));vlp.leftMargin=dp(10);bottom.addView(versionBox,vlp);
        FrameLayout.LayoutParams bottomLp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.LEFT);
        bottomLp.leftMargin=dp(24);bottomLp.bottomMargin=dp(22);root.addView(bottom,bottomLp);

        accountLabel=txt(accountMode,11,Color.WHITE,true);
        accountLabel.setPadding(dp(12),dp(7),dp(12),dp(7));
        accountLabel.setBackground(glassBackground());
        FrameLayout.LayoutParams accountLp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.RIGHT);
        accountLp.rightMargin=dp(24);accountLp.bottomMargin=dp(28);root.addView(accountLabel,accountLp);

        setContentView(root);
    }

    private void showAccounts(){
        String[] choices={"Guest (offline)","Ely.by"};
        new AlertDialog.Builder(this).setTitle("Player account").setItems(choices,(d,w)->{
            if(w==0){accountMode="Guest (offline)";prefs.edit().putString("account_mode",accountMode).apply();accountLabel.setText(accountMode);}
            else new AlertDialog.Builder(this).setTitle("Ely.by")
                .setMessage("Ely.by sign-in is not connected yet. This build will not ask for or store your password.")
                .setPositiveButton("OK",null).show();
        }).show();
    }
    private void showSettings(){
        String[] options={"Game version","Memory","About TURBO"};
        new AlertDialog.Builder(this).setTitle("Settings").setItems(options,(d,w)->{
            String msg=w==0?"Version selection is not available in this Horizon build yet.":w==1?
                "Memory allocation is currently managed by the Horizon runtime.":
                "TURBO is a native Android launcher interface powered by Horizon.";
            new AlertDialog.Builder(this).setMessage(msg).setPositiveButton("Close",null).show();
        }).show();
    }
    private TextView glassButton(String label,Runnable run){
        TextView v=txt(label,11,Color.WHITE,true);v.setGravity(Gravity.CENTER);
        v.setPadding(dp(15),dp(12),dp(15),dp(12));v.setBackground(glassBackground());
        v.setOnClickListener(x->run.run());return v;
    }
    private Button actionButton(String label,boolean primary){
        Button b=new Button(this);b.setText(label);b.setTextSize(16);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setAllCaps(false);b.setTextColor(primary?NAVY:Color.WHITE);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{Color.rgb(255,170,65),ORANGE});bg.setCornerRadius(dp(15));b.setBackground(bg);
        b.setElevation(dp(7));return b;
    }
    private GradientDrawable glassBackground(){
        GradientDrawable g=new GradientDrawable();g.setColor(0xCC17213B);g.setCornerRadius(dp(13));
        g.setStroke(dp(1),0x887E9ABD);return g;
    }
    private TextView txt(String s,float size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT,bold?Typeface.BOLD:Typeface.NORMAL);return t;
    }
    private View gap(int w){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(dp(w),1));return v;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}

    /** Lightweight native winter scene: snowy cabin, pixel Steve, and animated snowfall. */
    private final class WinterScene extends View {
        private final Paint p=new Paint(3);private final float[] sx=new float[72],sy=new float[72];
        private long last=System.currentTimeMillis();
        WinterScene(android.content.Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            for(int i=0;i<sx.length;i++){sx[i]=(float)Math.random();sy[i]=(float)Math.random();}}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();
            p.setShader(new android.graphics.LinearGradient(0,0,w,h,NAVY,Color.rgb(24,38,67),android.graphics.Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p);p.setShader(null);
            // Distant winter ridge and snowy ground.
            p.setColor(0xff253653);Path ridge=new Path();ridge.moveTo(0,h*.69f);ridge.lineTo(w*.18f,h*.42f);ridge.lineTo(w*.34f,h*.67f);ridge.lineTo(w*.52f,h*.38f);ridge.lineTo(w*.76f,h*.68f);ridge.lineTo(w,h*.46f);ridge.lineTo(w,h);ridge.lineTo(0,h);ridge.close();c.drawPath(ridge,p);
            p.setColor(0xffdcecff);c.drawRect(0,h*.83f,w,h,p);
            // Cabin on the right.
            float x=w*.68f,y=h*.43f, cw=w*.22f,ch=h*.34f;
            p.setColor(0xff593b2b);c.drawRect(x,y+ch*.28f,x+cw,y+ch,p);
            p.setColor(0xffa76b3d);Path roof=new Path();roof.moveTo(x-dp(8),y+ch*.3f);roof.lineTo(x+cw*.5f,y);roof.lineTo(x+cw+dp(8),y+ch*.3f);roof.close();c.drawPath(roof,p);
            p.setColor(Color.WHITE);Path snowRoof=new Path();snowRoof.moveTo(x-dp(12),y+ch*.27f);snowRoof.lineTo(x+cw*.5f,y-dp(8));snowRoof.lineTo(x+cw+dp(12),y+ch*.27f);snowRoof.lineTo(x+cw+dp(4),y+ch*.3f);snowRoof.lineTo(x+cw*.5f,y+dp(2));snowRoof.lineTo(x-dp(4),y+ch*.3f);snowRoof.close();c.drawPath(snowRoof,p);
            p.setColor(0xffffd17a);c.drawRect(x+cw*.12f,y+ch*.47f,x+cw*.32f,y+ch*.7f,p);
            p.setColor(0xff35251e);c.drawRect(x+cw*.58f,y+ch*.48f,x+cw*.82f,y+ch,p);
            // Pixel Steve, placed left of cabin.
            float px=w*.43f, py=h*.38f, u=Math.min(w,h)*.027f;
            pixel(c,px,py,u,0xffb8784b);pixel(c,px+u*2,py+u*1.5f,u,0xff4c9ac0);
            pixel(c,px+u,py+u*3,u,0xff235f9c);pixel(c,px+u*3,py+u*3,u,0xff235f9c);
            pixel(c,px+u,py+u*6,u,0xff344a82);pixel(c,px+u*3,py+u*6,u,0xff344a82);
            // Small cyan/orange HUD accents.
            p.setColor(ORANGE);c.drawRoundRect(w*.39f,h*.29f,w*.49f,h*.30f,dp(3),dp(3),p);
            // Snowflakes.
            long now=System.currentTimeMillis();float dt=Math.min(50,now-last)/1000f;last=now;
            p.setColor(0xdfffffff);
            for(int i=0;i<sx.length;i++){sy[i]+=dt*(.12f+(i%5)*.035f);sx[i]+=(float)Math.sin(now*.0004+i)*dt*.018f;
                if(sy[i]>1.02f){sy[i]=-.02f;sx[i]=(float)Math.random();}
                c.drawCircle(sx[i]*w,sy[i]*h,dp(i%4==0?2:1),p);}
            postInvalidateDelayed(32);
        }
        private void pixel(Canvas c,float x,float y,float u,int color){p.setColor(color);c.drawRect(x,y,x+u*2,y+u*2,p);}
    }
}
