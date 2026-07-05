package com.example.moodleapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.Map;

public class ActividadesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_actividades);
        UiUtils.aplicarInsets(this);

        int courseId = getIntent().getIntExtra("courseid", 0);

        RecyclerView rv = findViewById(R.id.rvActividades);
        rv.setLayoutManager(new LinearLayoutManager(this));
        UiUtils.agregarDivisor(rv, this);

        Map<String, String> p = new HashMap<>();
        p.put("courseid", String.valueOf(courseId));

        MoodleApi.call("core_course_get_contents", p, new MoodleApi.Callback() {
            @Override public void onSuccess(String json) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONArray secciones = new org.json.JSONArray(json);
                        org.json.JSONArray modulos = new org.json.JSONArray();
                        for (int s = 0; s < secciones.length(); s++) {
                            org.json.JSONArray mods = secciones.getJSONObject(s).optJSONArray("modules");
                            if (mods == null) continue;
                            for (int m = 0; m < mods.length(); m++) {
                                modulos.put(mods.getJSONObject(m));
                            }
                        }
                        rv.setAdapter(new ActividadAdapter(modulos, (modname, instanceId, nombre) -> {
                            switch (modname) {
                                case "assign": {
                                    Intent i = new Intent(ActividadesActivity.this, TareaActivity.class);
                                    i.putExtra("assignmentid", instanceId);
                                    i.putExtra("courseid", courseId);
                                    startActivity(i);
                                    break;
                                }
                                case "forum": {
                                    Intent i = new Intent(ActividadesActivity.this, ForoActivity.class);
                                    i.putExtra("forumid", instanceId);
                                    i.putExtra("nombreforo", nombre);
                                    startActivity(i);
                                    break;
                                }
                                default:
                                    Toast.makeText(ActividadesActivity.this,
                                            getString(R.string.actividades_tipo_no_soportado, modname), Toast.LENGTH_SHORT).show();
                            }
                        }));
                    } catch (Exception e) {
                        Toast.makeText(ActividadesActivity.this, getString(R.string.error_generico, json), Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override public void onError(String m) {
                runOnUiThread(() -> Toast.makeText(ActividadesActivity.this, getString(R.string.error_red, m), Toast.LENGTH_LONG).show());
            }
        });
    }
}
