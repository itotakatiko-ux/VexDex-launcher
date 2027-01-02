package com.lukagejak.horizon;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.text.InputFilter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.TextureView;
import android.view.Surface;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.widget.SeekBar;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class HomeActivity extends Activity {
    private static final int PICK_SKIN=7302;
    private static final int NAVY=Color.rgb(13,16,32), ORANGE=Color.rgb(255,122,26), CYAN=Color.rgb(31,200,255);
    private SharedPreferences prefs;
    private String accountMode;
    private TextView accountLabel, skinStatus, guestStatus;
    private TextureView backgroundVideo;
    private MediaPlayer backgroundPlayer;
    private Surface backgroundSurface;
    private Steve3DView steveView;
    private FrameLayout root;
    private LinearLayout controlPanel;
    private float uiScale=1f;
    private int glassAlpha=190;
    private final List<View> glassViews=new ArrayList<>();

    @Override protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|
            View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        prefs=getSharedPreferences("turbo_launcher",MODE_PRIVATE);
        accountMode=prefs.getBoolean("guest_active",false)
            ?"Guest • "+prefs.getString("guest_name","Player")
            :(prefs.getBoolean("ownership_verified",false)?prefs.getString("account_mode","Microsoft account"):"No account selected");
        uiScale=prefs.getFloat("ui_scale",1f);
        glassAlpha=prefs.getInt("glass_alpha",190);
        syncGuestIdentity(prefs.getBoolean("guest_active",false));

        root=new FrameLayout(this); root.setBackgroundColor(NAVY);
        backgroundVideo=new TextureView(this);
        root.addView(backgroundVideo,new FrameLayout.LayoutParams(-1,-1));
        playBackgroundVideo();
        View tint=new View(this); tint.setBackgroundColor(0x330D1020);
        root.addView(tint,new FrameLayout.LayoutParams(-1,-1));

        File skinFile=new File(getFilesDir(),"turbo_skin.png");
        try {
            steveView=new Steve3DView(this);
            // Steve3DView is a regular View; it does not expose SurfaceView Z-order controls.
            FrameLayout.LayoutParams steveLp=new FrameLayout.LayoutParams(dp(245),dp(330),Gravity.CENTER);
            steveLp.leftMargin=dp(100); root.addView(steveView,steveLp);
            if(skinFile.exists()) steveView.setSkinPath(skinFile.getAbsolutePath());
        } catch (Throwable graphicsError) {
            steveView=null;
            TextView fallback=txt("TURBO",22,Color.WHITE,true);
            fallback.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams fallbackLp=new FrameLayout.LayoutParams(dp(180),dp(100),Gravity.CENTER);
            fallbackLp.leftMargin=dp(100);
            root.addView(fallback,fallbackLp);
            android.util.Log.e("TURBO","3D preview unavailable; keeping launcher usable",graphicsError);
        }

        LinearLayout brand=new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        TextView title=txt("TURBO",30,Color.WHITE,true);title.setLetterSpacing(.12f);brand.addView(title);
        TextView sub=txt("MINECRAFT JAVA LAUNCHER",10,ORANGE,true);sub.setLetterSpacing(.2f);brand.addView(sub);
        FrameLayout.LayoutParams brandLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);
        brandLp.leftMargin=dp(250);brandLp.topMargin=dp(18);root.addView(brand,brandLp);

        LinearLayout tools=new LinearLayout(this);tools.setGravity(Gravity.CENTER_VERTICAL);
        tools.addView(glassButton("ACCOUNTS  ▾",this::showAccounts));tools.addView(gap(8));
        tools.addView(glassButton("SKINS",this::chooseSkin));tools.addView(gap(8));
        tools.addView(glassButton("UPDATES",()->UpdateManager.check(this)));
        FrameLayout.LayoutParams toolsLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);
        toolsLp.rightMargin=dp(20);toolsLp.topMargin=dp(16);root.addView(tools,toolsLp);

        LinearLayout settingsPanel=new LinearLayout(this);
        settingsPanel.setOrientation(LinearLayout.VERTICAL);
        settingsPanel.setPadding(dp(13),dp(13),dp(13),dp(13));
        settingsPanel.setBackground(glassBackground());glassViews.add(settingsPanel);
        TextView settingsHead=txt("LAUNCHER CONTROL",12,ORANGE,true);
        settingsHead.setLetterSpacing(.08f);settingsPanel.addView(settingsHead);
        TextView settingsSub=txt("SETTINGS & TOOLS",9,0xFFB8C5DA,true);
        settingsSub.setPadding(0,dp(3),0,dp(10));settingsPanel.addView(settingsSub);
        android.widget.ScrollView settingsScroll=new android.widget.ScrollView(this);
        LinearLayout settingsItems=new LinearLayout(this);settingsItems.setOrientation(LinearLayout.VERTICAL);
        settingsItems.addView(settingsSection("INTERFACE"));
        settingsItems.addView(settingsItem("Interface scale",()->editScale()));
        settingsItems.addView(settingsItem("Panel transparency",()->editTransparency()));
        settingsItems.addView(settingsItem("Reset interface",()->{uiScale=1f;glassAlpha=190;prefs.edit().putFloat("ui_scale",uiScale).putInt("glass_alpha",glassAlpha).apply();applyDisplaySettings();toast("Interface settings restored.");}));
        settingsItems.addView(settingsSection("PLAYER"));
        settingsItems.addView(settingsItem("Accounts & profiles",this::showAccounts));
        settingsItems.addView(settingsItem("Import Minecraft skin",this::chooseSkin));
        settingsItems.addView(settingsSection("GAME"));
        settingsItems.addView(settingsItem("Minecraft version 26.3",()->toast("Selected game version: Minecraft Java 26.3")));
        settingsItems.addView(settingsItem("Check for updates",()->UpdateManager.check(this)));
        settingsItems.addView(settingsSection("ABOUT"));
        settingsItems.addView(settingsItem("About TURBO",()->new AlertDialog.Builder(this).setTitle("TURBO Launcher").setMessage("Minecraft Java launcher powered by Horizon.").setPositiveButton("OK",null).show()));
        settingsScroll.addView(settingsItems);
        settingsPanel.addView(settingsScroll,new LinearLayout.LayoutParams(-1,0,1f));
        FrameLayout.LayoutParams settingsLp=new FrameLayout.LayoutParams(dp(218),-1,Gravity.LEFT|Gravity.TOP);
        settingsLp.leftMargin=dp(16);settingsLp.topMargin=dp(78);settingsLp.bottomMargin=dp(16);root.addView(settingsPanel,settingsLp);
        controlPanel=new LinearLayout(this);controlPanel.setOrientation(LinearLayout.VERTICAL);
        controlPanel.setPadding(dp(16),dp(13),dp(16),dp(13));controlPanel.setBackground(glassBackground());glassViews.add(controlPanel);
        TextView versionTitle=txt("GAME VERSION",9,CYAN,true);controlPanel.addView(versionTitle);
        TextView version=txt("Minecraft Java • 26.3",12,Color.WHITE,true);
        version.setPadding(0,dp(4),0,dp(8));controlPanel.addView(version);
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);
        Button play=actionButton("▶  PLAY");
        play.setOnClickListener(v->{
            boolean guestActive=prefs.getBoolean("guest_active",false);
            if(!guestActive&&!prefs.getBoolean("ownership_verified",false)){
                new AlertDialog.Builder(this).setTitle("Choose a player profile")
                    .setMessage("Create or select a Guest profile from PROFILE to continue, or sign in with an eligible Microsoft account.")
                    .setPositiveButton("PROFILE",(d,w)->showAccounts()).setNegativeButton("Cancel",null).show(); return;
            }
            Intent launch=new Intent(this,HorizonActivity.class);
            if(guestActive) launch.putExtra("turbo_guest_name",prefs.getString("guest_name","Player"));
            startActivity(launch);
        });
        actions.addView(play,new LinearLayout.LayoutParams(dp(174),dp(52)));
        guestStatus=txt(prefs.getBoolean("guest_active",false)?"GUEST PROFILE ACTIVE":(prefs.getBoolean("ownership_verified",false)?"OWNERSHIP VERIFIED":"NO PROFILE SELECTED"),10,CYAN,true);
        TextView guest=guestStatus;
        guest.setPadding(dp(12),0,0,0);actions.addView(guest);
        controlPanel.addView(actions);
        FrameLayout.LayoutParams panelLp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.LEFT);
        panelLp.leftMargin=dp(248);panelLp.bottomMargin=dp(22);root.addView(controlPanel,panelLp);

        LinearLayout profile=new LinearLayout(this);profile.setOrientation(LinearLayout.VERTICAL);
        profile.setPadding(dp(12),dp(8),dp(12),dp(8));profile.setBackground(glassBackground());glassViews.add(profile);
        accountLabel=txt(accountMode,11,Color.WHITE,true);profile.addView(accountLabel);
        skinStatus=txt(skinFile.exists()?"CUSTOM SKIN LOADED":"DEFAULT STEVE SKIN",9,CYAN,true);
        skinStatus.setPadding(0,dp(4),0,0);profile.addView(skinStatus);
        FrameLayout.LayoutParams profileLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);
        profileLp.rightMargin=dp(20);profileLp.topMargin=dp(68);root.addView(profile,profileLp);
        setContentView(root);
        applyDisplaySettings();
        UpdateManager.checkOnLaunch(this);
    }

    private void playBackgroundVideo(){
        backgroundVideo.setSurfaceTextureListener(new TextureView.SurfaceTextureListener(){
            @Override public void onSurfaceTextureAvailable(SurfaceTexture texture,int width,int height){prepareBackground(texture);}
            @Override public void onSurfaceTextureSizeChanged(SurfaceTexture texture,int width,int height){}
            @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture texture){
                releaseBackground();
                return true;
            }
            @Override public void onSurfaceTextureUpdated(SurfaceTexture texture){}
        });
    }
    private volatile int backgroundGeneration=0;
    private void prepareBackground(SurfaceTexture texture){
        final int generation=++backgroundGeneration;
        new Thread(()->{
            File video=null;
            try{
                File updated=new File(getFilesDir(),"turbo_updates/assets/turbo_background.mp4");
                if(updated.isFile()) video=updated;
                else {
                    File cache=new File(getCacheDir(),"turbo_background.mp4");
                    int appVersion=getPackageManager().getPackageInfo(getPackageName(),0).versionCode;
                    int cachedVersion=prefs.getInt("background_asset_version",-1);
                    if(!cache.isFile()||cachedVersion!=appVersion){
                        File temp=new File(getCacheDir(),"turbo_background.mp4.tmp");
                        try(InputStream in=getAssets().open("turbo_background.mp4");FileOutputStream out=new FileOutputStream(temp)){
                            byte[] b=new byte[8192];int n;while((n=in.read(b))>0)out.write(b,0,n);out.getFD().sync();
                        }
                        if(cache.exists()&&!cache.delete())throw new java.io.IOException("Cannot replace cached video");
                        if(!temp.renameTo(cache))throw new java.io.IOException("Cannot activate cached video");
                        prefs.edit().putInt("background_asset_version",appVersion).apply();
                    }
                    video=cache;
                }
                final File ready=video;
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed()||generation!=backgroundGeneration)return;
                    try{
                        releaseBackground(); backgroundPlayer=new MediaPlayer(); backgroundSurface=new Surface(texture);
                        backgroundPlayer.setDataSource(this,Uri.fromFile(ready)); backgroundPlayer.setSurface(backgroundSurface);
                        backgroundPlayer.setVolume(0f,0f); backgroundPlayer.setLooping(true);
                        backgroundPlayer.setOnPreparedListener(mp->{if(!isFinishing()&&!isDestroyed())mp.start();});
                        backgroundPlayer.setOnErrorListener((mp,what,extra)->{backgroundVideo.setBackgroundColor(NAVY);return true;});
                        backgroundPlayer.prepareAsync();
                    }catch(Exception error){backgroundVideo.setBackgroundColor(NAVY);releaseBackground();}
                });
            }catch(Exception error){runOnUiThread(()->{if(generation==backgroundGeneration&&!isDestroyed())backgroundVideo.setBackgroundColor(NAVY);});}
        },"turbo-video-cache").start();
    }

    private void releaseBackground(){
        if(backgroundPlayer!=null){try{backgroundPlayer.setSurface(null);}catch(Exception ignored){}backgroundPlayer.release();backgroundPlayer=null;}
        if(backgroundSurface!=null){backgroundSurface.release();backgroundSurface=null;}
    }

    private void chooseSkin(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/png");
        startActivityForResult(i,PICK_SKIN);
    }
    @Override protected void onActivityResult(int req,int result,Intent data){
        super.onActivityResult(req,result,data);
        if(req!=PICK_SKIN||result!=RESULT_OK||data==null||data.getData()==null)return;
        try(InputStream in=getContentResolver().openInputStream(data.getData())){
            android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();
            bounds.inJustDecodeBounds=true;
            try(InputStream boundsStream=getContentResolver().openInputStream(data.getData())){
                if(boundsStream==null) throw new java.io.IOException("Cannot open selected skin.");
                android.graphics.BitmapFactory.decodeStream(boundsStream,null,bounds);
            }
            if(bounds.outWidth!=64||(bounds.outHeight!=64&&bounds.outHeight!=32)){toast("Choose a 64×64 or legacy 64×32 Minecraft PNG skin.");return;}
            android.graphics.Bitmap bmp=android.graphics.BitmapFactory.decodeStream(in);
            if(bmp==null){toast("The selected PNG could not be decoded.");return;}
            File out=new File(getFilesDir(),"turbo_skin.png");
            try(FileOutputStream stream=new FileOutputStream(out)){bmp.compress(android.graphics.Bitmap.CompressFormat.PNG,100,stream);}
            if(steveView!=null)steveView.setSkinPath(out.getAbsolutePath());
            if(skinStatus!=null)skinStatus.setText("CUSTOM SKIN LOADED");
            toast("Skin imported and applied to the 3D Steve preview.");
        }catch(Exception e){toast("Skin import failed: "+e.getMessage());}
    }

    private void showAccounts(){
        boolean exists=prefs.contains("guest_name");
        if(!exists){
            new AlertDialog.Builder(this).setTitle("Player profile")
                .setMessage("Create a local Guest profile. It is saved on this device and does not require sign-in.")
                .setPositiveButton("Create Guest",(d,w)->editGuestName(""))
                .setNegativeButton("Cancel",null).show();
            return;
        }
        String name=prefs.getString("guest_name","Player");
        new AlertDialog.Builder(this).setTitle("Player profile")
            .setMessage("Guest: "+name+"\\n"+(prefs.getBoolean("guest_active",false)?"Currently selected":"Saved on this device"))
            .setPositiveButton(prefs.getBoolean("guest_active",false)?"Selected":"Use Guest",(d,w)->selectGuest(true))
            .setNeutralButton("Edit name",(d,w)->editGuestName(name))
            .setNegativeButton("Remove",(d,w)->new AlertDialog.Builder(this)
                .setTitle("Remove Guest profile?")
                .setMessage("The saved local Guest profile will be removed.")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Remove",(x,y)->{
                    prefs.edit().remove("guest_name").putBoolean("guest_active",false).apply();
                    syncGuestIdentity(false);
                    refreshAccountUi();
                }).show()).show();
    }

    private void editGuestName(String current){
        EditText name=new EditText(this);
        name.setSingleLine(true);
        name.setText(current);
        name.setHint("3–16 letters, numbers or _");
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        name.setSelection(name.length());
        LinearLayout wrap=new LinearLayout(this);
        wrap.setPadding(dp(22),dp(8),dp(22),0);
        wrap.addView(name,new LinearLayout.LayoutParams(-1,-2));
        new AlertDialog.Builder(this).setTitle(current.isEmpty()?"Create Guest":"Edit Guest name")
            .setView(wrap)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",(d,w)->{
                String value=name.getText().toString().trim();
                if(!value.matches("[A-Za-z0-9_]{3,16}")){
                    toast("Use 3–16 English letters, numbers or underscores.");
                    return;
                }
                prefs.edit().putString("guest_name",value).putBoolean("guest_active",true).apply();
                syncGuestIdentity(true);
                refreshAccountUi();
                toast("Guest profile saved: "+value);
            }).show();
    }

    private void selectGuest(boolean active){
        prefs.edit().putBoolean("guest_active",active).apply();
        syncGuestIdentity(active);
        refreshAccountUi();
    }

    private void syncGuestIdentity(boolean active){
        File data=new File(getFilesDir(),"launcher");
        File identity=new File(data,"turbo_guest_name.txt");
        try{
            if(!active){
                if(identity.exists()&&!identity.delete())throw new java.io.IOException("Cannot clear Guest identity");
                return;
            }
            String name=prefs.getString("guest_name","");
            if(!name.matches("[A-Za-z0-9_]{3,16}"))throw new java.io.IOException("Invalid Guest name");
            if(!data.isDirectory()&&!data.mkdirs())throw new java.io.IOException("Cannot create launcher data directory");
            File temp=new File(data,"turbo_guest_name.txt.tmp");
            try(FileOutputStream out=new FileOutputStream(temp)){
                out.write(("name:"+name+"\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
                out.getFD().sync();
            }
            if(identity.exists()&&!identity.delete())throw new java.io.IOException("Cannot replace Guest identity");
            if(!temp.renameTo(identity))throw new java.io.IOException("Cannot activate Guest identity");
        }catch(Exception error){
            android.util.Log.e("TURBO","Could not sync Guest player identity",error);
            toast("Guest identity could not be saved.");
        }
    }

    private void refreshAccountUi(){
        boolean active=prefs.getBoolean("guest_active",false);
        String label=active?"Guest • "+prefs.getString("guest_name","Player")
            :(prefs.getBoolean("ownership_verified",false)?prefs.getString("account_mode","Microsoft account"):"No account selected");
        accountMode=label;
        if(accountLabel!=null) accountLabel.setText(label);
        if(guestStatus!=null) guestStatus.setText(active?"GUEST PROFILE ACTIVE":(prefs.getBoolean("ownership_verified",false)?"OWNERSHIP VERIFIED":"NO PROFILE SELECTED"));
    }

    private TextView settingsSection(String label){
        TextView t=txt(label,9,CYAN,true);t.setLetterSpacing(.12f);
        t.setPadding(dp(4),dp(13),0,dp(5));return t;
    }
    private TextView settingsItem(String label,Runnable action){
        TextView t=txt(label,11,Color.WHITE,true);t.setPadding(dp(10),dp(11),dp(7),dp(11));
        GradientDrawable bg=new GradientDrawable();bg.setColor(0x332A3852);bg.setCornerRadius(dp(9));bg.setStroke(dp(1),0x447E9ABD);
        t.setBackground(bg);t.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(5);t.setLayoutParams(lp);return t;
    }
    private void showSettings(){
        String[] items={"Display scale: "+(int)(uiScale*100)+"%","Glass transparency: "+(int)(glassAlpha*100/255)+"%","Restore default display settings"};
        new AlertDialog.Builder(this).setTitle("TURBO display & settings").setItems(items,(d,which)->{
            if(which==0) editScale();
            else if(which==1) editTransparency();
            else {uiScale=1f;glassAlpha=190;prefs.edit().putFloat("ui_scale",uiScale).putInt("glass_alpha",glassAlpha).apply();applyDisplaySettings();}
        }).show();
    }
    private void editScale(){
        LinearLayout box=new LinearLayout(this);box.setPadding(dp(22),dp(12),dp(22),dp(4));box.setOrientation(LinearLayout.VERTICAL);
        TextView label=txt("Interface size",14,Color.WHITE,true);box.addView(label);
        SeekBar bar=new SeekBar(this);bar.setMax(4);bar.setProgress(Math.max(0,Math.min(4,Math.round((uiScale-.8f)/.1f))));box.addView(bar);
        new AlertDialog.Builder(this).setTitle("Display scale").setView(box).setPositiveButton("Apply",(d,w)->{
            uiScale=.8f+bar.getProgress()*.1f;prefs.edit().putFloat("ui_scale",uiScale).apply();applyDisplaySettings();
        }).setNegativeButton("Cancel",null).show();
    }
    private void editTransparency(){
        LinearLayout box=new LinearLayout(this);box.setPadding(dp(22),dp(12),dp(22),dp(4));box.setOrientation(LinearLayout.VERTICAL);
        TextView label=txt("Glass panel opacity",14,Color.WHITE,true);box.addView(label);
        SeekBar bar=new SeekBar(this);bar.setMax(220);bar.setProgress(glassAlpha);box.addView(bar);
        new AlertDialog.Builder(this).setTitle("Glass transparency").setView(box).setPositiveButton("Apply",(d,w)->{
            glassAlpha=bar.getProgress();prefs.edit().putInt("glass_alpha",glassAlpha).apply();applyDisplaySettings();
        }).setNegativeButton("Cancel",null).show();
    }
    private void applyDisplaySettings(){
        for(View panel:glassViews){
            panel.setScaleX(uiScale);panel.setScaleY(uiScale);
            panel.setBackground(glassBackground());
            panel.invalidate();
        }
    }
    private TextView glassButton(String s,Runnable r){
        TextView t=txt(s,11,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(12),dp(14),dp(12));
        t.setBackground(glassBackground());glassViews.add(t);t.setOnClickListener(v->r.run());return t;
    }
    private Button actionButton(String s){
        Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setAllCaps(false);b.setTextColor(NAVY);
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(255,170,65),ORANGE});g.setCornerRadius(dp(15));b.setBackground(g);return b;
    }
    private GradientDrawable glassBackground(){
        GradientDrawable g=new GradientDrawable();g.setColor((glassAlpha<<24)|0x0017213B);g.setCornerRadius(dp(14));g.setStroke(dp(1),0x997E9ABD);return g;
    }
    private TextView txt(String s,float size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.DEFAULT,bold?Typeface.BOLD:Typeface.NORMAL);return t;}
    private View gap(int n){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(dp(n),1));return v;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override protected void onPause(){if(backgroundPlayer!=null&&backgroundPlayer.isPlaying())backgroundPlayer.pause();if(steveView!=null)steveView.onPause();super.onPause();}
    @Override protected void onResume(){super.onResume();if(backgroundPlayer!=null&&!backgroundPlayer.isPlaying())try{backgroundPlayer.start();}catch(IllegalStateException ignored){}if(steveView!=null)steveView.onResume();}
    @Override protected void onDestroy(){backgroundGeneration++;releaseBackground();super.onDestroy();}
}
