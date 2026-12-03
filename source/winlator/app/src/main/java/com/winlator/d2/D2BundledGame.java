package com.winlator.d2;

import android.content.Context;
import android.content.res.AssetFileDescriptor;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

final class D2BundledGame {
    private static final String ASSET_PATH = "d2/game_113d.zip";
    private static final int BUFFER = 256 << 10;
    private static final long PROGRESS_STEP = 8L << 20;
    private static final long FALLBACK_TOTAL = 2054761469L;

    private D2BundledGame() {}

    static boolean hasBundledGame(Context context) {
        try {
            String[] items = context.getAssets().list("d2");
            if (items != null) {
                for (String item : items) {
                    if ("game_113d.zip".equals(item)) return true;
                }
            }
        }
        catch (IOException ignored) {}
        return false;
    }

    static void unpack(Context context, File base, D2Umzug.Progress progress) throws IOException {
        if (!base.isDirectory() && !base.mkdirs()) throw new IOException("cannot create " + base);
        long total = FALLBACK_TOTAL;
        try (AssetFileDescriptor afd = context.getAssets().openFd(ASSET_PATH)) {
            if (afd.getLength() > 0) total = afd.getLength();
        }
        catch (IOException ignored) {}

        long free = base.getUsableSpace();
        if (total + D2Umzug.RESERVE > free) throw new D2Umzug.NoSpace(total + D2Umzug.RESERVE, free);

        File gameTarget = new File(base, D2Umzug.GAME);
        File staging = new File(base, ".bundled-game-" + System.currentTimeMillis());
        if (!staging.mkdirs()) throw new IOException("cannot create " + staging);

        boolean ok = false;
        try {
            byte[] buf = new byte[BUFFER];
            long done = 0;
            long lastReport = 0;
            try (InputStream raw = context.getAssets().open(ASSET_PATH);
                 ZipInputStream zis = new ZipInputStream(new BufferedInputStream(raw, BUFFER))) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.isDirectory()) continue;
                    String name = entry.getName();
                    if (name.contains("..") || name.startsWith("/") || name.startsWith("\\")) {
                        throw new IOException("unsafe zip entry: " + name);
                    }
                    File outFile = new File(staging, name);
                    File parent = outFile.getParentFile();
                    if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                        throw new IOException("cannot create " + parent);
                    }
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        int n;
                        while ((n = zis.read(buf)) != -1) {
                            fos.write(buf, 0, n);
                            done += n;
                            if (progress != null && done - lastReport >= PROGRESS_STEP) {
                                lastReport = done;
                                progress.at(name, done, Math.max(total, done));
                            }
                        }
                    }
                    zis.closeEntry();
                }
            }
            if (progress != null) progress.at("game", done, Math.max(total, done));

            if (!new File(staging, D2Umzug.MARKER).createNewFile()) {
                throw new IOException("cannot write marker in " + staging);
            }
            if (gameTarget.exists()) D2Umzug.delete(gameTarget);
            if (!staging.renameTo(gameTarget)) {
                throw new IOException("cannot rename " + staging + " to " + gameTarget);
            }
            ensureReadyDir(new File(base, D2Umzug.SAVES));
            ensureReadyDir(new File(base, D2Umzug.MODS));
            ok = true;
        }
        finally {
            if (!ok) D2Umzug.delete(staging);
        }
    }

    private static void ensureReadyDir(File dir) throws IOException {
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("cannot create " + dir);
        File marker = new File(dir, D2Umzug.MARKER);
        if (!marker.isFile() && !marker.createNewFile()) throw new IOException("cannot write marker in " + dir);
    }
}
