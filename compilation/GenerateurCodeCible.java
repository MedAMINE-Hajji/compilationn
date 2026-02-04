import java.util.*;

/**
 * Générateur de code cible (assembleur simplifié)
 * Traduit le code à 3 adresses en code assembleur
 * 
 * Instructions supportées:
 * - MOV source, dest : copie source dans dest
 * - ADD source, dest : dest := dest + source
 * - SUB source, dest : dest := dest - source
 * - MUL source, dest : dest := dest * source
 * - DIV source, dest : dest := dest / source
 * - CMP op1, op2 : compare op1 et op2
 * - JMP label : saut inconditionnel
 * - JE label : saut si égal
 * - JNE label : saut si différent
 * - JL label : saut si inférieur
 * - JLE label : saut si inférieur ou égal
 * - JG label : saut si supérieur
 * - JGE label : saut si supérieur ou égal
 * - READ dest : lecture entrée
 * - WRITE source : écriture sortie
 * - NEG dest : négation (dest := -dest)
 */
public class GenerateurCodeCible {

    private List<String> codeAssembleur;
    private Map<String, Integer> descripteurRegistres; // registre -> contenu
    private Map<String, String> descripteurAdresses; // variable -> emplacement
    private String[] registres = { "R0", "R1", "R2", "R3" };
    private int registreLibre;
    private TableSymboles tableSymboles;

    public GenerateurCodeCible(TableSymboles tableSymboles) {
        this.codeAssembleur = new ArrayList<>();
        this.descripteurRegistres = new HashMap<>();
        this.descripteurAdresses = new HashMap<>();
        this.registreLibre = 0;
        this.tableSymboles = tableSymboles;
    }

    /**
     * Génère le code cible à partir du code à 3 adresses
     */
    public void generer(List<Instruction3Adresses> instructions) {
        codeAssembleur.add("; Programme MiniLang compilé");
        codeAssembleur.add("; ================================");
        codeAssembleur.add("SECTION .data");

        // Déclarer les variables
        for (TableSymboles.Symbole s : tableSymboles.getTousLesSymboles()) {
            codeAssembleur.add("    " + s.getNom() + " DD 0");
        }

        codeAssembleur.add("");
        codeAssembleur.add("SECTION .text");
        codeAssembleur.add("    global _start");
        codeAssembleur.add("_start:");

        // Traduire chaque instruction
        for (Instruction3Adresses inst : instructions) {
            traduireInstruction(inst);
        }

        // Fin du programme
        codeAssembleur.add("");
        codeAssembleur.add("    ; Fin du programme");
        codeAssembleur.add("    MOV R0, 0");
        codeAssembleur.add("    HALT");
    }

    private void traduireInstruction(Instruction3Adresses inst) {
        codeAssembleur.add("");
        codeAssembleur.add("    ; " + inst.toString());

        switch (inst.getType()) {
            case AFFECTATION:
                traduireAffectation(inst);
                break;
            case COPIE:
                traduireCopie(inst);
                break;
            case UNAIRE:
                traduireUnaire(inst);
                break;
            case ETIQUETTE:
                codeAssembleur.add(inst.getEtiquette() + ":");
                break;
            case SAUT:
                codeAssembleur.add("    JMP " + inst.getEtiquette());
                break;
            case SAUT_SI_FAUX:
                traduireSautSiFaux(inst);
                break;
            case SAUT_COND:
                traduireSautConditionnel(inst);
                break;
            case LIRE:
                codeAssembleur.add("    READ " + inst.getResultat());
                break;
            case ECRIRE:
                codeAssembleur.add("    WRITE " + inst.getOperande1());
                break;
            default:
                codeAssembleur.add("    NOP");
        }
    }

    /**
     * Traduit une affectation binaire: x := y op z
     * Code généré:
     * MOV y, R
     * OP z, R
     * MOV R, x
     */
    private void traduireAffectation(Instruction3Adresses inst) {
        String resultat = inst.getResultat();
        String op1 = inst.getOperande1();
        String operateur = inst.getOperateur();
        String op2 = inst.getOperande2();

        String reg = obtenirRegistre();

        // Charger op1 dans le registre
        codeAssembleur.add("    MOV " + op1 + ", " + reg);

        // Appliquer l'opération
        String instrOp = getInstructionOperation(operateur);
        if (instrOp.equals("CMP")) {
            // Pour les comparaisons relationnelles
            codeAssembleur.add("    CMP " + reg + ", " + op2);
            String setSuivant = getSetInstruction(operateur);
            codeAssembleur.add("    " + setSuivant + " " + reg);
        } else {
            codeAssembleur.add("    " + instrOp + " " + op2 + ", " + reg);
        }

        // Stocker le résultat
        codeAssembleur.add("    MOV " + reg + ", " + resultat);

        libererRegistre(reg);
    }

