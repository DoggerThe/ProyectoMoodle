package com.example.moodleapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;

import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        UiUtils.aplicarInsets(this);

        Button btnLogin = findViewById(R.id.btnLoginGoogle);
        TextView txtEstado = findViewById(R.id.txtEstadoLogin);

        CredentialManager credentialManager = CredentialManager.create(this);

        btnLogin.setOnClickListener(v -> {
            txtEstado.setText(R.string.login_abriendo_selector);

            GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(getString(R.string.default_web_client_id))
                    .build();

            GetCredentialRequest request = new GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build();

            credentialManager.getCredentialAsync(
                this, request, new CancellationSignal(), Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override public void onResult(GetCredentialResponse result) {
                        Credential credential = result.getCredential();
                        if (credential instanceof CustomCredential &&
                            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
                            GoogleIdTokenCredential google =
                                    GoogleIdTokenCredential.createFrom(((CustomCredential) credential).getData());
                            String correo = google.getId();
                            runOnUiThread(() -> validarCorreoEnMoodle(correo, txtEstado));
                        } else {
                            runOnUiThread(() -> txtEstado.setText(R.string.login_credencial_no_reconocida));
                        }
                    }
                    @Override public void onError(GetCredentialException e) {
                        runOnUiThread(() -> txtEstado.setText(getString(R.string.login_error, e.getMessage())));
                    }
                });
        });
    }

    private void validarCorreoEnMoodle(String correo, TextView txtEstado) {
        txtEstado.setText(getString(R.string.login_verificando, correo));

        Map<String, String> p = new HashMap<>();
        p.put("field", "email");
        p.put("values[0]", correo);

        MoodleApi.call("core_user_get_users_by_field", p, new MoodleApi.Callback() {
            @Override public void onSuccess(String json) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONArray arr = new org.json.JSONArray(json);
                        if (arr.length() > 0) {
                            int userId = arr.getJSONObject(0).getInt("id");
                            Intent i = new Intent(LoginActivity.this, CursosActivity.class);
                            i.putExtra("userid", userId);
                            startActivity(i);
                            finish();
                        } else {
                            txtEstado.setText(getString(R.string.login_correo_no_registrado, correo));
                        }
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
