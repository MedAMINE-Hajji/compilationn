import java.util.*;

/**
 * Analyseur syntaxique descendant récursif avec génération de code à 3 adresses
 * 
 * Grammaire du langage MiniLang:
 * 
 * Programme -> programme ID debut ListeInstr fin
 * ListeInstr -> Instr ListeInstr | ε
 * Instr -> ID := Expr PV
 * | si Condition alors ListeInstr sinon ListeInstr finsi PV
 * | si Condition alors ListeInstr finsi PV
 * | tantque Condition faire ListeInstr fintantque PV
 * | lire ID PV
 * | ecrire Expr PV
 * Condition -> Expr OpRel Expr
 * | Condition et Condition
 * | Condition ou Condition
 * | non Condition
 * | ( Condition )
 * Expr -> Terme ((+ | -) Terme)*
 * Terme -> Facteur ((* | /) Facteur)*
 * Facteur -> ID | NOMBRE | ( Expr ) | - Facteur
 * OpRel -> < | > | <= | >= | = | <>
 */
public class Parser {

    private List<UniteLexicale> tokens;
    private int position;
    private UniteLexicale tokenCourant;
    private TableSymboles tableSymboles;
    private GenerateurCode3Adresses generateur;
    private List<String> erreurs;

    public Parser(List<UniteLexicale> tokens) {
        this.tokens = tokens;
        this.position = 0;
        this.tokenCourant = tokens.get(0);
        this.tableSymboles = new TableSymboles();
        this.generateur = new GenerateurCode3Adresses();
        this.erreurs = new ArrayList<>();
    }

    private void avancer() {
        position++;
        if (position < tokens.size()) {
            tokenCourant = tokens.get(position);
        }
    }

    private boolean verifier(Categorie cat) {
        return tokenCourant.getCategorie() == cat;
    }

    private void consommer(Categorie cat) {
        if (verifier(cat)) {
            avancer();
        } else {
            erreur("Attendu: " + cat + ", Trouvé: " + tokenCourant.getCategorie() +
                    " ('" + tokenCourant.getLexeme() + "')");
        }
    }

    private void erreur(String message) {
        String err = "Erreur ligne " + tokenCourant.getLigne() +
                ", colonne " + tokenCourant.getColonne() + ": " + message;
        erreurs.add(err);
        System.err.println(err);
    }

    /**
     * Point d'entrée de l'analyse syntaxique
     */
    public boolean analyser() {
        programme();
        return erreurs.isEmpty();
    }

    /**
     * Programme -> programme ID debut ListeInstr fin
     */
    private void programme() {
        consommer(Categorie.PROGRAMME);

        if (verifier(Categorie.ID)) {
            String nomProgramme = tokenCourant.getLexeme();
            System.out.println("Compilation du programme: " + nomProgramme);
            avancer();
        }

        consommer(Categorie.DEBUT);
        listeInstr();
        consommer(Categorie.FIN);
    }

    /**
     * ListeInstr -> Instr ListeInstr | ε
     */
    private void listeInstr() {
        while (!verifier(Categorie.FIN) && !verifier(Categorie.SINON) &&
                !verifier(Categorie.FINSI) && !verifier(Categorie.FINTANTQUE) &&
                !verifier(Categorie.EOF)) {
            instr();
        }
    }

    /**
     * Instr -> ID := Expr PV
     * | si Condition alors ListeInstr sinon ListeInstr finsi PV
     * | si Condition alors ListeInstr finsi PV
     * | tantque Condition faire ListeInstr fintantque PV
     * | lire ID PV
     * | ecrire Expr PV
     */
    private void instr() {
        if (verifier(Categorie.ID)) {
            // Affectation: ID := Expr
            String nomVar = tokenCourant.getLexeme();
            tableSymboles.ajouter(nomVar, "entier");
            avancer();
            consommer(Categorie.AFFECT);
            String place = expr();
            generateur.genCopie(nomVar, place);
            consommer(Categorie.PV);
        } else if (verifier(Categorie.SI)) {
            // Si-alors[-sinon]-finsi
            instrSi();
        } else if (verifier(Categorie.TANTQUE)) {
            // Tantque-faire-fintantque
            instrTantque();
        } else if (verifier(Categorie.LIRE)) {
            // Lire ID
            avancer();
            if (verifier(Categorie.ID)) {
                String nomVar = tokenCourant.getLexeme();
                tableSymboles.ajouter(nomVar, "entier");
                generateur.genLire(nomVar);
                avancer();
            }
            consommer(Categorie.PV);
        } else if (verifier(Categorie.ECRIRE)) {
            // Ecrire Expr
            avancer();
            String place = expr();
            generateur.genEcrire(place);
            consommer(Categorie.PV);
        } else {
            erreur("Instruction invalide: " + tokenCourant.getLexeme());
            avancer();
        }
    }