    /**
     * Traduit une copie: x := y
     */
    private void traduireCopie(Instruction3Adresses inst) {
        String resultat = inst.getResultat();
        String source = inst.getOperande1();

        String reg = obtenirRegistre();
        codeAssembleur.add("    MOV " + source + ", " + reg);
        codeAssembleur.add("    MOV " + reg + ", " + resultat);
        libererRegistre(reg);
    }

    /**
     * Traduit une opération unaire: x := op y
     */
    private void traduireUnaire(Instruction3Adresses inst) {
        String resultat = inst.getResultat();
        String operateur = inst.getOperateur();
        String operande = inst.getOperande1();

        String reg = obtenirRegistre();
        codeAssembleur.add("    MOV " + operande + ", " + reg);

        if (operateur.equals("-")) {
            codeAssembleur.add("    NEG " + reg);
        }

        codeAssembleur.add("    MOV " + reg + ", " + resultat);
        libererRegistre(reg);
    }

    /**
     * Traduit un saut si faux: si x = 0 aller_a L
     */
    private void traduireSautSiFaux(Instruction3Adresses inst) {
        String condition = inst.getOperande1();
        String label = inst.getEtiquette();

        String reg = obtenirRegistre();
        codeAssembleur.add("    MOV " + condition + ", " + reg);
        codeAssembleur.add("    CMP " + reg + ", 0");
        codeAssembleur.add("    JE " + label);
        libererRegistre(reg);
    }

    /**
     * Traduit un saut conditionnel: si x oprel y aller_a L
     */
    private void traduireSautConditionnel(Instruction3Adresses inst) {
        String op1 = inst.getOperande1();
        String operateur = inst.getOperateur();
        String op2 = inst.getOperande2();
        String label = inst.getEtiquette();

        String reg = obtenirRegistre();
        codeAssembleur.add("    MOV " + op1 + ", " + reg);
        codeAssembleur.add("    CMP " + reg + ", " + op2);

        String jmpInstr = getJumpInstruction(operateur);
        codeAssembleur.add("    " + jmpInstr + " " + label);
        libererRegistre(reg);
    }

    private String getInstructionOperation(String op) {
        switch (op) {
            case "+":
                return "ADD";
            case "-":
                return "SUB";
            case "*":
                return "MUL";
            case "/":
                return "DIV";
            case "<":
            case ">":
            case "<=":
            case ">=":
            case "=":
            case "<>":
                return "CMP";
            case "et":
                return "AND";
            case "ou":
                return "OR";
            default:
                return "NOP";
        }
    }

    private String getSetInstruction(String op) {
        switch (op) {
            case "<":
                return "SETL";
            case ">":
                return "SETG";
            case "<=":
                return "SETLE";
            case ">=":
                return "SETGE";
            case "=":
                return "SETE";
            case "<>":
                return "SETNE";
            default:
                return "NOP";
        }
    }

    private String getJumpInstruction(String op) {
        switch (op) {
            case "<":
                return "JL";
            case ">":
                return "JG";
            case "<=":
                return "JLE";
            case ">=":
                return "JGE";
            case "=":
                return "JE";
            case "<>":
                return "JNE";
            default:
                return "JMP";
        }
    }

    private String obtenirRegistre() {
        if (registreLibre < registres.length) {
            return registres[registreLibre++];
        }
        // Si tous les registres sont occupés, utiliser R0
        return registres[0];
    }

    private void libererRegistre(String reg) {
        if (registreLibre > 0) {
            registreLibre--;
        }
    }

    /**
     * Affiche le code assembleur généré
     */
    public void afficher() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                    CODE CIBLE (ASSEMBLEUR)                ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        for (String ligne : codeAssembleur) {
            System.out.println("║ " + String.format("%-56s", ligne) + " ║");
        }
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    public List<String> getCodeAssembleur() {
        return codeAssembleur;
    }
}
