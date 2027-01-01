package com.lukagejak.horizon;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** TURBO Launcher native home screen. */
public final class HomeActivity extends Activity {
    private static final int NAVY=Color.rgb(13,16,32), ORANGE=Color.rgb(255,122,26), CYAN=Color.rgb(31,200,255);
    private TextView accountLabel;
    private String accountMode;
    private SharedPreferences prefs;
    private VideoView backgroundVideo;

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
        backgroundVideo=new VideoView(this);
        root.addView(backgroundVideo,new FrameLayout.LayoutParams(-1,-1));
        playBackgroundVideo();

        View tint=new View(this);
        tint.setBackgroundColor(0x550D1020);
        root.addView(tint,new FrameLayout.LayoutParams(-1,-1));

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
        Button play=actionButton("▶  PLAY");
        play.setOnClickListener(v->{
            if(!"Guest (offline)".equals(accountMode)){
                Toast.makeText(this,"Choose Guest until account sign-in is available.",Toast.LENGTH_LONG).show();return;
            }
            startActivity(new Intent(this,HorizonActivity.class));
        });
        bottom.addView(play,new LinearLayout.LayoutParams(dp(174),dp(54)));
        LinearLayout versionBox=new LinearLayout(this);
        versionBox.setOrientation(LinearLayout.VERTICAL);versionBox.setPadding(dp(14),dp(7),dp(14),dp(7));
        versionBox.setBackground(glassBackground());
        versionBox.addView(txt("VERSION",9,CYAN,true));
        versionBox.addView(txt("DEFAULT  ▾",12,Color.WHITE,true));
        versionBox.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Minecraft version")
            .setMessage("Version selection is not available yet. The installed game runtime will be opened.")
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

    private void playBackgroundVideo(){
        try {
            File video=new File(getCacheDir(),"turbo_background.mp4");
            if(!video.exists()){
                try(InputStream in=getAssets().open("turbo_background.mp4");
                    FileOutputStream out=new FileOutputStream(video)){
                    byte[] buffer=new byte[8192];int n;
                    while((n=in.read(buffer))>0) out.write(buffer,0,n);
                }
            }
            backgroundVideo.setVideoURI(Uri.fromFile(video));
            backgroundVideo.setOnPreparedListener(mp->{mp.setVolume(0f,0f);mp.setLooping(true);backgroundVideo.start();});
            backgroundVideo.setOnErrorListener((mp,what,extra)->{backgroundVideo.setBackgroundColor(NAVY);return true;});
        } catch(Exception ignored) { backgroundVideo.setBackgroundColor(NAVY); }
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
            String msg=w==0?"Version selection is not available yet.":w==1?
                "Memory allocation is managed by the installed game runtime.":
                "TURBO is an independent launcher interface for Minecraft Java on Android.";
            new AlertDialog.Builder(this).setMessage(msg).setPositiveButton("Close",null).show();
        }).show();
    }
    private TextView glassButton(String label,Runnable run){
        TextView v=txt(label,11,Color.WHITE,true);v.setGravity(Gravity.CENTER);
        v.setPadding(dp(15),dp(12),dp(15),dp(12));v.setBackground(glassBackground());
        v.setOnClickListener(x->run.run());return v;
    }
    private Button actionButton(String label){
        Button b=new Button(this);b.setText(label);b.setTextSize(16);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setAllCaps(false);b.setTextColor(NAVY);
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
    @Override protected void onPause(){if(backgroundVideo!=null&&backgroundVideo.isPlaying())backgroundVideo.pause();super.onPause();}
    @Override protected void onResume(){super.onResume();if(backgroundVideo!=null&&backgroundVideo.getDuration()>0&&!backgroundVideo.isPlaying())backgroundVideo.start();}
}