    /**
     * Instruction Si-alors-sinon-finsi
     * Génération de code:
     * E.code
     * si E.place = 0 aller_a Lsinon
     * S1.code
     * aller_a Lsortie
     * Lsinon:
     * S2.code
     * Lsortie:
     */
    private void instrSi() {
        consommer(Categorie.SI);

        String Lsinon = generateur.nouvEtiquette();
        String Lsortie = generateur.nouvEtiquette();

        // Condition
        String condPlace = condition();
        generateur.genSautSiFaux(condPlace, Lsinon);

        consommer(Categorie.ALORS);
        listeInstr();

        if (verifier(Categorie.SINON)) {
            generateur.genSaut(Lsortie);
            generateur.genEtiquette(Lsinon);
            avancer(); // consommer SINON
            listeInstr();
            generateur.genEtiquette(Lsortie);
        } else {
            generateur.genEtiquette(Lsinon);
        }

        consommer(Categorie.FINSI);
        consommer(Categorie.PV);
    }

    /**
     * Instruction Tantque-faire-fintantque
     * Génération de code:
     * Ldebut:
     * E.code
     * si E.place = 0 aller_a Lsortie
     * S.code
     * aller_a Ldebut
     * Lsortie:
     */
    private void instrTantque() {
        consommer(Categorie.TANTQUE);

        String Ldebut = generateur.nouvEtiquette();
        String Lsortie = generateur.nouvEtiquette();

        generateur.genEtiquette(Ldebut);

        String condPlace = condition();
        generateur.genSautSiFaux(condPlace, Lsortie);

        consommer(Categorie.FAIRE);
        listeInstr();

        generateur.genSaut(Ldebut);
        generateur.genEtiquette(Lsortie);

        consommer(Categorie.FINTANTQUE);
        consommer(Categorie.PV);
    }

    /**
     * Condition -> Expr OpRel Expr
     * | Condition et Condition
     * | Condition ou Condition
     * | non Condition
     * | ( Condition )
     */
    private String condition() {
        String place1 = expr();

        if (estOperateurRelationnel()) {
            String op = tokenCourant.getLexeme();
            avancer();
            String place2 = expr();

            String temp = generateur.nouvTemp();
            generateur.genAffectation(temp, place1, op, place2);

            // Gestion du ET et OU
            while (verifier(Categorie.ET) || verifier(Categorie.OU)) {
                String opLogique = tokenCourant.getLexeme();
                avancer();
                String condDroite = condition();
                String temp2 = generateur.nouvTemp();
                generateur.genAffectation(temp2, temp, opLogique, condDroite);
                temp = temp2;
            }

            return temp;
        }

        return place1;
    }

    private boolean estOperateurRelationnel() {
        return verifier(Categorie.INF) || verifier(Categorie.SUP) ||
                verifier(Categorie.INFEGAL) || verifier(Categorie.SUPEGAL) ||
                verifier(Categorie.EGAL) || verifier(Categorie.DIFF);
    }

    /**
     * Expr -> Terme ((+ | -) Terme)*
     */
    private String expr() {
        String place = terme();

        while (verifier(Categorie.PLUS) || verifier(Categorie.MOINS)) {
            String op = tokenCourant.getLexeme();
            avancer();
            String place2 = terme();
            String temp = generateur.nouvTemp();
            generateur.genAffectation(temp, place, op, place2);
            place = temp;
        }

        return place;
    }

    /**
     * Terme -> Facteur ((* | /) Facteur)*
     */
    private String terme() {
        String place = facteur();

        while (verifier(Categorie.MULT) || verifier(Categorie.DIV)) {
            String op = tokenCourant.getLexeme();
            avancer();
            String place2 = facteur();
            String temp = generateur.nouvTemp();
            generateur.genAffectation(temp, place, op, place2);
            place = temp;
        }

        return place;
    }

    /**
     * Facteur -> ID | NOMBRE | ( Expr ) | - Facteur
     */
    private String facteur() {
        if (verifier(Categorie.ID)) {
            String nom = tokenCourant.getLexeme();
            tableSymboles.ajouter(nom, "entier");
            avancer();
            return nom;
        } else if (verifier(Categorie.NOMBRE)) {
            String valeur = tokenCourant.getLexeme();
            avancer();
            return valeur;
        } else if (verifier(Categorie.PARG)) {
            avancer();
            String place = expr();
            consommer(Categorie.PARD);
            return place;
        } else if (verifier(Categorie.MOINS)) {
            avancer();
            String place = facteur();
            String temp = generateur.nouvTemp();
            generateur.genUnaire(temp, "-", place);
            return temp;
        } else {
            erreur("Facteur attendu, trouvé: " + tokenCourant.getLexeme());
            avancer();
            return "erreur";
        }
    }

    public TableSymboles getTableSymboles() {
        return tableSymboles;
    }

    public GenerateurCode3Adresses getGenerateur() {
        return generateur;
    }

    public List<String> getErreurs() {
        return erreurs;
    }
}
