package tn.esprit.autoloc;

public class Utils {

    private Utils() {
        // Constructeur privé pour masquer le constructeur public implicite (classe utilitaire)
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

