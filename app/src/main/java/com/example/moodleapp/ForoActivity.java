package com.example.moodleapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.Map;

public class ForoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_foro);
        UiUtils.aplicarInsets(this);

        int forumId = getIntent().getIntExtra("forumid", 0);

        RecyclerView rv = findViewById(R.id.rvDiscusiones);
        rv.setLayoutManager(new LinearLayoutManager(this));
        UiUtils.agregarDivisor(rv, this);

        Map<String, String> p = new HashMap<>();
        p.put("forumid", String.valueOf(forumId));

        MoodleApi.call("mod_forum_get_forum_discussions", p, new MoodleApi.Callback() {
            @Override public void onSuccess(String json) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject o = new org.json.JSONObject(json);
                        org.json.JSONArray discusiones = o.getJSONArray("discussions");
                        rv.setAdapter(new DiscusionAdapter(discusiones, (discussionId, asunto) -> {
                            Intent i = new Intent(ForoActivity.this, DiscusionActivity.class);
                            i.putExtra("discussionid", discussionId);
                            i.putExtra("asunto", asunto);
                            startActivity(i);
                        }));
                    } catch (Exception e) {
                        Toast.makeText(ForoActivity.this, getString(R.string.error_generico, json), Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override public void onError(String m) {
                runOnUiThread(() -> Toast.makeText(ForoActivity.this, getString(R.string.error_red, m), Toast.LENGTH_LONG).show());
            }
        });
    }
}
