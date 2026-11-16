
package ar.edu.davinci.demo2026;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PacientesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pacientes);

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
        }
    }
}
