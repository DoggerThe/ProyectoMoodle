package com.example.moodleapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class TareaActivity extends AppCompatActivity {

    private int assignmentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarea);
        UiUtils.aplicarInsets(this);

        assignmentId = getIntent().getIntExtra("assignmentid", 0);
        int courseId = getIntent().getIntExtra("courseid", 0);

        TextView txtNombre = findViewById(R.id.txtNombreTarea);
        TextView txtFecha = findViewById(R.id.txtFechaEntrega);
        TextView txtDescripcion = findViewById(R.id.txtDescripcionTarea);
        EditText edtRespuesta = findViewById(R.id.edtRespuesta);
        Button btnEnviar = findViewById(R.id.btnEnviarTarea);
        TextView txtEstado = findViewById(R.id.txtEstadoEnvio);

        Map<String, String> p = new HashMap<>();
        p.put("courseids[0]", String.valueOf(courseId));

        MoodleApi.call("mod_assign_get_assignments", p, new MoodleApi.Callback() {
            @Override public void onSuccess(String json) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject o = new org.json.JSONObject(json);
                        org.json.JSONArray cursos = o.getJSONArray("courses");
                        org.json.JSONObject encontrada = null;
                        for (int c = 0; c < cursos.length() && encontrada == null; c++) {
                            org.json.JSONArray assigns = cursos.getJSONObject(c).getJSONArray("assignments");
                            for (int a = 0; a < assigns.length(); a++) {
                                org.json.JSONObject as = assigns.getJSONObject(a);
                                if (as.getInt("id") == assignmentId) { encontrada = as; break; }
                            }
                        }
                        if (encontrada != null) {
                            txtNombre.setText(encontrada.getString("name"));
                            long duedate = encontrada.optLong("duedate", 0);
                            txtFecha.setText(duedate > 0
                                    ? getString(R.string.tarea_entrega_hasta, new Date(duedate * 1000L))
                                    : getString(R.string.tarea_sin_fecha_limite));
                            txtDescripcion.setText(android.text.Html.fromHtml(
                                    encontrada.optString("intro", ""), android.text.Html.FROM_HTML_MODE_LEGACY));
                        } else {
                            txtNombre.setText(R.string.tarea_titulo_defecto);
                            txtEstado.setText(getString(R.string.tarea_no_encontrada, courseId));
                        }
                    } catch (Exception e) {
                        txtEstado.setText(getString(R.string.tarea_error_leer, json));
                    }
                });
            }
            @Override public void onError(String m) {
                runOnUiThread(() -> txtEstado.setText(getString(R.string.error_red, m)));
            }
        });

        btnEnviar.setOnClickListener(v -> {
            String texto = edtRespuesta.getText().toString();
            if (texto.trim().isEmpty()) {
                Toast.makeText(this, R.string.tarea_falta_respuesta, Toast.LENGTH_SHORT).show();
                return;
            }
            btnEnviar.setEnabled(false);
            txtEstado.setText(R.string.tarea_guardando);

            Map<String, String> p1 = new HashMap<>();
            p1.put("assignmentid", String.valueOf(assignmentId));
            p1.put("plugindata[onlinetext_editor][text]", texto);
            p1.put("plugindata[onlinetext_editor][format]", "1");
            p1.put("plugindata[onlinetext_editor][itemid]", "0");

            MoodleApi.call("mod_assign_save_submission", p1, new MoodleApi.Callback() {
                @Override public void onSuccess(String json) {
                    runOnUiThread(() -> {
                        if (json != null && json.contains("\"exception\"")) {
                            txtEstado.setText(getString(R.string.tarea_error_guardar, json));
                            btnEnviar.setEnabled(true);
                            return;
                        }
                        txtEstado.setText(R.string.tarea_confirmando);
                        Map<String, String> p2 = new HashMap<>();
                        p2.put("assignmentid", String.valueOf(assignmentId));
                        p2.put("acceptsubmissionstatement", "1");
                        MoodleApi.call("mod_assign_submit_for_grading", p2, new MoodleApi.Callback() {
                            @Override public void onSuccess(String json2) {
                                runOnUiThread(() -> {
                                    btnEnviar.setEnabled(true);
                                    if (json2 != null && json2.contains("\"exception\"")) {
                                        txtEstado.setText(getString(R.string.tarea_error_confirmar, json2));
                                    } else {
                                        txtEstado.setText(R.string.tarea_entregada_ok);
                                    }
                                });
                            }
                            @Override public void onError(String m2) {
                                runOnUiThread(() -> {
                                    btnEnviar.setEnabled(true);
                                    txtEstado.setText(getString(R.string.tarea_red_confirmar, m2));
                                });
                            }
                        });
                    });
                }
                @Override public void onError(String m) {
                    runOnUiThread(() -> {
                        btnEnviar.setEnabled(true);
                        txtEstado.setText(getString(R.string.tarea_red_guardar, m));
                    });
                }
            });
        });
    }
}
