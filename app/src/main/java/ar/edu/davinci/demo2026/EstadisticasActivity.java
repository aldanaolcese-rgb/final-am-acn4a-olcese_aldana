
package ar.edu.davinci.demo2026;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.TextView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EstadisticasActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_estadisticas);

        // Botones de la barra inferior
        LinearLayout navAgenda = findViewById(R.id.navAgenda);
        LinearLayout navPacientes = findViewById(R.id.navPacientes);
        LinearLayout navEstadisticas = findViewById(R.id.navEstadisticas);
        LinearLayout navConfiguracion = findViewById(R.id.navConfiguracion);

        // Volver a Agenda
        navAgenda.setOnClickListener(v -> {
            Intent intent = new Intent(
                    EstadisticasActivity.this,
                    MainActivity.class
            );
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });

        // Ir a Pacientes
        navPacientes.setOnClickListener(v -> {
            Intent intent = new Intent(
                    EstadisticasActivity.this,
                    PacientesActivity.class
            );
            startActivity(intent);
            finish();
        });

        // Ya estamos en Estadísticas
        navEstadisticas.setOnClickListener(v -> {
            // No hacemos nada
        });

        navConfiguracion.setOnClickListener(v -> {
            Intent intent = new Intent(
                    EstadisticasActivity.this,
                    ConfiguracionActivity.class
            );
            startActivity(intent);
        });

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



    @Override
    protected void onStart() {
        super.onStart();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {

            Intent intent = new Intent(
                    EstadisticasActivity.this,
                    LoginActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        // Cargamos los datos de Firebase.
        cargarEstadisticas();
    }



    private void cargarEstadisticas() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Contadores de la pantalla.
        TextView txtTotal =
                findViewById(R.id.txtEstadisticasTotal);

        TextView txtConfirmados =
                findViewById(R.id.txtEstadisticasConfirmados);

        TextView txtPendientes =
                findViewById(R.id.txtEstadisticasPendientes);

        TextView txtCancelados =
                findViewById(R.id.txtEstadisticasCancelados);

        TextView txtPorcentaje =
                findViewById(R.id.txtPorcentajeConfirmacion);

        android.widget.ProgressBar progresoConfirmacion =
                findViewById(R.id.progresoConfirmacion);

        // Contadores de modalidades.
        TextView txtPresenciales =
                findViewById(R.id.txtEstadisticasPresenciales);

        TextView txtVirtuales =
                findViewById(R.id.txtEstadisticasVirtuales);

        // Obtenemos los turnos del usuario desde Firebase.
        db.collection("usuarios")
                .document(uid)
                .collection("turnos")
                .get()
                .addOnSuccessListener(documentos -> {

                    int total = 0;
                    int confirmados = 0;
                    int pendientes = 0;
                    int cancelados = 0;
                    int presenciales = 0;
                    int virtuales = 0;

                    for (QueryDocumentSnapshot documento : documentos) {

                        total++;

                        String estado = documento.getString("estado");

                        // Obtenemos la modalidad del turno.
                        String modalidad = documento.getString("modalidad");

                        if ("Presencial".equalsIgnoreCase(modalidad)) {
                            presenciales++;

                        } else if ("Virtual".equalsIgnoreCase(modalidad)) {
                            virtuales++;
                        }

                        if ("Confirmado".equalsIgnoreCase(estado)) {
                            confirmados++;

                        } else if ("Pendiente".equalsIgnoreCase(estado)) {
                            pendientes++;

                        } else if ("Cancelado".equalsIgnoreCase(estado)) {
                            cancelados++;
                        }
                    }

                    // Actualizamos los valores de la pantalla.
                    txtTotal.setText(String.valueOf(total));
                    txtConfirmados.setText(String.valueOf(confirmados));
                    txtPendientes.setText(String.valueOf(pendientes));
                    txtCancelados.setText(String.valueOf(cancelados));
                    // Mostramos las modalidades.
                    txtPresenciales.setText(String.valueOf(presenciales));
                    txtVirtuales.setText(String.valueOf(virtuales));

                    // Calculamos el porcentaje de turnos confirmados.
                    int porcentaje = 0;

                    if (total > 0) {
                        porcentaje = Math.round((confirmados * 100f) / total);
                    }

                    txtPorcentaje.setText(
                            getString(R.string.estadisticas_formato_porcentaje, porcentaje)
                    );

                    progresoConfirmacion.setProgress(porcentaje);

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            R.string.estadisticas_error_carga,
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }



}
