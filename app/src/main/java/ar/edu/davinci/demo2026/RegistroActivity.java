
package ar.edu.davinci.demo2026;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegistroActivity extends AppCompatActivity {

    private EditText etNombreRegistro;
    private EditText etCorreoRegistro;
    private EditText etContrasenaRegistro;
    private EditText etConfirmarContrasena;

    private Button btnCrearCuenta;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        // Vinculamos los elementos del XML con Java.
        etNombreRegistro = findViewById(R.id.etNombreRegistro);
        etCorreoRegistro = findViewById(R.id.etCorreoRegistro);
        etContrasenaRegistro = findViewById(R.id.etContrasenaRegistro);
        etConfirmarContrasena = findViewById(R.id.etConfirmarContrasena);

        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);

        TextView txtVolverLogin = findViewById(R.id.txtVolverLogin);

        // Inicializamos Firebase Authentication.
        firebaseAuth = FirebaseAuth.getInstance();

        // Botón para crear una cuenta.
        btnCrearCuenta.setOnClickListener(v -> registrarUsuario());

        // Enlace para regresar al Login.
        txtVolverLogin.setOnClickListener(v -> finish());
    }

    private void registrarUsuario() {

        String nombre = etNombreRegistro.getText().toString().trim();
        String correo = etCorreoRegistro.getText().toString().trim();
        String contrasena = etContrasenaRegistro.getText().toString();
        String confirmar = etConfirmarContrasena.getText().toString();

        // Validamos el nombre.
        if (nombre.isEmpty()) {
            etNombreRegistro.setError("Ingresá tu nombre");
            etNombreRegistro.requestFocus();
            return;
        }

        // Validamos el correo.
        if (correo.isEmpty()
                || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {

            etCorreoRegistro.setError("Ingresá un correo válido");
            etCorreoRegistro.requestFocus();
            return;
        }

        // Firebase requiere al menos 6 caracteres.
        if (contrasena.length() < 6) {
            etContrasenaRegistro.setError(
                    "La contraseña debe tener al menos 6 caracteres"
            );
            etContrasenaRegistro.requestFocus();
            return;
        }

        // Comprobamos que ambas contraseñas coincidan.
        if (!contrasena.equals(confirmar)) {
            etConfirmarContrasena.setError(
                    "Las contraseñas no coinciden"
            );
            etConfirmarContrasena.requestFocus();
            return;
        }

        btnCrearCuenta.setEnabled(false);

        // Creamos la cuenta en Firebase Authentication.
        firebaseAuth.createUserWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        btnCrearCuenta.setEnabled(true);

                        Toast.makeText(
                                RegistroActivity.this,
                                "No se pudo crear la cuenta. Revisá los datos.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    FirebaseUser usuario = firebaseAuth.getCurrentUser();

                    if (usuario == null) {
                        btnCrearCuenta.setEnabled(true);
                        Toast.makeText(
                                RegistroActivity.this,
                                "No se pudo obtener el usuario registrado.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    // Guardamos el nombre en el perfil de Firebase Auth.
                    UserProfileChangeRequest perfil =
                            new UserProfileChangeRequest.Builder()
                                    .setDisplayName(nombre)
                                    .build();

                    usuario.updateProfile(perfil)
                            .addOnCompleteListener(this, perfilTask -> {

                                if (!perfilTask.isSuccessful()) {
                                    Toast.makeText(
                                            RegistroActivity.this,
                                            "Cuenta creada, pero no se pudo guardar el nombre.",
                                            Toast.LENGTH_LONG
                                    ).show();
                                } else {
                                    Toast.makeText(
                                            RegistroActivity.this,
                                            "¡Cuenta creada correctamente!",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }

                                // Firebase deja la sesión iniciada al registrar.
                                // Abrimos la Agenda.
                                Intent intent = new Intent(
                                        RegistroActivity.this,
                                        MainActivity.class
                                );

                                intent.addFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK
                                                | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                );

                                startActivity(intent);
                                finish();
                            });
                });
    }
}
