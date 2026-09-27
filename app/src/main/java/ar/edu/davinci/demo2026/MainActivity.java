package ar.edu.davinci.demo2026;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Button btnAgregarTurno = findViewById(R.id.btnAgregarTurno);
        LinearLayout contenedorTurnos = findViewById(R.id.contenedorTurnos);

        btnAgregarTurno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                int paddingTarjeta = getResources().getDimensionPixelSize(
                        R.dimen.appointment_card_padding
                );

                int margenTurno = getResources().getDimensionPixelSize(
                        R.dimen.spacing_medium
                );

                int anchoHora = getResources().getDimensionPixelSize(
                        R.dimen.appointment_time_width
                );



                LinearLayout nuevoTurno = new LinearLayout(MainActivity.this);
                nuevoTurno.setOrientation(LinearLayout.HORIZONTAL);

                nuevoTurno.setPadding(
                        paddingTarjeta,
                        paddingTarjeta,
                        paddingTarjeta,
                        paddingTarjeta
                );

                nuevoTurno.setBackgroundColor(
                        getColor(R.color.tempus_surface)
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



                TextView txtHora = new TextView(MainActivity.this);
                txtHora.setText(getString(R.string.hora_sofia));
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



                LinearLayout datosTurno = new LinearLayout(MainActivity.this);
                datosTurno.setOrientation(LinearLayout.VERTICAL);

                LinearLayout.LayoutParams parametrosDatos =
                        new LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1
                        );

                datosTurno.setLayoutParams(parametrosDatos);



                TextView txtNombre = new TextView(MainActivity.this);
                txtNombre.setText(getString(R.string.nombre_sofia));
                txtNombre.setTextSize(16);
                txtNombre.setTextColor(
                        getColor(R.color.tempus_text_primary)
                );
                txtNombre.setTypeface(null, Typeface.BOLD);



                TextView txtModalidad = new TextView(MainActivity.this);
                txtModalidad.setText(
                        getString(R.string.consulta_presencial)
                );
                txtModalidad.setTextSize(13);
                txtModalidad.setTextColor(
                        getColor(R.color.tempus_text_secondary)
                );



                TextView txtEstado = new TextView(MainActivity.this);
                txtEstado.setText(
                        getString(R.string.estado_pendiente)
                );
                txtEstado.setTextSize(13);
                txtEstado.setTextColor(
                        getColor(R.color.tempus_warning)
                );



                datosTurno.addView(txtNombre);
                datosTurno.addView(txtModalidad);
                datosTurno.addView(txtEstado);



                nuevoTurno.addView(txtHora);
                nuevoTurno.addView(datosTurno);



                contenedorTurnos.addView(nuevoTurno);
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
}