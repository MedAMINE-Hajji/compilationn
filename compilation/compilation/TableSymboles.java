import java.util.*;

/**
 * Table des symboles pour stocker les variables et leurs informations
 */
public class TableSymboles {

    public static class Symbole {
        private String nom;
        private String type;
        private int adresse;
        private Object valeur;

        public Symbole(String nom, String type, int adresse) {
            this.nom = nom;
            this.type = type;
            this.adresse = adresse;
            this.valeur = null;
        }

        public String getNom() {
            return nom;
        }

        public String getType() {
            return type;
        }

        public int getAdresse() {
            return adresse;
        }

        public Object getValeur() {
            return valeur;
        }

        public void setValeur(Object valeur) {
            this.valeur = valeur;
        }

        @Override
        public String toString() {
            return String.format("%-10s %-10s %-10d", nom, type, adresse);
        }
    }

    private Map<String, Symbole> symboles;
    private int adresseCourante;

    public TableSymboles() {
        this.symboles = new LinkedHashMap<>();
        this.adresseCourante = 0;
    }

    /**
     * Ajoute un symbole à la table
     */
    public Symbole ajouter(String nom, String type) {
        if (symboles.containsKey(nom)) {
            return symboles.get(nom);
        }
        Symbole s = new Symbole(nom, type, adresseCourante);
        symboles.put(nom, s);
        adresseCourante += 4; // 4 octets par variable
        return s;
    }

    /**
     * Recherche un symbole dans la table
     */
    public Symbole rechercher(String nom) {
        return symboles.get(nom);
    }

    /**
     * Vérifie si un symbole existe
     */
    public boolean existe(String nom) {
        return symboles.containsKey(nom);
    }

    /**
     * Affiche la table des symboles
     */
    public void afficher() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║          TABLE DES SYMBOLES              ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║ Nom        Type       Adresse            ║");
        System.out.println("╠══════════════════════════════════════════╣");
        for (Symbole s : symboles.values()) {
            System.out.printf("║ %-10s %-10s %-10d         ║%n", s.nom, s.type, s.adresse);
        }
        System.out.println("╚══════════════════════════════════════════╝");
    }

    public Collection<Symbole> getTousLesSymboles() {
        return symboles.values();
    }

    public int getTaille() {
        return adresseCourante;
    }
}
