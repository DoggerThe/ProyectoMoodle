package com.example.moodleapp;

import java.io.IOException;
import java.util.Map;
import okhttp3.*;

public class MoodleApi {
    public static final String BASE  = "http://192.168.1.10/moodle/webservice/rest/server.php";
    public static final String TOKEN = "519d9d59dc0730ecc124406c7dd2e2ec";

    private static final OkHttpClient client = new OkHttpClient();

    public interface Callback {
        void onSuccess(String json);
        void onError(String message);
    }

    public static void call(String wsfunction, Map<String, String> params, Callback cb) {
        FormBody.Builder form = new FormBody.Builder();
        form.add("wstoken", TOKEN);
        form.add("wsfunction", wsfunction);
        form.add("moodlewsrestformat", "json");
        if (params != null) {
            for (Map.Entry<String, String> e : params.entrySet()) {
                form.add(e.getKey(), e.getValue());
            }
        }
        Request req = new Request.Builder().url(BASE).post(form.build()).build();
        client.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) {
                cb.onError(e.getMessage());
            }
            @Override public void onResponse(Call call, Response resp) throws IOException {
                cb.onSuccess(resp.body().string());
            }
        });
    }
}