/**
 * Représente une instruction de code à 3 adresses
 * Format: resultat := operande1 op operande2
 * ou: etiquette:
 * ou: si condition aller_a etiquette
 * ou: aller_a etiquette
 */
public class Instruction3Adresses {

    public enum TypeInstruction {
        AFFECTATION, // x := y op z
        COPIE, // x := y
        UNAIRE, // x := op y
        ETIQUETTE, // L:
        SAUT, // aller_a L
        SAUT_COND, // si x oprel y aller_a L
        SAUT_SI_FAUX, // si x = 0 aller_a L
        LIRE, // lire x
        ECRIRE, // ecrire x
        NOP // pas d'opération
    }

    private TypeInstruction type;
    private String resultat;
    private String operande1;
    private String operateur;
    private String operande2;
    private String etiquette;
    private int numero;

    // Constructeur pour affectation binaire: x := y op z
    public static Instruction3Adresses affectation(String resultat, String op1, String operateur, String op2) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.AFFECTATION;
        inst.resultat = resultat;
        inst.operande1 = op1;
        inst.operateur = operateur;
        inst.operande2 = op2;
        return inst;
    }

    // Constructeur pour copie: x := y
    public static Instruction3Adresses copie(String resultat, String source) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.COPIE;
        inst.resultat = resultat;
        inst.operande1 = source;
        return inst;
    }

    // Constructeur pour opération unaire: x := op y
    public static Instruction3Adresses unaire(String resultat, String operateur, String operande) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.UNAIRE;
        inst.resultat = resultat;
        inst.operateur = operateur;
        inst.operande1 = operande;
        return inst;
    }

    // Constructeur pour étiquette: L:
    public static Instruction3Adresses etiquette(String label) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.ETIQUETTE;
        inst.etiquette = label;
        return inst;
    }

    // Constructeur pour saut inconditionnel: aller_a L
    public static Instruction3Adresses saut(String label) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.SAUT;
        inst.etiquette = label;
        return inst;
    }

    // Constructeur pour saut conditionnel: si x oprel y aller_a L
    public static Instruction3Adresses sautConditionnel(String op1, String operateur, String op2, String label) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.SAUT_COND;
        inst.operande1 = op1;
        inst.operateur = operateur;
        inst.operande2 = op2;
        inst.etiquette = label;
        return inst;
    }

    // Constructeur pour saut si faux: si x = 0 aller_a L
    public static Instruction3Adresses sautSiFaux(String condition, String label) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.SAUT_SI_FAUX;
        inst.operande1 = condition;
        inst.etiquette = label;
        return inst;
    }

    // Constructeur pour lire
    public static Instruction3Adresses lire(String variable) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.LIRE;
        inst.resultat = variable;
        return inst;
    }

    // Constructeur pour écrire
    public static Instruction3Adresses ecrire(String expression) {
        Instruction3Adresses inst = new Instruction3Adresses();
        inst.type = TypeInstruction.ECRIRE;
        inst.operande1 = expression;
        return inst;
    }

    public TypeInstruction getType() {
        return type;
    }

    public String getResultat() {
        return resultat;
    }

    public String getOperande1() {
        return operande1;
    }

    public String getOperateur() {
        return operateur;
    }

    public String getOperande2() {
        return operande2;
    }

    public String getEtiquette() {
        return etiquette;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    @Override
    public String toString() {
        String num = String.format("(%2d) ", numero);
        switch (type) {
            case AFFECTATION:
                return num + resultat + " := " + operande1 + " " + operateur + " " + operande2;
            case COPIE:
                return num + resultat + " := " + operande1;
            case UNAIRE:
                return num + resultat + " := " + operateur + " " + operande1;
            case ETIQUETTE:
                return etiquette + ":";
            case SAUT:
                return num + "aller_a " + etiquette;
            case SAUT_COND:
                return num + "si " + operande1 + " " + operateur + " " + operande2 + " aller_a " + etiquette;
            case SAUT_SI_FAUX:
                return num + "si " + operande1 + " = 0 aller_a " + etiquette;
            case LIRE:
                return num + "lire " + resultat;
            case ECRIRE:
                return num + "ecrire " + operande1;
            default:
                return num + "NOP";
        }
    }
}
