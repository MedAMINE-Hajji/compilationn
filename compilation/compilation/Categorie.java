/**
 * Catégories des unités lexicales pour le langage MiniLang
 */
public enum Categorie {
    // Fin de fichier
    EOF,

    // Mots-clés
    PROGRAMME,
    DEBUT,
    FIN,
    SI,
    ALORS,
    SINON,
    FINSI,
    TANTQUE,
    FAIRE,
    FINTANTQUE,
    LIRE,
    ECRIRE,
    ET,
    OU,
    NON,

    // Identificateurs et nombres
    ID,
    NOMBRE,

    // Opérateurs arithmétiques
    PLUS, // +
    MOINS, // -
    MULT, // *
    DIV, // /

    // Opérateurs relationnels
    INF, // <
    SUP, // >
    INFEGAL, // <=
    SUPEGAL, // >=
    EGAL, // =
    DIFF, // <>

    // Opérateur d'affectation
    AFFECT, // :=

    // Séparateurs
    PV, // ;
    PARG, // (
    PARD, // )
    VIRG, // ,

    // Erreur
    ERREUR;

    @Override
    public String toString() {
        return this.name();
    }

    public static Categorie toCategorie(String s) {
        for (Categorie c : Categorie.values()) {
            if (c.toString().equalsIgnoreCase(s)) {
                return c;
            }
        }
        return null;
    }
}
