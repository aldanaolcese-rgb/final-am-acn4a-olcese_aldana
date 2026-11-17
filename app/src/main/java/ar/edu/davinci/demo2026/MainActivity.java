package ar.edu.davinci.demo2026;

import android.content.Intent;
import com.google.firebase.auth.FirebaseAuth;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseAuth;


public class MainActivity extends AppCompatActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Button btnAgregarTurno = findViewById(R.id.btnAgregarTurno);
        LinearLayout contenedorTurnos = findViewById(R.id.contenedorTurnos);
        TextView txtCantidadTurnos = findViewById(R.id.txtCantidadTurnos);
        TextView txtConfirmados = findViewById(R.id.txtConfirmados);
        TextView txtPendientes = findViewById(R.id.txtPendientes);
        LinearLayout navAgenda = findViewById(R.id.navAgenda);
        LinearLayout navPacientes = findViewById(R.id.navPacientes);
        LinearLayout navEstadisticas = findViewById(R.id.navEstadisticas);
        LinearLayout navConfiguracion = findViewById(R.id.navConfiguracion);

        View.OnClickListener mantenimientoListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Toast.makeText(
                        MainActivity.this,
                        getString(R.string.mensaje_mantenimiento),
                        Toast.LENGTH_SHORT
                ).show();
            }
        };


        navAgenda.setOnClickListener(v -> {
            // Ya estamos en la pantalla Agenda.
        });

        navPacientes.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PacientesActivity.class);
            startActivity(intent);
        });

        navEstadisticas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    EstadisticasActivity.class
            );
            startActivity(intent);
        });

        navConfiguracion.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    ConfiguracionActivity.class
            );
            startActivity(intent);
        });


        btnAgregarTurno.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AgregarTurnoActivity.class
            );
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars =
                            insets.getInsets(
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




    private void cargarTurnos() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        LinearLayout contenedorTurnos = findViewById(R.id.contenedorTurnos);

        db.collection("usuarios")
                .document(uid)
                .collection("turnos")
                .get()
                .addOnSuccessListener(documentos -> {

                    contenedorTurnos.removeAllViews();

                    for (QueryDocumentSnapshot documento : documentos) {

                        String nombre = documento.getString("nombrePaciente");
                        String fecha = documento.getString("fecha");
                        String hora = documento.getString("hora");
                        String modalidad = documento.getString("modalidad");
                        String estado = documento.getString("estado");


                        LinearLayout tarjeta = new LinearLayout(this);
                        tarjeta.setOrientation(LinearLayout.HORIZONTAL);
                        tarjeta.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        tarjeta.setBackgroundResource(R.drawable.bg_card);

                        int padding = (int) (14 * getResources().getDisplayMetrics().density);
                        tarjeta.setPadding(padding, padding, padding, padding);

// Hora del turno
                        TextView txtHora = new TextView(this);
                        txtHora.setText(hora != null ? hora : "--:--");
                        txtHora.setTextSize(16);
                        txtHora.setTypeface(null, android.graphics.Typeface.BOLD);
                        txtHora.setTextColor(getColor(R.color.tempus_primary));

                        LinearLayout.LayoutParams parametrosHora =
                                new LinearLayout.LayoutParams(
                                        (int) (65 * getResources().getDisplayMetrics().density),
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        tarjeta.addView(txtHora, parametrosHora);

// Contenedor de información
                        LinearLayout informacion = new LinearLayout(this);
                        informacion.setOrientation(LinearLayout.VERTICAL);

                        LinearLayout.LayoutParams parametrosInfo =
                                new LinearLayout.LayoutParams(
                                        0,
                                        LinearLayout.LayoutParams.WRAP_CONTENT,
                                        1
                                );

// Nombre del paciente
                        TextView txtNombre = new TextView(this);
                        txtNombre.setText(nombre != null ? nombre : "Sin nombre");
                        txtNombre.setTextSize(16);
                        txtNombre.setTypeface(null, android.graphics.Typeface.BOLD);
                        txtNombre.setTextColor(getColor(R.color.tempus_text_primary));
                        informacion.addView(txtNombre);

// Fecha y modalidad
                        TextView txtDetalle = new TextView(this);

                        String fechaVisible = fecha != null ? fecha : "Sin fecha";

                        if (fecha != null && fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {
                            String[] partes = fecha.split("-");
                            fechaVisible = partes[2] + "/" + partes[1] + "/" + partes[0];
                        }

                        txtDetalle.setText(fechaVisible + " · "
                                + (modalidad != null ? modalidad : "Sin modalidad"));

                        txtDetalle.setTextSize(14);
                        txtDetalle.setTextColor(getColor(R.color.tempus_text_secondary));
                        informacion.addView(txtDetalle);

// Estado del turno
                        TextView txtEstado = new TextView(this);
                        txtEstado.setText(estado != null ? estado : "Pendiente");
                        txtEstado.setTextSize(14);

                        if ("Confirmado".equalsIgnoreCase(estado)) {
                            txtEstado.setTextColor(getColor(R.color.tempus_success));
                        } else {
                            txtEstado.setTextColor(getColor(R.color.tempus_warning));
                        }

                        informacion.addView(txtEstado);

                        tarjeta.addView(informacion, parametrosInfo);

                            // Espacio entre tarjetas
                        LinearLayout.LayoutParams parametrosTarjeta =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        parametrosTarjeta.topMargin =
                                (int) (8 * getResources().getDisplayMetrics().density);

                        contenedorTurnos.addView(tarjeta, parametrosTarjeta);

                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error al cargar turnos: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }




    @Override
    protected void onStart() {
        super.onStart();

        // Comprobamos si hay un usuario autenticado.
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {

            // Si no hay sesión, volvemos a Login.
            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );

            // Eliminamos las pantallas anteriores.
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );


            startActivity(intent);
            finish();
            return;
        }

        // Cargamos los turnos guardados en Firebase.
        cargarTurnos();
    }



}