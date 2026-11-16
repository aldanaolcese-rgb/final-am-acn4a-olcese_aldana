
package ar.edu.davinci.demo2026;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.TextView;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import androidx.appcompat.app.AlertDialog;

public class PacientesActivity extends AppCompatActivity {

    private LinearLayout contenedorPacientes;
    private TextView txtSinPacientes;
    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pacientes);

        // Conectamos la lista de pacientes con el XML.
        contenedorPacientes = findViewById(R.id.contenedorPacientes);
        txtSinPacientes = findViewById(R.id.txtSinPacientes);

        // Inicializamos Firebase Firestore.
        db = FirebaseFirestore.getInstance();



        // Botón para agregar un nuevo paciente.
        Button btnAgregarPaciente = findViewById(R.id.btnAgregarPaciente);

        // Abrir el formulario para registrar un paciente.
        btnAgregarPaciente.setOnClickListener(v -> {

            Intent intent = new Intent(
                    PacientesActivity.this,
                    AgregarPacienteActivity.class
            );

            startActivity(intent);
        });


        // Buscamos los botones de la barra inferior.
        LinearLayout navAgenda = findViewById(R.id.navAgenda);
        LinearLayout navPacientes = findViewById(R.id.navPacientes);
        LinearLayout navEstadisticas = findViewById(R.id.navEstadisticas);
        LinearLayout navConfiguracion = findViewById(R.id.navConfiguracion);

        // Volver a Agenda.
        navAgenda.setOnClickListener(v -> {
            finish();
        });

        // Ya estamos en Pacientes.
        navPacientes.setOnClickListener(v -> {
            // No hacemos nada.
        });


        navEstadisticas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    PacientesActivity.this,
                    EstadisticasActivity.class
            );
            startActivity(intent);
        });

        navConfiguracion.setOnClickListener(v -> {
            Intent intent = new Intent(
                    PacientesActivity.this,
                    ConfiguracionActivity.class
            );
            startActivity(intent);
        });

        // Ajustamos la pantalla para las barras del sistema.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }


    private void cargarPacientes() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("usuarios")
                .document(uid)
                .collection("pacientes")
                .get()
                .addOnSuccessListener(documentos -> {

                    // Limpiamos la lista para evitar tarjetas repetidas.
                    contenedorPacientes.removeAllViews();

                    if (documentos.isEmpty()) {
                        txtSinPacientes.setVisibility(View.VISIBLE);
                        return;
                    }

                    txtSinPacientes.setVisibility(View.GONE);

                    for (QueryDocumentSnapshot documento : documentos) {

                        String nombre = documento.getString("nombre");
                        String dni = documento.getString("dni");
                        String telefono = documento.getString("telefono");
                        String correo = documento.getString("correo");

                        // Obtenemos el ID del paciente en Firestore.
                        String pacienteId = documento.getId();

                        crearTarjetaPaciente(
                                pacienteId,
                                nombre,
                                dni,
                                telefono,
                                correo
                        );
                    }

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            this,
                            "Error al cargar pacientes: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }


    private void crearTarjetaPaciente(
            String pacienteId,
            String nombre,
            String dni,
            String telefono,
            String correo
    ) {

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);

        int padding = dp(16);
        tarjeta.setPadding(padding, padding, padding, padding);

        // Fondo blanco con esquinas redondeadas.
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(getColor(R.color.tempus_surface));
        fondo.setCornerRadius(dp(20));
        tarjeta.setBackground(fondo);

        // Nombre del paciente.
        TextView txtNombre = new TextView(this);
        txtNombre.setText(nombre != null ? nombre : "");
        txtNombre.setTextColor(getColor(R.color.tempus_text_primary));
        txtNombre.setTextSize(18);
        txtNombre.setTypeface(null, Typeface.BOLD);

        tarjeta.addView(txtNombre);

        // DNI.
        agregarDatoPaciente(
                tarjeta,
                "DNI: " + (dni != null ? dni : "")
        );

        // Teléfono.
        agregarDatoPaciente(
                tarjeta,
                "Teléfono: " + (telefono != null ? telefono : "")
        );

        // Correo, solamente si fue completado.
        if (correo != null && !correo.isEmpty()) {
            agregarDatoPaciente(tarjeta, "Correo: " + correo);
        }


        // Creamos el botón Editar paciente.
        Button btnEditar = new Button(this);
        btnEditar.setText(R.string.paciente_editar);
        btnEditar.setTextColor(getColor(R.color.white));
        btnEditar.setBackgroundTintList(
                getColorStateList(R.color.tempus_primary)
        );

        // Agregamos un espacio arriba del botón.
        LinearLayout.LayoutParams parametrosBoton =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosBoton.topMargin = dp(16);

        // Agregamos el botón a la tarjeta.
        tarjeta.addView(btnEditar, parametrosBoton);

        // Acción al presionar Editar paciente.
        btnEditar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    PacientesActivity.this,
                    AgregarPacienteActivity.class
            );

            intent.putExtra("modoEdicion", true);
            intent.putExtra("pacienteId", pacienteId);
            intent.putExtra("nombre", nombre);
            intent.putExtra("dni", dni);
            intent.putExtra("telefono", telefono);
            intent.putExtra("correo", correo);

            startActivity(intent);
        });


        // Creamos el botón Eliminar paciente.
        Button btnEliminar = new Button(this);
        btnEliminar.setText(R.string.paciente_eliminar);
        btnEliminar.setTextColor(getColor(R.color.tempus_warning));
        btnEliminar.setBackgroundTintList(
                getColorStateList(R.color.tempus_warning_background)
        );

        LinearLayout.LayoutParams parametrosEliminar =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosEliminar.topMargin = dp(8);

        tarjeta.addView(btnEliminar, parametrosEliminar);

        // Pedimos confirmación antes de eliminar.
        btnEliminar.setOnClickListener(v -> {

            new AlertDialog.Builder(PacientesActivity.this)
                    .setTitle(R.string.paciente_eliminar_titulo)
                    .setMessage(
                            getString(R.string.paciente_eliminar_mensaje)
                                    + "\n\n" + nombre
                    )
                    .setNegativeButton(
                            R.string.paciente_eliminar_cancelar,
                            (dialog, which) -> dialog.dismiss()
                    )
                    .setPositiveButton(
                            R.string.paciente_eliminar_confirmar,
                            (dialog, which) -> eliminarPaciente(pacienteId)
                    )
                    .show();
        });






        // Espacio entre tarjetas.
        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametros.bottomMargin = dp(12);

        contenedorPacientes.addView(tarjeta, parametros);
    }



    private void eliminarPaciente(String pacienteId) {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "La sesión finalizó. Iniciá sesión nuevamente.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("usuarios")
                .document(uid)
                .collection("pacientes")
                .document(pacienteId)
                .delete()
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            R.string.paciente_eliminado,
                            Toast.LENGTH_SHORT
                    ).show();

                    // Actualizamos la lista de pacientes.
                    cargarPacientes();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error al eliminar: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }







    private void agregarDatoPaciente(
            LinearLayout tarjeta,
            String texto
    ) {

        TextView dato = new TextView(this);
        dato.setText(texto);
        dato.setTextColor(getColor(R.color.tempus_text_secondary));
        dato.setTextSize(14);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametros.topMargin = dp(8);

        tarjeta.addView(dato, parametros);
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density + 0.5f);
    }





    //Pacientes redirija a Login si no hay una sesión iniciada.
    @Override
    protected void onStart() {
        super.onStart();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {

            Intent intent = new Intent(
                    PacientesActivity.this,
                    LoginActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        } else {
            cargarPacientes();
        }
    }
}
