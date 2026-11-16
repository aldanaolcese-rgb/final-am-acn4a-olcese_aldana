package ar.edu.davinci.demo2026;

import android.content.Intent;
import com.google.firebase.auth.FirebaseAuth;
import android.graphics.Typeface;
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


public class MainActivity extends AppCompatActivity {


    private String[][] nuevosTurnos = {
            {"15:30", "Sofía Martínez", "Consulta presencial", "Pendiente"},
            {"16:30", "Martín López", "Consulta virtual", "Confirmado"},
            {"17:15", "Valentina Gómez", "Consulta presencial", "Pendiente"}
    };


    private int proximoTurno = 0;


    private int cantidadTurnos = 3;
    private int cantidadConfirmados = 2;
    private int cantidadPendientes = 1;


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


        btnAgregarTurno.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {


                if (proximoTurno < nuevosTurnos.length) {

                    String hora = nuevosTurnos[proximoTurno][0];
                    String nombre = nuevosTurnos[proximoTurno][1];
                    String modalidad = nuevosTurnos[proximoTurno][2];
                    String estado = nuevosTurnos[proximoTurno][3];



                    int paddingTarjeta =
                            getResources().getDimensionPixelSize(
                                    R.dimen.appointment_card_padding
                            );

                    int margenTurno =
                            getResources().getDimensionPixelSize(
                                    R.dimen.spacing_medium
                            );

                    int anchoHora =
                            getResources().getDimensionPixelSize(
                                    R.dimen.appointment_time_width
                            );



                    LinearLayout nuevoTurno =
                            new LinearLayout(MainActivity.this);

                    nuevoTurno.setOrientation(LinearLayout.HORIZONTAL);

                    nuevoTurno.setPadding(
                            paddingTarjeta,
                            paddingTarjeta,
                            paddingTarjeta,
                            paddingTarjeta
                    );


                    nuevoTurno.setBackgroundResource(
                            R.drawable.bg_card
                    );


                    LinearLayout.LayoutParams parametrosTurno =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    parametrosTurno.setMargins(
                            0,
                            margenTurno,
                            0,
                            0
                    );

                    nuevoTurno.setLayoutParams(parametrosTurno);



                    TextView txtHora =
                            new TextView(MainActivity.this);

                    txtHora.setText(hora);
                    txtHora.setTextSize(16);
                    txtHora.setTextColor(
                            getColor(R.color.tempus_primary)
                    );
                    txtHora.setTypeface(null, Typeface.BOLD);


                    LinearLayout.LayoutParams parametrosHora =
                            new LinearLayout.LayoutParams(
                                    anchoHora,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    txtHora.setLayoutParams(parametrosHora);



                    LinearLayout datosTurno =
                            new LinearLayout(MainActivity.this);

                    datosTurno.setOrientation(
                            LinearLayout.VERTICAL
                    );


                    LinearLayout.LayoutParams parametrosDatos =
                            new LinearLayout.LayoutParams(
                                    0,
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    1
                            );

                    datosTurno.setLayoutParams(parametrosDatos);



                    TextView txtNombre =
                            new TextView(MainActivity.this);

                    txtNombre.setText(nombre);
                    txtNombre.setTextSize(16);
                    txtNombre.setTextColor(
                            getColor(R.color.tempus_text_primary)
                    );
                    txtNombre.setTypeface(null, Typeface.BOLD);



                    TextView txtModalidad =
                            new TextView(MainActivity.this);

                    txtModalidad.setText(modalidad);
                    txtModalidad.setTextSize(13);
                    txtModalidad.setTextColor(
                            getColor(R.color.tempus_text_secondary)
                    );



                    TextView txtEstado =
                            new TextView(MainActivity.this);

                    txtEstado.setText(estado);
                    txtEstado.setTextSize(13);



                    if (estado.equals("Confirmado")) {

                        txtEstado.setTextColor(
                                getColor(R.color.tempus_success)
                        );

                    } else {

                        txtEstado.setTextColor(
                                getColor(R.color.tempus_warning)
                        );
                    }



                    datosTurno.addView(txtNombre);
                    datosTurno.addView(txtModalidad);
                    datosTurno.addView(txtEstado);



                    nuevoTurno.addView(txtHora);
                    nuevoTurno.addView(datosTurno);



                    contenedorTurnos.addView(nuevoTurno);



                    cantidadTurnos++;

                    txtCantidadTurnos.setText(
                            String.valueOf(cantidadTurnos)
                    );



                    if (estado.equals("Confirmado")) {

                        cantidadConfirmados++;

                        txtConfirmados.setText(
                                String.valueOf(cantidadConfirmados)
                        );

                    } else {

                        cantidadPendientes++;

                        txtPendientes.setText(
                                String.valueOf(cantidadPendientes)
                        );
                    }



                    proximoTurno++;

                } else {


                    Toast.makeText(
                            MainActivity.this,
                            "No hay más turnos para agregar",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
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
        }
    }



}