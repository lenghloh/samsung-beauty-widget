package io.github.lenghloh.beautywidget;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class Releases {
    private static final String REPO = "lenghloh/samsung-beauty-widget";
    private static final String FILE = "SamsungBeautyWidget.apk";
    static final String PAGE = "https://github.com/" + REPO + "/releases/latest";

    static String download(String tag) {
        return "https://github.com/" + REPO + "/releases/download/" + tag + "/" + FILE;
    }

    // No background polling or accounts. Only called by the Check button.
    static String check(String installed) throws IOException, JSONException {
        URL url = new URL("https://api.github.com/repos/" + REPO + "/releases/latest");
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(10000);
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "SamsungBeautyWidget");
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            if (connection.getResponseCode() != 200) throw new IOException("GitHub unavailable");
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (InputStream stream = connection.getInputStream()) {
                byte[] block = new byte[4096];
                int count;
                while ((count = stream.read(block)) != -1) {
                    if (buffer.size() + count > 512 * 1024) throw new IOException("Oversized release");
                    buffer.write(block, 0, count);
                }
            }
            return select(buffer.toString("UTF-8"), installed);
        } finally {
            connection.disconnect();
        }
    }

    static String select(String body, String installed) throws IOException, JSONException {
        JSONObject release = new JSONObject(body);
        if (release.getBoolean("draft") || release.getBoolean("prerelease"))
            throw new IOException("No stable release");
        String tag = release.getString("tag_name");
        if (!Versions.newer(tag, installed)) return null;
        JSONArray assets = release.getJSONArray("assets");
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.getJSONObject(i);
            if (FILE.equals(asset.optString("name"))
                    && "uploaded".equals(asset.optString("state"))
                    && download(tag).equals(asset.optString("browser_download_url")))
                return tag;
        }
        throw new IOException("No matching APK");
    }
}
