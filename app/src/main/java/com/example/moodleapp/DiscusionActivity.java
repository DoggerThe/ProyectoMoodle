package com.example.moodleapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.Map;

public class DiscusionActivity extends AppCompatActivity {

    private int discussionId;
    private int postPadreId = 0;
    private RecyclerView rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_discusion);
        UiUtils.aplicarInsets(this);

        discussionId = getIntent().getIntExtra("discussionid", 0);
        String asunto = getIntent().getStringExtra("asunto");
        TextView txtAsuntoActual = findViewById(R.id.txtAsuntoActual);
        txtAsuntoActual.setText(asunto != null ? asunto : getString(R.string.discusion_titulo_defecto));

        rv = findViewById(R.id.rvPosts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        UiUtils.agregarDivisor(rv, this);

        EditText edtAsunto = findViewById(R.id.edtAsuntoRespuesta);
        EditText edtMensaje = findViewById(R.id.edtMensajeRespuesta);
        Button btnPublicar = findViewById(R.id.btnPublicar);
        TextView txtEstado = findViewById(R.id.txtEstadoPost);

        cargarPosts(txtEstado);

        btnPublicar.setOnClickListener(v -> {
            String asuntoResp = edtAsunto.getText().toString();
            String mensajeResp = edtMensaje.getText().toString();
            if (mensajeResp.trim().isEmpty()) {
                Toast.makeText(this, R.string.discusion_falta_mensaje, Toast.LENGTH_SHORT).show();
                return;
            }
            if (postPadreId == 0) {
                Toast.makeText(this, R.string.discusion_no_cargada, Toast.LENGTH_SHORT).show();
                return;
            }
            btnPublicar.setEnabled(false);
            txtEstado.setText(R.string.discusion_publicando);

            Map<String, String> p = new HashMap<>();
            p.put("postid", String.valueOf(postPadreId));
            p.put("subject", asuntoResp.trim().isEmpty() ? getString(R.string.discusion_re_asunto, asunto) : asuntoResp);
            p.put("message", mensajeResp);

            MoodleApi.call("mod_forum_add_discussion_post", p, new MoodleApi.Callback() {
                @Override public void onSuccess(String json) {
                    runOnUiThread(() -> {
                        btnPublicar.setEnabled(true);
                        if (json != null && json.contains("\"exception\"")) {
                            txtEstado.setText(getString(R.string.discusion_error_publicar, json));
                        } else {
                            txtEstado.setText(R.string.discusion_publicado_ok);
                            edtAsunto.setText("");
                            edtMensaje.setText("");
                            cargarPosts(txtEstado);
                        }
                    });
                }
                @Override public void onError(String m) {
                    runOnUiThread(() -> {
                        btnPublicar.setEnabled(true);
                        txtEstado.setText(getString(R.string.discusion_red_publicar, m));
                    });
                }
            });
        });
    }

    private void cargarPosts(TextView txtEstado) {
        Map<String, String> p = new HashMap<>();
        p.put("discussionid", String.valueOf(discussionId));

        MoodleApi.call("mod_forum_get_discussion_posts", p, new MoodleApi.Callback() {
            @Override public void onSuccess(String json) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject o = new org.json.JSONObject(json);
                        org.json.JSONArray posts = o.getJSONArray("posts");
                        if (posts.length() > 0) {
                            postPadreId = posts.getJSONObject(0).getInt("id");
                        }
                        rv.setAdapter(new PostAdapter(posts));
                    } catch (Exception e) {
                        txtEstado.setText(getString(R.string.error_generico, json));
                    }
                });
            }
            @Override public void onError(String m) {
                runOnUiThread(() -> txtEstado.setText(getString(R.string.error_red, m)));
            }
        });
    }
}
