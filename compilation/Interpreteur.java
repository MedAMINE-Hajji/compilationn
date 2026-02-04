import java.util.*;

/**
 * Interpréteur pour le code à 3 adresses
 * Permet d'exécuter directement le code intermédiaire
 */
public class Interpreteur {

    private Map<String, Integer> memoire;
    private List<Instruction3Adresses> instructions;
    private Map<String, Integer> etiquettes; // étiquette -> index instruction
    private java.util.Scanner scannerEntree;

    public Interpreteur() {
        this.memoire = new HashMap<>();
        this.etiquettes = new HashMap<>();
        this.scannerEntree = new java.util.Scanner(System.in);
    }

    /**
     * Exécute le code à 3 adresses
     */
    public void executer(List<Instruction3Adresses> instructions) {
        this.instructions = instructions;

        // Première passe: collecter les étiquettes
        for (int i = 0; i < instructions.size(); i++) {
            Instruction3Adresses inst = instructions.get(i);
            if (inst.getType() == Instruction3Adresses.TypeInstruction.ETIQUETTE) {
                etiquettes.put(inst.getEtiquette(), i);
            }
        }

        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                 EXECUTION DU PROGRAMME                    ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");

        // Exécution
        int pc = 0; // Program Counter
        while (pc < instructions.size()) {
            Instruction3Adresses inst = instructions.get(pc);
            int prochainPc = executerInstruction(inst, pc);
            pc = prochainPc;
        }

        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.println("║              FIN DE L'EXECUTION                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");

        // Afficher l'état final de la mémoire
        afficherMemoire();
    }

    private int executerInstruction(Instruction3Adresses inst, int pc) {
        switch (inst.getType()) {
            case AFFECTATION:
                return executerAffectation(inst, pc);
            case COPIE:
                return executerCopie(inst, pc);
            case UNAIRE:
                return executerUnaire(inst, pc);
            case ETIQUETTE:
                return pc + 1;
            case SAUT:
                return etiquettes.get(inst.getEtiquette());
            case SAUT_SI_FAUX:
                return executerSautSiFaux(inst, pc);
            case SAUT_COND:
                return executerSautConditionnel(inst, pc);
            case LIRE:
                return executerLire(inst, pc);
            case ECRIRE:
                return executerEcrire(inst, pc);
            default:
                return pc + 1;
        }
    }

    private int executerAffectation(Instruction3Adresses inst, int pc) {
        int val1 = getValeur(inst.getOperande1());
        int val2 = getValeur(inst.getOperande2());
        int resultat = 0;

        switch (inst.getOperateur()) {
            case "+":
                resultat = val1 + val2;
                break;
            case "-":
                resultat = val1 - val2;
                break;
            case "*":
                resultat = val1 * val2;
                break;
            case "/":
                if (val2 != 0)
                    resultat = val1 / val2;
                else {
                    System.out.println("║ ERREUR: Division par zéro!");
                    resultat = 0;
                }
                break;
            case "<":
                resultat = (val1 < val2) ? 1 : 0;
                break;
            case ">":
                resultat = (val1 > val2) ? 1 : 0;
                break;
            case "<=":
                resultat = (val1 <= val2) ? 1 : 0;
                break;
            case ">=":
                resultat = (val1 >= val2) ? 1 : 0;
                break;
            case "=":
                resultat = (val1 == val2) ? 1 : 0;
                break;
            case "<>":
                resultat = (val1 != val2) ? 1 : 0;
                break;
            case "et":
                resultat = (val1 != 0 && val2 != 0) ? 1 : 0;
                break;
            case "ou":
                resultat = (val1 != 0 || val2 != 0) ? 1 : 0;
                break;
        }

        memoire.put(inst.getResultat(), resultat);
        return pc + 1;
    }

    private int executerCopie(Instruction3Adresses inst, int pc) {
        int valeur = getValeur(inst.getOperande1());
        memoire.put(inst.getResultat(), valeur);
        return pc + 1;
    }

    private int executerUnaire(Instruction3Adresses inst, int pc) {
        int valeur = getValeur(inst.getOperande1());

        if (inst.getOperateur().equals("-")) {
            valeur = -valeur;
        }

        memoire.put(inst.getResultat(), valeur);
        return pc + 1;
    }

    private int executerSautSiFaux(Instruction3Adresses inst, int pc) {
        int valeur = getValeur(inst.getOperande1());
        if (valeur == 0) {
            return etiquettes.get(inst.getEtiquette());
        }
        return pc + 1;
    }

    private int executerSautConditionnel(Instruction3Adresses inst, int pc) {
        int val1 = getValeur(inst.getOperande1());
        int val2 = getValeur(inst.getOperande2());
        boolean condition = false;

        switch (inst.getOperateur()) {
            case "<":
                condition = val1 < val2;
                break;
            case ">":
                condition = val1 > val2;
                break;
            case "<=":
                condition = val1 <= val2;
                break;
            case ">=":
                condition = val1 >= val2;
                break;
            case "=":
                condition = val1 == val2;
                break;
            case "<>":
                condition = val1 != val2;
                break;
        }

        if (condition) {
            return etiquettes.get(inst.getEtiquette());
        }
        return pc + 1;
    }

    private int executerLire(Instruction3Adresses inst, int pc) {
        System.out.print("║ Entrez la valeur de " + inst.getResultat() + ": ");
        try {
            int valeur = scannerEntree.nextInt();
            memoire.put(inst.getResultat(), valeur);
        } catch (Exception e) {
            memoire.put(inst.getResultat(), 0);
        }
        return pc + 1;
    }

    private int executerEcrire(Instruction3Adresses inst, int pc) {
        int valeur = getValeur(inst.getOperande1());
        System.out.println("║ Sortie: " + inst.getOperande1() + " = " + valeur);
        return pc + 1;
    }

    private int getValeur(String operande) {
        if (operande == null)
            return 0;

        // Si c'est un nombre
        try {
            return Integer.parseInt(operande);
        } catch (NumberFormatException e) {
            // C'est une variable ou un temporaire
            return memoire.getOrDefault(operande, 0);
        }
    }

    private void afficherMemoire() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                    ETAT DE LA MEMOIRE                     ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        for (Map.Entry<String, Integer> entry : memoire.entrySet()) {
            if (!entry.getKey().startsWith("t")) { // Ignorer les temporaires
                System.out.printf("║ %-20s = %-33d ║%n", entry.getKey(), entry.getValue());
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}
