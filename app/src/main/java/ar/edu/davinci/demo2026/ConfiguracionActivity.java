
package ar.edu.davinci.demo2026;

import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Switch;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.TextView;

public class ConfiguracionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_configuracion);


        // Mostramos el correo del usuario que inició sesión.
        TextView txtCorreoUsuario = findViewById(R.id.txtCorreoUsuario);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {

            String correo = FirebaseAuth.getInstance()
                    .getCurrentUser()
                    .getEmail();

            if (correo != null) {
                txtCorreoUsuario.setText(correo);
            }
        }




        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        btnCerrarSesion.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Toast.makeText(
                    ConfiguracionActivity.this,
                    R.string.configuracion_sesion_cerrada,
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    ConfiguracionActivity.this,
                    LoginActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        // Guardamos y recuperamos las preferencias de Tempus.
        SharedPreferences preferencias = getSharedPreferences(
                "tempus_preferencias",
                MODE_PRIVATE
        );

        Switch switchNotificaciones = findViewById(R.id.switchNotificaciones);

        // Recuperamos el último valor guardado.
        boolean notificacionesActivadas = preferencias.getBoolean(
                "notificaciones",
                true
        );

        switchNotificaciones.setChecked(notificacionesActivadas);

        // Guardamos cada vez que cambia el interruptor.
        switchNotificaciones.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferencias.edit()
                    .putBoolean("notificaciones", isChecked)
                    .apply();
        });

        // Barra inferior.
        LinearLayout navAgenda = findViewById(R.id.navAgenda);
        LinearLayout navPacientes = findViewById(R.id.navPacientes);
        LinearLayout navEstadisticas = findViewById(R.id.navEstadisticas);
        LinearLayout navConfiguracion = findViewById(R.id.navConfiguracion);

        navAgenda.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ConfiguracionActivity.this,
                    MainActivity.class
            );
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });

        navPacientes.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ConfiguracionActivity.this,
                    PacientesActivity.class
            );
            startActivity(intent);
            finish();
        });

        navEstadisticas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ConfiguracionActivity.this,
                    EstadisticasActivity.class
            );
            startActivity(intent);
            finish();
        });

        navConfiguracion.setOnClickListener(v -> {
            // Ya estamos en Configuración.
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
                    ConfiguracionActivity.this,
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
