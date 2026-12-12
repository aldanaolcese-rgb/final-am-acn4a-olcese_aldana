package ar.edu.davinci.demo2026.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Feriado {

    @SerializedName("date")
    private String fecha;

    @SerializedName("name")
    private String nombre;

    @SerializedName("nationalHoliday")
    private boolean nacional;

    @SerializedName("holidayTypes")
    private List<String> tipos;

    public String getFecha() {
        return fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isNacional() {
        return nacional;
    }

    public boolean esFeriadoPublico() {
        return tipos != null && tipos.contains("Public");
    }
}