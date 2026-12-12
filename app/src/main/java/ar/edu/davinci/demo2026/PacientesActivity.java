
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
import android.widget.ImageButton;
import android.view.Gravity;

import android.widget.EditText;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;
import com.google.android.material.button.MaterialButton;

public class PacientesActivity extends AppCompatActivity {

    private LinearLayout contenedorPacientes;
    private TextView txtSinPacientes;
    private FirebaseFirestore db;

    private EditText edtBuscarPaciente;

    private final List<QueryDocumentSnapshot> listaPacientes =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pacientes);

        // Conectamos la lista de pacientes con el XML.
        contenedorPacientes = findViewById(R.id.contenedorPacientes);
        txtSinPacientes = findViewById(R.id.txtSinPacientes);

        edtBuscarPaciente = findViewById(R.id.edtBuscarPaciente);

        configurarBuscador();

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


    private void configurarBuscador() {

        edtBuscarPaciente.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                filtrarPacientes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private String normalizarTexto(String texto) {

        if (texto == null) {
            return "";
        }

        return Normalizer.normalize(
                        texto,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private void filtrarPacientes(String busqueda) {

        contenedorPacientes.removeAllViews();

        String textoBuscado = normalizarTexto(busqueda);

        int cantidadResultados = 0;

        for (QueryDocumentSnapshot documento : listaPacientes) {

            String nombre = documento.getString("nombre");
            String dni = documento.getString("dni");
            String telefono = documento.getString("telefono");
            String correo = documento.getString("correo");

            String pacienteId = documento.getId();

            boolean coincideNombre =
                    normalizarTexto(nombre).contains(textoBuscado);

            boolean coincideDni =
                    normalizarTexto(dni).contains(textoBuscado);

            if (coincideNombre || coincideDni) {

                crearTarjetaPaciente(
                        pacienteId,
                        nombre,
                        dni,
                        telefono,
                        correo
                );

                cantidadResultados++;
            }
        }

        if (cantidadResultados == 0) {

            if (listaPacientes.isEmpty()) {

                txtSinPacientes.setText(R.string.pacientes_vacio);

            } else {

                txtSinPacientes.setText(
                        R.string.pacientes_sin_resultados
                );
            }

            txtSinPacientes.setVisibility(View.VISIBLE);

        } else {

            txtSinPacientes.setVisibility(View.GONE);
        }
    }
    private void cargarPacientes() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        db.collection("usuarios")
                .document(uid)
                .collection("pacientes")
                .get()
                .addOnSuccessListener(documentos -> {

                    // Actualizamos la lista de pacientes en memoria.
                    listaPacientes.clear();

                    for (QueryDocumentSnapshot documento : documentos) {

                        listaPacientes.add(documento);
                    }

                    // Aplicamos la búsqueda actual.
                    filtrarPacientes(
                            edtBuscarPaciente.getText().toString()
                    );

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            getString(
                                    R.string.pacientes_cargar_error,
                                    e.getMessage()
                            ),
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

        int padding = getResources().getDimensionPixelSize(
                R.dimen.paciente_tarjeta_padding
        );

        tarjeta.setPadding(padding, padding, padding, padding);

        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(getColor(R.color.tempus_surface));
        fondo.setCornerRadius(
                getResources().getDimension(R.dimen.paciente_tarjeta_radio)
        );
        tarjeta.setBackground(fondo);

        // Encabezado: nombre e íconos de acciones.
        LinearLayout encabezado = new LinearLayout(this);
        encabezado.setOrientation(LinearLayout.HORIZONTAL);
        encabezado.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtNombre = new TextView(this);
        txtNombre.setText(nombre != null ? nombre : "");
        txtNombre.setTextColor(getColor(R.color.tempus_text_primary));
        txtNombre.setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.paciente_nombre_texto)
        );
        txtNombre.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams parametrosNombre =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        encabezado.addView(txtNombre, parametrosNombre);

        // Contenedor horizontal de íconos.
        LinearLayout acciones = new LinearLayout(this);
        acciones.setOrientation(LinearLayout.HORIZONTAL);
        acciones.setGravity(Gravity.CENTER_VERTICAL);

        int tamanioIcono = getResources().getDimensionPixelSize(
                R.dimen.paciente_icono_boton
        );

        // Ícono Editar.
        ImageButton btnEditar = new ImageButton(this);
        btnEditar.setImageResource(R.drawable.ic_editar_paciente);
        btnEditar.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        btnEditar.setContentDescription(getString(R.string.paciente_editar));
        btnEditar.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);

        LinearLayout.LayoutParams parametrosEditar =
                new LinearLayout.LayoutParams(
                        tamanioIcono,
                        tamanioIcono
                );

        acciones.addView(btnEditar, parametrosEditar);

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

        // Ícono Eliminar.
        ImageButton btnEliminar = new ImageButton(this);
        btnEliminar.setImageResource(R.drawable.ic_eliminar_paciente);
        btnEliminar.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        btnEliminar.setContentDescription(getString(R.string.paciente_eliminar));
        btnEliminar.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);

        LinearLayout.LayoutParams parametrosEliminar =
                new LinearLayout.LayoutParams(
                        tamanioIcono,
                        tamanioIcono
                );

        parametrosEliminar.leftMargin =
                getResources().getDimensionPixelSize(
                        R.dimen.paciente_iconos_separacion
                );

        acciones.addView(btnEliminar, parametrosEliminar);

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

        encabezado.addView(acciones);
        tarjeta.addView(encabezado);

        // Datos del paciente.
        agregarDatoPaciente(
                tarjeta,
                getString(R.string.paciente_dni_formato, dni != null ? dni : "")
        );

        agregarDatoPaciente(
                tarjeta,
                getString(
                        R.string.paciente_telefono_formato,
                        telefono != null ? telefono : ""
                )
        );

        if (correo != null && !correo.isEmpty()) {
            agregarDatoPaciente(
                    tarjeta,
                    getString(R.string.paciente_correo_formato, correo)
            );
        }

        // Botón Agregar turno.
        MaterialButton btnAgregarTurno = new MaterialButton(this);

        btnAgregarTurno.setCornerRadius(
                getResources().getDimensionPixelSize(
                        R.dimen.paciente_boton_radio
                )
        );
        btnAgregarTurno.setText(R.string.agregar_turno);
        btnAgregarTurno.setTextColor(getColor(R.color.white));
        btnAgregarTurno.setBackgroundTintList(
                getColorStateList(R.color.tempus_primary)
        );

        // Tamaño del texto.
        btnAgregarTurno.setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(
                        R.dimen.paciente_boton_texto
                )
        );

        btnAgregarTurno.setInsetTop(
                getResources().getDimensionPixelSize(
                        R.dimen.paciente_boton_inset
                )
        );

        btnAgregarTurno.setInsetBottom(
                getResources().getDimensionPixelSize(
                        R.dimen.paciente_boton_inset
                )
        );

// Dimensiones del botón.

        LinearLayout.LayoutParams parametrosAgregarTurno =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosAgregarTurno.topMargin =
                getResources().getDimensionPixelSize(
                        R.dimen.spacing_medium
                );

        tarjeta.addView(btnAgregarTurno, parametrosAgregarTurno);

        btnAgregarTurno.setOnClickListener(v -> {

            Intent intent = new Intent(
                    PacientesActivity.this,
                    AgregarTurnoActivity.class
            );

            intent.putExtra("pacienteId", pacienteId);
            startActivity(intent);
        });

        // Separación entre tarjetas.
        LinearLayout.LayoutParams parametrosTarjeta =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosTarjeta.bottomMargin =
                getResources().getDimensionPixelSize(
                        R.dimen.paciente_tarjeta_separacion
                );

        contenedorPacientes.addView(tarjeta, parametrosTarjeta);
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

        dato.setTextColor(
                getColor(R.color.tempus_text_secondary)
        );

        dato.setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(
                        R.dimen.paciente_dato_texto
                )
        );

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametros.topMargin =
                getResources().getDimensionPixelSize(
                        R.dimen.paciente_dato_separacion
                );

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
