package com.scootbunny.orders;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.content.ContentValues;
import android.provider.MediaStore;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.widget.Toast;
import java.io.OutputStream;
import java.io.IOException;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        web.setBackgroundColor(0xFFF5F7FB);
        web.addJavascriptInterface(new GalleryBridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private class GalleryBridge {
        @JavascriptInterface
        public void saveImage(String dataUrl, String fileName) {
            runOnUiThread(() -> {
                try {
                    String encoded = dataUrl.substring(dataUrl.indexOf(",") + 1);
                    byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                    values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                    if (Build.VERSION.SDK_INT >= 29) {
                        values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Scoot Bunny");
                        values.put(MediaStore.Images.Media.IS_PENDING, 1);
                    }
                    Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    Uri imageUri = getContentResolver().insert(collection, values);
                    if (imageUri == null) throw new IOException("Gallery location unavailable");
                    try (OutputStream out = getContentResolver().openOutputStream(imageUri)) {
                        if (out == null) throw new IOException("Could not open image file");
                        out.write(bytes);
                        out.flush();
                    }
                    if (Build.VERSION.SDK_INT >= 29) {
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.Images.Media.IS_PENDING, 0);
                        getContentResolver().update(imageUri, done, null, null);
                    }
                    Toast.makeText(MainActivity.this, "Sheet image saved in Gallery: Pictures/Scoot Bunny", Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not save image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override public void onBackPressed() {
        super.onBackPressed();
    }
}
