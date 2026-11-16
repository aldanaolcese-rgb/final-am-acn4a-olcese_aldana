
package ar.edu.davinci.demo2026;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AgregarPacienteActivity extends AppCompatActivity {

    private EditText etNombrePaciente;
    private EditText etDniPaciente;
    private EditText etTelefonoPaciente;
    private EditText etCorreoPaciente;

    private Button btnGuardarPaciente;
    private Button btnCancelarPaciente;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    private boolean modoEdicion = false;
    private String pacienteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_paciente);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etNombrePaciente = findViewById(R.id.etNombrePaciente);
        etDniPaciente = findViewById(R.id.etDniPaciente);
        etTelefonoPaciente = findViewById(R.id.etTelefonoPaciente);
        etCorreoPaciente = findViewById(R.id.etCorreoPaciente);

        btnGuardarPaciente = findViewById(R.id.btnGuardarPaciente);
        btnCancelarPaciente = findViewById(R.id.btnCancelarPaciente);

        btnGuardarPaciente.setOnClickListener(v -> guardarPaciente());

        btnCancelarPaciente.setOnClickListener(v -> finish());

        // Comprobamos si abrimos el formulario para editar.
        modoEdicion = getIntent().getBooleanExtra("modoEdicion", false);

        if (modoEdicion) {

            pacienteId = getIntent().getStringExtra("pacienteId");

            String nombre = getIntent().getStringExtra("nombre");
            String dni = getIntent().getStringExtra("dni");
            String telefono = getIntent().getStringExtra("telefono");
            String correo = getIntent().getStringExtra("correo");

            // Cargamos los datos actuales del paciente.
            etNombrePaciente.setText(nombre);
            etDniPaciente.setText(dni);
            etTelefonoPaciente.setText(telefono);
            etCorreoPaciente.setText(correo);

            // No permitimos modificar el DNI.
            etDniPaciente.setEnabled(false);

            // Cambiamos los textos del formulario.
            TextView txtTitulo = findViewById(R.id.txtTituloFormularioPaciente);
            txtTitulo.setText(R.string.paciente_editar_titulo);
            btnGuardarPaciente.setText(R.string.paciente_actualizar);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (firebaseAuth.getCurrentUser() == null) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(intent);
            finish();
        }
    }

    private void guardarPaciente() {

        String nombre = etNombrePaciente.getText().toString().trim();
        String dni = etDniPaciente.getText().toString().trim();
        String telefono = etTelefonoPaciente.getText().toString().trim();
        String correo = etCorreoPaciente.getText().toString().trim();

        // Validar nombre
        if (nombre.isEmpty()) {
            etNombrePaciente.setError("Ingresá el nombre completo");
            etNombrePaciente.requestFocus();
            return;
        }

        // Validar DNI
        if (!dni.matches("\\d{7,8}")) {
            etDniPaciente.setError("El DNI debe tener 7 u 8 números");
            etDniPaciente.requestFocus();
            return;
        }

        // Validar teléfono
        String telefonoNumeros = telefono.replaceAll("[^0-9]", "");

        if (telefonoNumeros.length() < 8 ||
                telefonoNumeros.length() > 15) {
            etTelefonoPaciente.setError("Ingresá un teléfono válido");
            etTelefonoPaciente.requestFocus();
            return;
        }

        // Validar correo solo si fue completado
        if (!correo.isEmpty() &&
                !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreoPaciente.setError("Ingresá un correo válido");
            etCorreoPaciente.requestFocus();
            return;
        }

        FirebaseUser usuario = firebaseAuth.getCurrentUser();

        if (usuario == null) {
            Toast.makeText(
                    this,
                    "Tu sesión finalizó. Iniciá sesión nuevamente.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Si estamos editando, actualizamos el paciente existente.
        if (modoEdicion) {

            if (pacienteId == null || pacienteId.isEmpty()) {
                Toast.makeText(
                        this,
                        "No se pudo identificar al paciente",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Map<String, Object> cambios = new HashMap<>();
            cambios.put("nombre", nombre);
            cambios.put("telefono", telefono);
            cambios.put("correo", correo);

            btnGuardarPaciente.setEnabled(false);

            db.collection("usuarios")
                    .document(usuario.getUid())
                    .collection("pacientes")
                    .document(pacienteId)
                    .update(cambios)
                    .addOnSuccessListener(unused -> {

                        Toast.makeText(
                                this,
                                "Paciente actualizado correctamente",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    })
                    .addOnFailureListener(e -> {

                        btnGuardarPaciente.setEnabled(true);

                        Toast.makeText(
                                this,
                                "Error al actualizar: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });

            return;
        }

        // Preparar los datos del paciente
        Map<String, Object> paciente = new HashMap<>();
        paciente.put("nombre", nombre);
        paciente.put("dni", dni);
        paciente.put("telefono", telefono);
        paciente.put("correo", correo);

        btnGuardarPaciente.setEnabled(false);

        // Guardar dentro de la cuenta del usuario
        db.collection("usuarios")
                .document(usuario.getUid())
                .collection("pacientes")
                .document(dni)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {
                        etDniPaciente.setError(
                                "Ya existe un paciente con este DNI"
                        );
                        etDniPaciente.requestFocus();
                        btnGuardarPaciente.setEnabled(true);
                        return;
                    }

                    db.collection("usuarios")
                            .document(usuario.getUid())
                            .collection("pacientes")
                            .document(dni)
                            .set(paciente)
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        this,
                                        "Paciente guardado correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnGuardarPaciente.setEnabled(true);

                                Toast.makeText(
                                        this,
                                        "Error al guardar: " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnGuardarPaciente.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Error al verificar el DNI: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
