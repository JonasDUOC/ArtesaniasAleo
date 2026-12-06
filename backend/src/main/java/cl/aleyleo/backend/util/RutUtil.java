package cl.aleyleo.backend.util;

// valida el RUT chileno con el dígito verificador (módulo 11)
public class RutUtil {

    // Devuelve el RUT limpio (12345678-5) o null si no es válido
    public static String normalizar(String rut) {
        if (rut == null) {
            return null;
        }
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (!limpio.matches("\\d{7,8}[0-9K]")) {
            return null;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        return dv == calcularDv(cuerpo) ? cuerpo + "-" + dv : null;
    }

    // Multiplica los dígitos de derecha a izquierda por 2, 3, 4, 5, 6, 7, 2, 3...
    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) return '0';
        if (resto == 10) return 'K';
        return (char) ('0' + resto);
    }
}
