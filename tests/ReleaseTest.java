package io.github.lenghloh.beautywidget;

import java.io.IOException;
import org.json.JSONException;

public final class ReleaseTest {
    private static void reject(String body) throws Exception {
        try {
            Releases.select(body, "1.0.0");
            throw new AssertionError("Invalid response accepted");
        } catch (IllegalArgumentException | IOException | JSONException expected) {}
    }

    public static void main(String[] args) throws Exception {
        String body = """
            {"draft":false, "prerelease":false, "tag_name":"v1.10.0",
             "assets":[{"state":"uploaded", "name":"SamsungBeautyWidget.apk",
             "browser_download_url":"https://github.com/lenghloh/samsung-beauty-widget/releases/download/v1.10.0/SamsungBeautyWidget.apk"}]}
            """;
        if (!"v1.10.0".equals(Releases.select(body, "1.9.9"))
                || Releases.select(body, "1.10.0") != null || Releases.select(body, "2.0.0") != null)
            throw new AssertionError("Release ordering");
        reject(body.replace("false", "true"));
        reject(body.replace("github.com", "example.org"));
        reject(body.replace("uploaded", "pending"));
        reject(body.replace("v1.10.0", "v1.10.0-alpha"));
        reject(body.replace("v1.10.0", "../file"));
        reject(body.replace("Widget.apk", "Widget.txt"));
        reject("{}");
        System.out.println("Release tests passed.");
        if (args.length > 0) {
            String found = Releases.check("0.0.0");
            if (!args[0].equals(found)) throw new AssertionError("Unexpected release: " + found);
            System.out.println(Releases.download(found));
        }
    }
}
