package com.lukagejak.horizon;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Downloads signed-by-hash, versioned content packs. APK/code updates remain Play/Android installs. */
public final class UpdateManager {
    private static final String MANIFEST = "https://raw.githubusercontent.com/itotakatiko-ux/VexDex-launcher/main/updates/stable.json";
    private static final long MAX_PACKAGE = 100L * 1024L * 1024L;
    private UpdateManager() {}

    public static void check(Activity activity) { checkInternal(activity, false); }
    public static void checkOnLaunch(Activity activity) { checkInternal(activity, true); }

    private static void checkInternal(Activity activity, boolean silent) {
        if (!silent) Toast.makeText(activity, "Checking TURBO updates…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                JSONObject m = new JSONObject(readUrl(MANIFEST));
                int latest = m.optInt("version", 0);
                String notes = m.optString("notes", "Content improvements");
                String url = m.optString("package_url", "").trim();
                String hash = m.optString("sha256", "").trim().toLowerCase(Locale.ROOT);
                int installed = activity.getSharedPreferences("turbo_launcher", 0).getInt("content_version", 0);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                    if (latest <= installed) {
                        if (!silent) new AlertDialog.Builder(activity).setTitle("TURBO Update Center")
                            .setMessage("You're up to date. Content version " + installed + ".")
                            .setPositiveButton("OK", null).show();
                    } else if (url.isEmpty() || hash.length() != 64) {
                        if (!silent) new AlertDialog.Builder(activity).setTitle("TURBO Update Center")
                            .setMessage("A newer content version is listed, but its package has not been published yet.")
                            .setPositiveButton("OK", null).show();
                    } else {
                        new AlertDialog.Builder(activity).setTitle("TURBO Update available")
                            .setMessage("Version " + latest + "\n\n" + notes + "\n\nOnly the changed content package will be downloaded.")
                            .setNegativeButton("Later", null)
                            .setPositiveButton("Download & install", (d, w) -> install(activity, latest, url, hash))
                            .show();
                    }
                });
            } catch (Exception e) { if (!silent) show(activity, "Could not check for updates: " + safe(e)); }
        }, "turbo-update-check").start();
    }

    private static void install(Activity a, int version, String url, String expectedHash) {
        Toast.makeText(a, "Downloading update package…", Toast.LENGTH_LONG).show();
        new Thread(() -> {
            File temp = new File(a.getCacheDir(), "turbo-content-update.zip");
            try {
                download(url, temp);
                String actual = sha256(temp);
                if (!actual.equals(expectedHash)) throw new IOException("Package integrity check failed.");
                File parent = new File(a.getFilesDir(), "turbo_updates");
                if (!parent.exists() && !parent.mkdirs()) throw new IOException("Cannot create update folder.");
                File staging = new File(parent, "assets-staging-" + version);
                File target = new File(parent, "assets");
                File backup = new File(parent, "assets-backup");
                deleteTree(staging);
                if (!staging.mkdirs()) throw new IOException("Cannot create staging folder.");
                try {
                    extractAssetsOnly(temp, staging);
                    deleteTree(backup);
                    if (target.exists() && !target.renameTo(backup)) throw new IOException("Cannot stage current assets.");
                    if (!staging.renameTo(target)) {
                        if (backup.exists()) backup.renameTo(target);
                        throw new IOException("Cannot activate downloaded assets.");
                    }
                    deleteTree(backup);
                    a.getSharedPreferences("turbo_launcher", 0).edit().putInt("content_version", version).apply();
                } catch (Exception failure) {
                    deleteTree(staging);
                    if (!target.exists() && backup.exists()) backup.renameTo(target);
                    throw failure;
                }
                show(a, "TURBO content updated to version " + version + ". Restart the launcher to load all updated assets.");
            } catch (Exception e) { show(a, "Update failed: " + safe(e)); }
            finally { if (temp.exists()) temp.delete(); }
        }, "turbo-update-install").start();
    }

    private static String readUrl(String address) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        c.setConnectTimeout(12000); c.setReadTimeout(15000); c.setRequestProperty("User-Agent", "TURBO-Launcher");
        try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            copy(in, out, 1024 * 1024); return out.toString("UTF-8");
        } finally { c.disconnect(); }
    }
    private static void download(String address, File file) throws Exception {
        if (!address.startsWith("https://")) throw new IOException("Update package must use HTTPS.");
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(30000); c.setRequestProperty("User-Agent", "TURBO-Launcher");
        try (InputStream in = c.getInputStream(); FileOutputStream out = new FileOutputStream(file)) {
            copy(in, out, MAX_PACKAGE);
        } finally { c.disconnect(); }
    }
    private static void copy(InputStream in, OutputStream out, long limit) throws Exception {
        byte[] b = new byte[8192]; long total = 0; int n;
        while ((n = in.read(b)) != -1) { total += n; if (total > limit) throw new IOException("Download exceeds size limit."); out.write(b, 0, n); }
    }
    private static String sha256(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(f)) { byte[] b = new byte[8192]; int n; while ((n = in.read(b)) != -1) md.update(b, 0, n); }
        StringBuilder s = new StringBuilder(); for (byte v : md.digest()) s.append(String.format(Locale.ROOT, "%02x", v & 255)); return s.toString();
    }
    private static void extractAssetsOnly(File zip, File root) throws Exception {
        try (ZipInputStream in = new ZipInputStream(new FileInputStream(zip))) {
            ZipEntry e; byte[] b = new byte[8192]; long total = 0;
            while ((e = in.getNextEntry()) != null) {
                String name = e.getName().replace('\\', '/');
                if (e.isDirectory()) continue;
                if (!name.startsWith("assets/") || name.contains("../") || name.startsWith("/") || name.contains(":"))
                    throw new IOException("Package contains an unsupported path.");
                String relative = name.substring("assets/".length());
                if (relative.isEmpty()) continue;
                File out = new File(root, relative);
                String canonicalRoot = root.getCanonicalPath() + File.separator;
                if (!out.getCanonicalPath().startsWith(canonicalRoot)) throw new IOException("Invalid package path.");
                File parent = out.getParentFile(); if (!parent.exists() && !parent.mkdirs()) throw new IOException("Cannot create package folder.");
                try (FileOutputStream stream = new FileOutputStream(out)) {
                    int n; while ((n = in.read(b)) != -1) { total += n; if (total > MAX_PACKAGE) throw new IOException("Expanded package too large."); stream.write(b, 0, n); }
                }
                in.closeEntry();
            }
        }
    }
    private static void deleteTree(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) { File[] children=file.listFiles(); if(children!=null) for(File child:children) deleteTree(child); }
        if (!file.delete()) file.deleteOnExit();
    }
    private static String safe(Exception e) { String m = e.getMessage(); return m == null ? e.getClass().getSimpleName() : m; }
    private static void show(Activity a, String message) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (a == null || a.isFinishing() || a.isDestroyed()) return;
            new AlertDialog.Builder(a).setTitle("TURBO Update Center").setMessage(message).setPositiveButton("OK", null).show();
        });
    }
}
