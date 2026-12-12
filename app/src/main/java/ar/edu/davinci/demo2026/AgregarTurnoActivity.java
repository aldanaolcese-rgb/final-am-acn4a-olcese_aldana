package ar.edu.davinci.demo2026;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Button;

import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import android.app.DatePickerDialog;
import java.util.Calendar;
import java.util.Locale;
import android.app.TimePickerDialog;
import android.widget.RadioButton;
import com.google.firebase.auth.FirebaseUser;
import java.util.HashMap;
import java.util.Map;
import android.view.View;
import android.widget.TextView;

import java.util.List;

import ar.edu.davinci.demo2026.api.Feriado;
import ar.edu.davinci.demo2026.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AgregarTurnoActivity extends AppCompatActivity {


    private Spinner spinnerPacientes;
    private FirebaseFirestore db;

    private ArrayList<String> nombresPacientes = new ArrayList<>();
    private ArrayList<String> idsPacientes = new ArrayList<>();
    private String fechaSeleccionada = "";
    private String horaSeleccionada = "";
    private TextView txtAvisoFeriado;
    private Call<List<Feriado>> consultaFeriados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar_turno);
        spinnerPacientes = findViewById(R.id.spinnerPacientes);
        txtAvisoFeriado = findViewById(R.id.txtAvisoFeriado);
        db = FirebaseFirestore.getInstance();

        cargarPacientes();


        Button btnCancelarTurno = findViewById(R.id.btnCancelarTurno);

        btnCancelarTurno.setOnClickListener(v -> {
            finish();
        });

        Button btnSeleccionarFecha = findViewById(R.id.btnSeleccionarFecha);

        btnSeleccionarFecha.setOnClickListener(v -> {

            Calendar calendario = Calendar.getInstance();

            int anio = calendario.get(Calendar.YEAR);
            int mes = calendario.get(Calendar.MONTH);
            int dia = calendario.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog selectorFecha = new DatePickerDialog(
                    AgregarTurnoActivity.this,
                    (view, anioSeleccionado, mesSeleccionado, diaSeleccionado) -> {

                        fechaSeleccionada = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                anioSeleccionado,
                                mesSeleccionado + 1,
                                diaSeleccionado
                        );

                        String fechaVisible = String.format(
                                Locale.US,
                                "%02d/%02d/%04d",
                                diaSeleccionado,
                                mesSeleccionado + 1,
                                anioSeleccionado
                        );

                        btnSeleccionarFecha.setText(fechaVisible);
                        // Consultamos si la fecha seleccionada es feriado.
                        consultarFeriados(anioSeleccionado, fechaSeleccionada);
                    },
                    anio,
                    mes,
                    dia
            );

            // No permite seleccionar fechas anteriores a hoy.
            selectorFecha.getDatePicker().setMinDate(
                    calendario.getTimeInMillis()
            );

            selectorFecha.show();
        });

        Button btnSeleccionarHora = findViewById(R.id.btnSeleccionarHora);

        btnSeleccionarHora.setOnClickListener(v -> {

            Calendar calendario = Calendar.getInstance();

            int horaActual = calendario.get(Calendar.HOUR_OF_DAY);
            int minutoActual = calendario.get(Calendar.MINUTE);

            TimePickerDialog selectorHora = new TimePickerDialog(
                    AgregarTurnoActivity.this,
                    (view, horaElegida, minutoElegido) -> {

                        horaSeleccionada = String.format(
                                Locale.US,
                                "%02d:%02d",
                                horaElegida,
                                minutoElegido
                        );

                        btnSeleccionarHora.setText(horaSeleccionada);
                    },
                    horaActual,
                    minutoActual,
                    true
            );

            selectorHora.show();
        });

        Button btnGuardarTurno = findViewById(R.id.btnGuardarTurno);

        btnGuardarTurno.setOnClickListener(v -> {
            guardarTurno();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }


    private void consultarFeriados(int anio, String fecha) {

        // Cancelamos la consulta anterior si todavía está activa.
        if (consultaFeriados != null) {
            consultaFeriados.cancel();
        }

        // Mostramos un mensaje mientras consultamos la API.
        txtAvisoFeriado.setText(R.string.turno_feriado_consultando);
        txtAvisoFeriado.setVisibility(View.VISIBLE);

        // Preparamos la petición a la API.
        consultaFeriados = RetrofitClient
                .getFeriadosApi()
                .obtenerFeriados(anio);

        consultaFeriados.enqueue(new Callback<List<Feriado>>() {

            @Override
            public void onResponse(
                    Call<List<Feriado>> call,
                    Response<List<Feriado>> response) {

                // Ignoramos consultas anteriores o canceladas.
                if (call != consultaFeriados || call.isCanceled()) {
                    return;
                }

                if (response.isSuccessful() && response.body() != null) {

                    boolean esFeriado = false;

                    for (Feriado feriado : response.body()) {

                        if (fecha.equals(feriado.getFecha())
                                && feriado.isNacional()
                                && feriado.esFeriadoPublico()) {

                            esFeriado = true;
                            break;
                        }
                    }

                    if (esFeriado) {

                        txtAvisoFeriado.setText(
                                R.string.turno_feriado_aviso
                        );

                        txtAvisoFeriado.setVisibility(View.VISIBLE);

                    } else {

                        txtAvisoFeriado.setVisibility(View.GONE);
                    }

                } else {

                    txtAvisoFeriado.setText(
                            R.string.turno_feriado_error
                    );

                    txtAvisoFeriado.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(
                    Call<List<Feriado>> call,
                    Throwable t) {

                if (call != consultaFeriados || call.isCanceled()) {
                    return;
                }

                txtAvisoFeriado.setText(
                        R.string.turno_feriado_error
                );

                txtAvisoFeriado.setVisibility(View.VISIBLE);
            }
        });
    }
    private void cargarPacientes() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "No hay una sesión activa", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("usuarios")
                .document(uid)
                .collection("pacientes")
                .get()
                .addOnSuccessListener(documentos -> {

                    nombresPacientes.clear();
                    idsPacientes.clear();

                    // Primera opción del desplegable.
                    nombresPacientes.add("Seleccionar paciente");
                    idsPacientes.add("");

                    for (QueryDocumentSnapshot documento : documentos) {

                        String nombre = documento.getString("nombre");

                        if (nombre != null) {
                            nombresPacientes.add(nombre);
                            idsPacientes.add(documento.getId());
                        }
                    }

                    ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_item,
                            nombresPacientes
                    );

                    adaptador.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                    );

                    spinnerPacientes.setAdapter(adaptador);


                    // Recuperamos el paciente enviado desde PacientesActivity.
                    String pacienteIdRecibido =
                            getIntent().getStringExtra("pacienteId");

                    // Si recibimos un paciente, lo seleccionamos automáticamente.
                    if (pacienteIdRecibido != null) {

                        int posicion = idsPacientes.indexOf(pacienteIdRecibido);

                        if (posicion > 0) {
                            spinnerPacientes.setSelection(posicion);
                        }
                    }


                    if (idsPacientes.size() == 1) {
                        Toast.makeText(
                                this,
                                "Todavía no tenés pacientes registrados",
                                Toast.LENGTH_LONG
                        ).show();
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


    private void guardarTurno() {

        // 1. Validamos que haya un paciente seleccionado.
        int posicionPaciente = spinnerPacientes.getSelectedItemPosition();

        if (posicionPaciente <= 0 || posicionPaciente >= idsPacientes.size()) {
            Toast.makeText(this, "Seleccioná un paciente", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Validamos fecha y hora.
        if (fechaSeleccionada.isEmpty()) {
            Toast.makeText(this, "Seleccioná una fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        if (horaSeleccionada.isEmpty()) {
            Toast.makeText(this, "Seleccioná una hora", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Obtenemos el paciente seleccionado.
        String pacienteId = idsPacientes.get(posicionPaciente);
        String nombrePaciente = nombresPacientes.get(posicionPaciente);

        // 4. Obtenemos la modalidad.
        RadioButton radioPresencial = findViewById(R.id.radioPresencial);

        String modalidad = radioPresencial.isChecked()
                ? "Presencial"
                : "Virtual";

        // 5. Comprobamos que la fecha y hora sean futuras.
        try {
            java.text.SimpleDateFormat formato =
                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);

            formato.setLenient(false);

            java.util.Date fechaHoraTurno =
                    formato.parse(fechaSeleccionada + " " + horaSeleccionada);

            if (fechaHoraTurno == null ||
                    !fechaHoraTurno.after(new java.util.Date())) {

                Toast.makeText(
                        this,
                        "Seleccioná una fecha y hora futuras",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

        } catch (java.text.ParseException e) {
            Toast.makeText(this, "Fecha u hora inválida", Toast.LENGTH_SHORT).show();
            return;
        }

        // 6. Comprobamos que el usuario tenga sesión activa.
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();

        if (usuario == null) {
            Toast.makeText(this, "No hay una sesión activa", Toast.LENGTH_SHORT).show();
            return;
        }

        // 7. Preparamos los datos del turno.
        Map<String, Object> turno = new HashMap<>();

        turno.put("pacienteId", pacienteId);
        turno.put("nombrePaciente", nombrePaciente);
        turno.put("fecha", fechaSeleccionada);
        turno.put("hora", horaSeleccionada);
        turno.put("modalidad", modalidad);
        turno.put("estado", "Pendiente");

        Button btnGuardarTurno = findViewById(R.id.btnGuardarTurno);
        btnGuardarTurno.setEnabled(false);

        // 8. Guardamos el turno en Firebase.
        db.collection("usuarios")
                .document(usuario.getUid())
                .collection("turnos")
                .add(turno)
                .addOnSuccessListener(documento -> {

                    Toast.makeText(
                            this,
                            "Turno guardado correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    btnGuardarTurno.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Error al guardar: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }


    @Override
    protected void onDestroy() {

        if (consultaFeriados != null) {
            consultaFeriados.cancel();
        }

        super.onDestroy();
    }
}