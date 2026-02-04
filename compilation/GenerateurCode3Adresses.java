import java.util.*;

/**
 * Générateur de code intermédiaire à 3 adresses
 */
public class GenerateurCode3Adresses {

    private List<Instruction3Adresses> instructions;
    private int compteurTemp;
    private int compteurEtiquette;

    public GenerateurCode3Adresses() {
        this.instructions = new ArrayList<>();
        this.compteurTemp = 0;
        this.compteurEtiquette = 0;
    }

    /**
     * Génère un nouveau nom de variable temporaire
     */
    public String nouvTemp() {
        return "t" + (++compteurTemp);
    }

    /**
     * Génère une nouvelle étiquette
     */
    public String nouvEtiquette() {
        return "L" + (++compteurEtiquette);
    }

    /**
     * Ajoute une instruction au code généré
     */
    public void generer(Instruction3Adresses instruction) {
        instruction.setNumero(instructions.size() + 1);
        instructions.add(instruction);
    }

    /**
     * Génère une affectation binaire: x := y op z
     */
    public void genAffectation(String resultat, String op1, String operateur, String op2) {
        generer(Instruction3Adresses.affectation(resultat, op1, operateur, op2));
    }

    /**
     * Génère une copie: x := y
     */
    public void genCopie(String resultat, String source) {
        generer(Instruction3Adresses.copie(resultat, source));
    }

    /**
     * Génère une opération unaire: x := op y
     */
    public void genUnaire(String resultat, String operateur, String operande) {
        generer(Instruction3Adresses.unaire(resultat, operateur, operande));
    }

    /**
     * Génère une étiquette: L:
     */
    public void genEtiquette(String label) {
        generer(Instruction3Adresses.etiquette(label));
    }

    /**
     * Génère un saut inconditionnel: aller_a L
     */
    public void genSaut(String label) {
        generer(Instruction3Adresses.saut(label));
    }

    /**
     * Génère un saut conditionnel: si x oprel y aller_a L
     */
    public void genSautConditionnel(String op1, String operateur, String op2, String label) {
        generer(Instruction3Adresses.sautConditionnel(op1, operateur, op2, label));
    }

    /**
     * Génère un saut si faux: si x = 0 aller_a L
     */
    public void genSautSiFaux(String condition, String label) {
        generer(Instruction3Adresses.sautSiFaux(condition, label));
    }

    /**
     * Génère une instruction de lecture
     */
    public void genLire(String variable) {
        generer(Instruction3Adresses.lire(variable));
    }

    /**
     * Génère une instruction d'écriture
     */
    public void genEcrire(String expression) {
        generer(Instruction3Adresses.ecrire(expression));
    }

    /**
     * Retourne la liste des instructions
     */
    public List<Instruction3Adresses> getInstructions() {
        return instructions;
    }

    /**
     * Affiche le code à 3 adresses généré
     */
    public void afficher() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║              CODE INTERMEDIAIRE (3 ADRESSES)              ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        for (Instruction3Adresses inst : instructions) {
            System.out.println("║ " + String.format("%-56s", inst.toString()) + " ║");
        }
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}
