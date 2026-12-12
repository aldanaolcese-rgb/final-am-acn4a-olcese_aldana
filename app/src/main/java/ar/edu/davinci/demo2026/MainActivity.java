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
import com.google.firebase.auth.FirebaseUser;
import android.net.Uri;
import android.widget.ImageView;
import com.bumptech.glide.Glide;



public class MainActivity extends AppCompatActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        actualizarFechaActual();


        // Obtenemos el usuario que inició sesión.
        FirebaseUser usuarioActual =
                FirebaseAuth.getInstance().getCurrentUser();

        if (usuarioActual != null) {

            // Mostramos el nombre del usuario que inició sesión.
            TextView txtNombreUsuario = findViewById(R.id.txtNombreUsuario);

            String nombreUsuario = usuarioActual.getDisplayName();

            if (nombreUsuario != null && !nombreUsuario.trim().isEmpty()) {
                txtNombreUsuario.setText(nombreUsuario);
            } else {
                txtNombreUsuario.setText(usuarioActual.getEmail());
            }

            ImageView imgPerfil = findViewById(R.id.imgPerfil);

            // Generamos un avatar único a partir del UID de Firebase.
            String avatarUrl = "https://api.dicebear.com/9.x/personas/png?seed="
                    + Uri.encode(usuarioActual.getUid());

            // Glide descarga la imagen y la muestra en el perfil.
            Glide.with(this)
                    .load(avatarUrl)
                    .placeholder(R.drawable.profile)
                    .error(R.drawable.profile)
                    .circleCrop()
                    .into(imgPerfil);
        }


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




    private void actualizarFechaActual() {

        TextView txtFecha = findViewById(R.id.txtFecha);

        java.text.SimpleDateFormat formatoFecha =
                new java.text.SimpleDateFormat(
                        "EEEE, d 'de' MMMM",
                        new java.util.Locale("es", "AR")
                );

        String fechaActual =
                formatoFecha.format(new java.util.Date());

        fechaActual = fechaActual.substring(0, 1)
                .toUpperCase(new java.util.Locale("es", "AR"))
                + fechaActual.substring(1);

        txtFecha.setText(fechaActual);
    }
    private void cargarTurnos() {

        // Verificamos que exista una sesión activa.
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        LinearLayout contenedorTurnos =
                findViewById(R.id.contenedorTurnos);

        // Obtenemos los turnos guardados en Firebase.
        db.collection("usuarios")
                .document(uid)
                .collection("turnos")
                .get()
                .addOnSuccessListener(documentos -> {

                    // Limpiamos las tarjetas anteriores.
                    contenedorTurnos.removeAllViews();

                    // Obtenemos la fecha actual.
                    java.text.SimpleDateFormat formatoFecha =
                            new java.text.SimpleDateFormat(
                                    "yyyy-MM-dd",
                                    java.util.Locale.US
                            );

                    String fechaHoy =
                            formatoFecha.format(new java.util.Date());

                    // Contadores de hoy.
                    int cantidadHoy = 0;
                    int cantidadConfirmados = 0;
                    int cantidadPendientes = 0;

                    for (QueryDocumentSnapshot turno : documentos) {

                        String fechaTurno = turno.getString("fecha");
                        String estadoTurno = turno.getString("estado");

                        if (fechaHoy.equals(fechaTurno)
                                && !"Cancelado".equalsIgnoreCase(estadoTurno)) {

                            cantidadHoy++;

                            if ("Confirmado".equalsIgnoreCase(estadoTurno)) {
                                cantidadConfirmados++;
                            }

                            if ("Pendiente".equalsIgnoreCase(estadoTurno)) {
                                cantidadPendientes++;
                            }
                        }
                    }

                    // Actualizamos los contadores de Agenda.
                    TextView txtCantidadTurnos =
                            findViewById(R.id.txtCantidadTurnos);

                    TextView txtConfirmados =
                            findViewById(R.id.txtConfirmados);

                    TextView txtPendientes =
                            findViewById(R.id.txtPendientes);

                    txtCantidadTurnos.setText(
                            String.valueOf(cantidadHoy)
                    );

                    txtConfirmados.setText(
                            String.valueOf(cantidadConfirmados)
                    );

                    txtPendientes.setText(
                            String.valueOf(cantidadPendientes)
                    );


                    LinearLayout contenedorSinTurnosHoy =
                            findViewById(R.id.contenedorSinTurnosHoy);

                    if (cantidadHoy == 0) {
                        contenedorSinTurnosHoy.setVisibility(View.VISIBLE);
                    } else {
                        contenedorSinTurnosHoy.setVisibility(View.GONE);
                    }


                    // Creamos una lista para ordenar los turnos.
                    java.util.List<QueryDocumentSnapshot> turnosOrdenados =
                            new java.util.ArrayList<>();

                    for (QueryDocumentSnapshot documento : documentos) {
                        turnosOrdenados.add(documento);
                    }

                        // Ordenamos primero por fecha y después por hora.
                    turnosOrdenados.sort((turno1, turno2) -> {

                        String fecha1 = turno1.getString("fecha");
                        String fecha2 = turno2.getString("fecha");

                        String hora1 = turno1.getString("hora");
                        String hora2 = turno2.getString("hora");

                        String fechaHora1 = (fecha1 != null ? fecha1 : "")
                                + " " + (hora1 != null ? hora1 : "");

                        String fechaHora2 = (fecha2 != null ? fecha2 : "")
                                + " " + (hora2 != null ? hora2 : "");

                        return fechaHora1.compareTo(fechaHora2);
                    });

                    // Creamos las tarjetas de los turnos.
                    for (QueryDocumentSnapshot documento : turnosOrdenados) {

                        String nombre = documento.getString("nombrePaciente");
                        String fecha = documento.getString("fecha");
                        String hora = documento.getString("hora");
                        String modalidad = documento.getString("modalidad");
                        String estado = documento.getString("estado");

                        // Contenedor principal de la tarjeta.
                        LinearLayout tarjeta = new LinearLayout(this);

                        tarjeta.setOrientation(LinearLayout.HORIZONTAL);
                        tarjeta.setGravity(
                                android.view.Gravity.CENTER_VERTICAL
                        );

                        tarjeta.setBackgroundResource(R.drawable.bg_card);

                        int padding = getResources().getDimensionPixelSize(
                                R.dimen.turno_tarjeta_padding
                        );

                        tarjeta.setPadding(
                                padding,
                                padding,
                                padding,
                                padding
                        );

                        // Hora del turno.
                        TextView txtHora = new TextView(this);

                        txtHora.setText(
                                hora != null
                                        ? hora
                                        : getString(R.string.turno_sin_hora)
                        );

                        txtHora.setTextSize(
                                android.util.TypedValue.COMPLEX_UNIT_PX,
                                getResources().getDimension(
                                        R.dimen.turno_texto_principal
                                )
                        );

                        txtHora.setTypeface(
                                null,
                                android.graphics.Typeface.BOLD
                        );

                        txtHora.setTextColor(
                                getColor(R.color.tempus_primary)
                        );

                        LinearLayout.LayoutParams parametrosHora =
                                new LinearLayout.LayoutParams(
                                        getResources().getDimensionPixelSize(
                                                R.dimen.turno_hora_ancho
                                        ),
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        tarjeta.addView(txtHora, parametrosHora);

                        // Contenedor de información.
                        LinearLayout informacion = new LinearLayout(this);
                        informacion.setOrientation(LinearLayout.VERTICAL);

                        LinearLayout.LayoutParams parametrosInfo =
                                new LinearLayout.LayoutParams(
                                        0,
                                        LinearLayout.LayoutParams.WRAP_CONTENT,
                                        1
                                );

                        // Nombre del paciente.
                        TextView txtNombre = new TextView(this);

                        txtNombre.setText(
                                nombre != null
                                        ? nombre
                                        : getString(R.string.turno_sin_nombre)
                        );

                        txtNombre.setTextSize(
                                android.util.TypedValue.COMPLEX_UNIT_PX,
                                getResources().getDimension(
                                        R.dimen.turno_texto_principal
                                )
                        );

                        txtNombre.setTypeface(
                                null,
                                android.graphics.Typeface.BOLD
                        );

                        txtNombre.setTextColor(
                                getColor(R.color.tempus_text_primary)
                        );

                        informacion.addView(txtNombre);

                        // Fecha y modalidad.
                        TextView txtDetalle = new TextView(this);

                        String fechaVisible = fecha != null
                                ? fecha
                                : getString(R.string.turno_sin_fecha);

                        if (fecha != null &&
                                fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {

                            String[] partes = fecha.split("-");

                            fechaVisible = partes[2]
                                    + "/" + partes[1]
                                    + "/" + partes[0];
                        }

                        String modalidadVisible = modalidad != null
                                ? modalidad
                                : getString(R.string.turno_sin_modalidad);

                        txtDetalle.setText(
                                getString(
                                        R.string.turno_detalle_formato,
                                        fechaVisible,
                                        modalidadVisible
                                )
                        );

                        txtDetalle.setTextSize(
                                android.util.TypedValue.COMPLEX_UNIT_PX,
                                getResources().getDimension(
                                        R.dimen.turno_texto_secundario
                                )
                        );

                        txtDetalle.setTextColor(
                                getColor(R.color.tempus_text_secondary)
                        );

                        informacion.addView(txtDetalle);

                        // Estado del turno.
                        TextView txtEstado = new TextView(this);

                        txtEstado.setText(
                                estado != null
                                        ? estado
                                        : getString(R.string.turno_estado_pendiente)
                        );

                        txtEstado.setTextSize(
                                android.util.TypedValue.COMPLEX_UNIT_PX,
                                getResources().getDimension(
                                        R.dimen.turno_texto_secundario
                                )
                        );

                        if ("Confirmado".equalsIgnoreCase(estado)) {

                            txtEstado.setTextColor(
                                    getColor(R.color.tempus_success)
                            );

                        } else {

                            txtEstado.setTextColor(
                                    getColor(R.color.tempus_warning)
                            );
                        }

                        informacion.addView(txtEstado);
                        // Contenedor horizontal para los botones del turno.
                        LinearLayout contenedorBotones = new LinearLayout(this);
                        contenedorBotones.setOrientation(LinearLayout.HORIZONTAL);
                        contenedorBotones.setGravity(android.view.Gravity.CENTER_VERTICAL);

                        // Botón Confirmar: solo para turnos pendientes.
                        if ("Pendiente".equalsIgnoreCase(estado)) {

                            Button btnConfirmar = new Button(this);

                            btnConfirmar.setText(
                                    R.string.turno_confirmar
                            );

                            btnConfirmar.setTextSize(
                                    android.util.TypedValue.COMPLEX_UNIT_PX,
                                    getResources().getDimension(
                                            R.dimen.turno_boton_texto
                                    )
                            );

                            btnConfirmar.setAllCaps(false);

                            btnConfirmar.setTextColor(
                                    getColor(R.color.white)
                            );

                            // Utilizamos el fondo del tema de Android.
                            // Solo cambiamos su color, conservando
                            // la forma redondeada que define el tema.
                            btnConfirmar.setBackgroundTintList(
                                    android.content.res.ColorStateList.valueOf(
                                            getColor(R.color.tempus_primary)
                                    )
                            );

                            // Tamaño compacto.
                            LinearLayout.LayoutParams parametrosBoton =
                                    new LinearLayout.LayoutParams(
                                            getResources().getDimensionPixelSize(
                                                    R.dimen.turno_boton_ancho
                                            ),
                                            getResources().getDimensionPixelSize(
                                                    R.dimen.turno_boton_alto
                                            )
                                    );

                            parametrosBoton.topMargin =
                                    getResources().getDimensionPixelSize(
                                            R.dimen.turno_boton_margen_superior
                                    );

                            btnConfirmar.setLayoutParams(parametrosBoton);

                            btnConfirmar.setPadding(0, 0, 0, 0);
                            btnConfirmar.setMinHeight(0);
                            btnConfirmar.setMinimumHeight(0);
                            btnConfirmar.setMinWidth(0);
                            btnConfirmar.setMinimumWidth(0);

                            // Confirmamos el turno en Firebase.
                            btnConfirmar.setOnClickListener(v -> {

                                btnConfirmar.setEnabled(false);

                                documento.getReference()
                                        .update("estado", "Confirmado")
                                        .addOnSuccessListener(aVoid -> {

                                            Toast.makeText(
                                                    this,
                                                    R.string.turno_confirmado_exito,
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            cargarTurnos();
                                        })
                                        .addOnFailureListener(e -> {

                                            btnConfirmar.setEnabled(true);

                                            Toast.makeText(
                                                    this,
                                                    R.string.turno_confirmado_error,
                                                    Toast.LENGTH_SHORT
                                            ).show();
                                        });
                            });

                            contenedorBotones.addView(btnConfirmar);
                        }



                        // Botón Cancelar para turnos pendientes o confirmados.
                        if ("Pendiente".equalsIgnoreCase(estado)
                                || "Confirmado".equalsIgnoreCase(estado)) {

                            Button btnCancelar = new Button(this);

                            btnCancelar.setText(R.string.turno_cancelar);

                            btnCancelar.setTextSize(
                                    android.util.TypedValue.COMPLEX_UNIT_PX,
                                    getResources().getDimension(
                                            R.dimen.turno_boton_texto
                                    )
                            );

                            btnCancelar.setAllCaps(false);

                            btnCancelar.setTextColor(
                                    getColor(R.color.white)
                            );

                            btnCancelar.setBackgroundTintList(
                                    android.content.res.ColorStateList.valueOf(
                                            getColor(R.color.tempus_warning)
                                    )
                            );

                            LinearLayout.LayoutParams parametrosCancelar =
                                    new LinearLayout.LayoutParams(
                                            getResources().getDimensionPixelSize(
                                                    R.dimen.turno_boton_ancho
                                            ),
                                            getResources().getDimensionPixelSize(
                                                    R.dimen.turno_boton_alto
                                            )
                                    );

                            parametrosCancelar.topMargin =
                                    getResources().getDimensionPixelSize(
                                            R.dimen.turno_boton_margen_superior
                                    );
                            parametrosCancelar.leftMargin =
                                    getResources().getDimensionPixelSize(
                                            R.dimen.turno_boton_separacion
                                    );



                            btnCancelar.setLayoutParams(parametrosCancelar);
                            btnCancelar.setPadding(0, 0, 0, 0);
                            btnCancelar.setMinHeight(0);
                            btnCancelar.setMinimumHeight(0);
                            btnCancelar.setMinWidth(0);
                            btnCancelar.setMinimumWidth(0);

                            // Pedimos confirmación antes de cancelar.
                            btnCancelar.setOnClickListener(v -> {

                                new android.app.AlertDialog.Builder(this)
                                    .setTitle(R.string.turno_cancelar_titulo)
                                    .setMessage(R.string.turno_cancelar_mensaje)
                                    .setNegativeButton(
                                            R.string.turno_volver,
                                            (dialog, which) -> dialog.dismiss()
                                    )
                                    .setPositiveButton(
                                    R.string.turno_cancelar_confirmacion,
                                    (dialog, which) -> {

                                        btnCancelar.setEnabled(false);

                                        documento.getReference()
                                                .update("estado", "Cancelado")
                                                .addOnSuccessListener(aVoid -> {

                                                Toast.makeText(
                                                        this,
                                                        R.string.turno_cancelado_exito,
                                                        Toast.LENGTH_SHORT
                                                ).show();

                                                cargarTurnos();
                                            })
                                            .addOnFailureListener(e -> {

                                                btnCancelar.setEnabled(true);

                                                Toast.makeText(
                                                        this,
                                                        R.string.turno_cancelado_error,
                                                        Toast.LENGTH_SHORT
                                                ).show();
                                            });
                                }
                        )
                        .show();
                            });

                            contenedorBotones.addView(btnCancelar);
                        }

                        informacion.addView(contenedorBotones);
                        tarjeta.addView(informacion, parametrosInfo);

                        // Espacio entre tarjetas.
                        LinearLayout.LayoutParams parametrosTarjeta =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        parametrosTarjeta.topMargin =
                                getResources().getDimensionPixelSize(
                                        R.dimen.turno_tarjeta_margen_superior
                                );

                        contenedorTurnos.addView(
                                tarjeta,
                                parametrosTarjeta
                        );
                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            getString(
                                    R.string.turno_cargar_error,
                                    e.getMessage()
                            ),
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
        actualizarFechaActual();
        cargarTurnos();
    }



}