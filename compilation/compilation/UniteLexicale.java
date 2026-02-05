/**
 * Représente une unité lexicale (token)
 */
public class UniteLexicale {
    private Categorie categorie;
    private String lexeme;
    private int ligne;
    private int colonne;

    public UniteLexicale(Categorie categorie, String lexeme, int ligne, int colonne) {
        this.categorie = categorie;
        this.lexeme = lexeme;
        this.ligne = ligne;
        this.colonne = colonne;
    }

    public UniteLexicale(Categorie categorie, String lexeme) {
        this(categorie, lexeme, 0, 0);
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public String getLexeme() {
        return lexeme;
    }

    public int getLigne() {
        return ligne;
    }

    public int getColonne() {
        return colonne;
    }

    @Override
    public String toString() {
        return "<" + categorie + ", \"" + lexeme + "\", L" + ligne + ":" + colonne + ">";
    }
}
