import java.io.*;
import java.util.*;

/**
 * Analyseur Lexical pour le langage MiniLang
 * Transforme le code source en une séquence d'unités lexicales (tokens)
 */
public class Scanner {
    private String source;
    private int position;
    private int ligne;
    private int colonne;
    private char caractereActuel;
    private boolean finFichier;

    // Table des mots-clés
    private static final Map<String, Categorie> MOTS_CLES = new HashMap<>();

    static {
        MOTS_CLES.put("programme", Categorie.PROGRAMME);
        MOTS_CLES.put("debut", Categorie.DEBUT);
        MOTS_CLES.put("fin", Categorie.FIN);
        MOTS_CLES.put("si", Categorie.SI);
        MOTS_CLES.put("alors", Categorie.ALORS);
        MOTS_CLES.put("sinon", Categorie.SINON);
        MOTS_CLES.put("finsi", Categorie.FINSI);
        MOTS_CLES.put("tantque", Categorie.TANTQUE);
        MOTS_CLES.put("faire", Categorie.FAIRE);
        MOTS_CLES.put("fintantque", Categorie.FINTANTQUE);
        MOTS_CLES.put("lire", Categorie.LIRE);
        MOTS_CLES.put("ecrire", Categorie.ECRIRE);
        MOTS_CLES.put("et", Categorie.ET);
        MOTS_CLES.put("ou", Categorie.OU);
        MOTS_CLES.put("non", Categorie.NON);
    }

    public Scanner(String source) {
        this.source = source;
        this.position = 0;
        this.ligne = 1;
        this.colonne = 0;
        this.finFichier = false;
        avancer();
    }

    public Scanner(File fichier) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        this.source = sb.toString();
        this.position = 0;
        this.ligne = 1;
        this.colonne = 0;
        this.finFichier = false;
        avancer();
    }

    private void avancer() {
        if (position < source.length()) {
            caractereActuel = source.charAt(position++);
            colonne++;
            if (caractereActuel == '\n') {
                ligne++;
                colonne = 0;
            }
        } else {
            finFichier = true;
            caractereActuel = '\0';
        }
    }

    private char regarderSuivant() {
        if (position < source.length()) {
            return source.charAt(position);
        }
        return '\0';
    }

    private void sauterEspaces() {
        while (!finFichier && Character.isWhitespace(caractereActuel)) {
            avancer();
        }
    }

    private void sauterCommentaire() {
        // Commentaire de type // jusqu'à fin de ligne
        if (caractereActuel == '/' && regarderSuivant() == '/') {
            while (!finFichier && caractereActuel != '\n') {
                avancer();
            }
            if (!finFichier)
                avancer();
        }
        // Commentaire de type /* ... */
        else if (caractereActuel == '/' && regarderSuivant() == '*') {
            avancer(); // /
            avancer(); // *
            while (!finFichier && !(caractereActuel == '*' && regarderSuivant() == '/')) {
                avancer();
            }
            if (!finFichier) {
                avancer(); // *
                avancer(); // /
            }
        }
    }

    private UniteLexicale lireIdentificateur() {
        int debutLigne = ligne;
        int debutColonne = colonne;
        StringBuilder sb = new StringBuilder();

        while (!finFichier && (Character.isLetterOrDigit(caractereActuel) || caractereActuel == '_')) {
            sb.append(caractereActuel);
            avancer();
        }

        String lexeme = sb.toString().toLowerCase();
        Categorie cat = MOTS_CLES.get(lexeme);

        if (cat != null) {
            return new UniteLexicale(cat, lexeme, debutLigne, debutColonne);
        }
        return new UniteLexicale(Categorie.ID, sb.toString(), debutLigne, debutColonne);
    }

    private UniteLexicale lireNombre() {
        int debutLigne = ligne;
        int debutColonne = colonne;
        StringBuilder sb = new StringBuilder();

        while (!finFichier && Character.isDigit(caractereActuel)) {
            sb.append(caractereActuel);
            avancer();
        }

        return new UniteLexicale(Categorie.NOMBRE, sb.toString(), debutLigne, debutColonne);
    }

    public UniteLexicale lexemeSuivant() {
        while (!finFichier) {
            // Sauter les espaces
            sauterEspaces();

            // Sauter les commentaires
            if (caractereActuel == '/' && (regarderSuivant() == '/' || regarderSuivant() == '*')) {
                sauterCommentaire();
                continue;
            }

            if (finFichier)
                break;

            int debutLigne = ligne;
            int debutColonne = colonne;

            // Identificateurs et mots-clés
            if (Character.isLetter(caractereActuel) || caractereActuel == '_') {
                return lireIdentificateur();
            }

            // Nombres
            if (Character.isDigit(caractereActuel)) {
                return lireNombre();
            }

            // Opérateurs et séparateurs
            switch (caractereActuel) {
                case '+':
                    avancer();
                    return new UniteLexicale(Categorie.PLUS, "+", debutLigne, debutColonne);

                case '-':
                    avancer();
                    return new UniteLexicale(Categorie.MOINS, "-", debutLigne, debutColonne);

                case '*':
                    avancer();
                    return new UniteLexicale(Categorie.MULT, "*", debutLigne, debutColonne);

                case '/':
                    avancer();
                    return new UniteLexicale(Categorie.DIV, "/", debutLigne, debutColonne);

                case '<':
                    avancer();
                    if (caractereActuel == '=') {
                        avancer();
                        return new UniteLexicale(Categorie.INFEGAL, "<=", debutLigne, debutColonne);
                    } else if (caractereActuel == '>') {
                        avancer();
                        return new UniteLexicale(Categorie.DIFF, "<>", debutLigne, debutColonne);
                    }
                    return new UniteLexicale(Categorie.INF, "<", debutLigne, debutColonne);

                case '>':
                    avancer();
                    if (caractereActuel == '=') {
                        avancer();
                        return new UniteLexicale(Categorie.SUPEGAL, ">=", debutLigne, debutColonne);
                    }
                    return new UniteLexicale(Categorie.SUP, ">", debutLigne, debutColonne);

                case '=':
                    avancer();
                    return new UniteLexicale(Categorie.EGAL, "=", debutLigne, debutColonne);

                case ':':
                    avancer();
                    if (caractereActuel == '=') {
                        avancer();
                        return new UniteLexicale(Categorie.AFFECT, ":=", debutLigne, debutColonne);
                    }
                    return new UniteLexicale(Categorie.ERREUR, ":", debutLigne, debutColonne);

                case ';':
                    avancer();
                    return new UniteLexicale(Categorie.PV, ";", debutLigne, debutColonne);

                case '(':
                    avancer();
                    return new UniteLexicale(Categorie.PARG, "(", debutLigne, debutColonne);

                case ')':
                    avancer();
                    return new UniteLexicale(Categorie.PARD, ")", debutLigne, debutColonne);

                case ',':
                    avancer();
                    return new UniteLexicale(Categorie.VIRG, ",", debutLigne, debutColonne);

                default:
                    char c = caractereActuel;
                    avancer();
                    return new UniteLexicale(Categorie.ERREUR, String.valueOf(c), debutLigne, debutColonne);
            }
        }

        return new UniteLexicale(Categorie.EOF, "", ligne, colonne);
    }

    /**
     * Analyse lexicale complète - retourne tous les tokens
     */
    public List<UniteLexicale> analyser() {
        List<UniteLexicale> tokens = new ArrayList<>();
        UniteLexicale token;

        do {
            token = lexemeSuivant();
            tokens.add(token);
        } while (token.getCategorie() != Categorie.EOF);

        return tokens;
    }
}
