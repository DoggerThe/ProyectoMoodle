package com.example.moodleapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.CredentialManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

public class CursosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cursos);
        UiUtils.aplicarInsets(this);

        RecyclerView rv = findViewById(R.id.rvCursos);
        rv.setLayoutManager(new LinearLayoutManager(this));
        UiUtils.agregarDivisor(rv, this);

        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(v -> {
            CredentialManager credentialManager = CredentialManager.create(this);
            credentialManager.clearCredentialStateAsync(
                    new ClearCredentialStateRequest(), new android.os.CancellationSignal(),
                    Executors.newSingleThreadExecutor(),
                    new androidx.credentials.CredentialManagerCallback<Void, androidx.credentials.exceptions.ClearCredentialException>() {
                        @Override public void onResult(Void result) { }
                        @Override public void onError(androidx.credentials.exceptions.ClearCredentialException e) { }
                    });
            startActivity(new Intent(CursosActivity.this, LoginActivity.class));
            finish();
        });

        int userId = getIntent().getIntExtra("userid", 3);
        Map<String, String> p = new HashMap<>();
        p.put("userid", String.valueOf(userId));

        MoodleApi.call("core_enrol_get_users_courses", p, new MoodleApi.Callback() {
            @Override public void onSuccess(String json) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONArray arr = new org.json.JSONArray(json);
                        rv.setAdapter(new CursoAdapter(arr, (courseId, nombre) -> {
                            Intent i = new Intent(CursosActivity.this, ActividadesActivity.class);
                            i.putExtra("courseid", courseId);
                            startActivity(i);
                        }));
                    } catch (Exception e) {
                        Toast.makeText(CursosActivity.this, getString(R.string.error_generico, json), Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override public void onError(String m) {
                runOnUiThread(() -> Toast.makeText(CursosActivity.this, getString(R.string.error_red, m), Toast.LENGTH_LONG).show());
            }
        });
    }
}