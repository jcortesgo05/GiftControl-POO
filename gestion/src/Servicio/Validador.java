package Servicio;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import Excepciones.DatoInvalidoException;

public class Validador {
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String texto(String valor, String campo) throws DatoInvalidoException {
        String limpio = "";
        if (valor != null) {
            limpio = valor.trim();
        }
        if (limpio.isEmpty()) {
            throw new DatoInvalidoException("El campo \"" + campo + "\" no puede estar vacío.");
        }
        return limpio;
    }

    public static int entero(String valor, String campo) throws DatoInvalidoException {
        String limpio = texto(valor, campo).replace("$", "").replace(".", "").replace(",", "").replace(" ", "");
        int numero;
        try {
            numero = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El campo \"" + campo + "\" debe ser un número entero.");
        }
        return numero;
    }

    public static LocalDate fecha(String valor, String campo) throws DatoInvalidoException {
        String limpio = texto(valor, campo);
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(limpio, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("La fecha de \"" + campo + "\" debe tener el formato dd/mm/aaaa.");
        }
        return fecha;
    }
}
