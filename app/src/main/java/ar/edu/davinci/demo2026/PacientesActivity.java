
package ar.edu.davinci.demo2026;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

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

        // Pantallas que todavía no creamos.
        navEstadisticas.setOnClickListener(v -> {
            Toast.makeText(
                    PacientesActivity.this,
                    getString(R.string.mensaje_mantenimiento),
                    Toast.LENGTH_SHORT
            ).show();
        });

        navConfiguracion.setOnClickListener(v -> {
            Toast.makeText(
                    PacientesActivity.this,
                    getString(R.string.mensaje_mantenimiento),
                    Toast.LENGTH_SHORT
            ).show();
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
}
