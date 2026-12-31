package com.lukagejak.horizon;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.OutputStream;

/** Offline skin clothing editor adapted for TURBO Launcher. */
public final class ClothingStoreActivity extends Activity {
    private static final int PICK_SKIN = 7301;
    private Bitmap skin;
    private final boolean[] picked = new boolean[6];
    private final String[] names = {"Turbo Hoodie", "Night Pants", "Cyan Sneakers", "Orange Cap", "Shades", "Gold Crown"};
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(28, 28, 28, 28);
        page.setBackgroundColor(Color.rgb(13,16,32));
        TextView title = new TextView(this);
        title.setText("TURBO CLOTHING STORE");
        title.setTextColor(Color.rgb(255,145,65));
        title.setTextSize(23);
        title.setGravity(Gravity.CENTER);
        page.addView(title);
        TextView note = new TextView(this);
        note.setText("Choose a 64x64 Minecraft skin, select free clothing, then export your edited PNG.");
        note.setTextColor(Color.WHITE);
        note.setPadding(0,20,0,20);
        page.addView(note);
        addButton(page, "1 - Choose skin PNG", this::chooseSkin);
        addButton(page, "2 - Choose clothing", this::chooseClothes);
        addButton(page, "3 - Save edited skin", this::saveSkin);
        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setPadding(0,24,0,0);
        status.setText("No skin selected.");
        page.addView(status);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
    }

    private void addButton(LinearLayout page, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        page.addView(b);
    }

    private void chooseSkin() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/png");
        startActivityForResult(i, PICK_SKIN);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_SKIN || result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            Uri uri = data.getData();
            Bitmap bmp = BitmapFactory.decodeStream(getContentResolver().openInputStream(uri));
            if (bmp == null || bmp.getWidth() != 64 || bmp.getHeight() != 64) {
                toast("Use a standard 64x64 PNG skin.");
                return;
            }
            skin = bmp.copy(Bitmap.Config.ARGB_8888, true);
            status.setText("Skin loaded: 64x64 PNG");
        } catch (Exception e) { toast("Could not read skin: " + e.getMessage()); }
    }

    private void chooseClothes() {
        new AlertDialog.Builder(this).setTitle("Free TURBO clothing")
            .setMultiChoiceItems(names, picked, (d, which, checked) -> picked[which] = checked)
            .setPositiveButton("Apply selection", (d, w) -> status.setText("Clothing selected. Save to export your skin."))
            .setNegativeButton("Cancel", null).show();
    }

    private void rect(Canvas c, int x, int y, int w, int h, int color) {
        Paint p = new Paint(); p.setColor(color);
        c.drawRect(x, y, x+w, y+h, p);
    }

    private void band(Canvas c, int u, int v, int w, int d, int from, int to, int color) {
        rect(c, u, v+d+from, 2*(w+d), to-from, color);
    }

    private Bitmap dress(Bitmap base) {
        Bitmap out = base.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        int orange=Color.rgb(255,122,26), cyan=Color.rgb(31,200,255), navy=Color.rgb(22,27,54), gold=Color.rgb(255,196,40);
        int[][] arms={{40,32},{48,48}}, legs={{0,32},{0,48}};
        if (picked[0]) {
            band(c,16,32,8,4,0,12,navy); band(c,16,32,8,4,8,9,orange); rect(c,23,36,2,5,cyan);
            for(int[] a:arms){band(c,a[0],a[1],4,4,0,10,navy);band(c,a[0],a[1],4,4,9,10,orange);rect(c,a[0]+4,a[1],4,4,navy);}
        }
        for(int[] l:legs){
            if(picked[1]) band(c,l[0],l[1],4,4,0,10,Color.rgb(35,35,42));
            if(picked[2]){band(c,l[0],l[1],4,4,10,12,cyan);band(c,l[0],l[1],4,4,11,12,Color.WHITE);}
        }
        if(picked[3]){rect(c,40,0,8,8,orange);band(c,32,0,8,8,0,2,orange);rect(c,40,10,8,1,navy);}
        if(picked[4]){rect(c,40,11,8,1,Color.BLACK);rect(c,41,12,2,1,Color.BLACK);rect(c,45,12,2,1,Color.BLACK);}
        if(picked[5]){band(c,32,0,8,8,1,2,gold);for(int x=32;x<64;x+=3)rect(c,x,8,1,1,gold);}
        return out;
    }

    private void saveSkin() {
        if(skin==null){toast("Choose a skin first.");return;}
        Bitmap output=dress(skin);
        String name="turbo_skin_"+System.currentTimeMillis()+".png";
        try {
            OutputStream stream;
            if(Build.VERSION.SDK_INT>=29){
                ContentValues v=new ContentValues();
                v.put(MediaStore.Downloads.DISPLAY_NAME,name);
                v.put(MediaStore.Downloads.MIME_TYPE,"image/png");
                v.put(MediaStore.Downloads.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS+"/TURBO");
                Uri uri=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
                if(uri==null)throw new IllegalStateException("Could not create download file");
                stream=getContentResolver().openOutputStream(uri);
            } else {
                File dir=getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if(dir==null)throw new IllegalStateException("Storage unavailable");
                stream=new java.io.FileOutputStream(new File(dir,name));
            }
            if(stream==null)throw new IllegalStateException("Could not open output file");
            try(OutputStream out=stream){output.compress(Bitmap.CompressFormat.PNG,100,out);}
            status.setText("Saved "+name+" in Downloads/TURBO. Import it into Minecraft to use it.");
            toast("Edited skin saved.");
        } catch(Exception e){toast("Save failed: "+e.getMessage());}
    }

    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
