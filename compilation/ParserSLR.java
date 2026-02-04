import java.util.*;

/**
 * Analyseur syntaxique SLR (Simple LR) avec affichage détaillé des étapes
 * 
 * Grammaire simplifiée du langage MiniLang pour SLR:
 * 
 * 0. P' -> P
 * 1. P -> programme ID debut L fin
 * 2. L -> I L
 * 3. L -> ε
 * 4. I -> ID := E ;
 * 5. I -> si C alors L finsi ;
 * 6. I -> si C alors L sinon L finsi ;
 * 7. I -> tantque C faire L fintantque ;
 * 8. I -> ecrire E ;
 * 9. I -> lire ID ;
 * 10. C -> E R E
 * 11. E -> E + T
 * 12. E -> E - T
 * 13. E -> T
 * 14. T -> T * F
 * 15. T -> T / F
 * 16. T -> F
 * 17. F -> ID
 * 18. F -> NOMBRE
 * 19. F -> ( E )
 * 20. R -> <
 * 21. R -> >
 * 22. R -> <=
 * 23. R -> >=
 * 24. R -> =
 * 25. R -> <>
 */
public class ParserSLR {

    // Action possible dans la table ACTION
    enum Action {
        SHIFT, REDUCE, ACCEPT, ERROR
    }

    static class ActionEntry {
        Action action;
        int numero; // numéro d'état pour SHIFT, numéro de règle pour REDUCE

        ActionEntry(Action action, int numero) {
            this.action = action;
            this.numero = numero;
        }

        ActionEntry(Action action) {
            this.action = action;
            this.numero = -1;
        }

        @Override
        public String toString() {
            switch (action) {
                case SHIFT:
                    return "s" + numero;
                case REDUCE:
                    return "r" + numero;
                case ACCEPT:
                    return "acc";
                default:
                    return "err";
            }
        }
    }

    static class Regle {
        String gauche;
        String[] droite;

        Regle(String gauche, String... droite) {
            this.gauche = gauche;
            this.droite = droite;
        }

        @Override
        public String toString() {
            return gauche + " → " + String.join(" ", droite);
        }
    }

    private List<UniteLexicale> tokens;
    private int position;
    private Stack<Integer> pile;
    private Stack<String> pileSymboles;
    private TableSymboles tableSymboles;
    private GenerateurCode3Adresses generateur;

    // Tables SLR
    private Map<Integer, Map<String, ActionEntry>> tableAction;
    private Map<Integer, Map<String, Integer>> tableGoto;
    private List<Regle> regles;

    public ParserSLR(List<UniteLexicale> tokens) {
        this.tokens = tokens;
        this.position = 0;
        this.pile = new Stack<>();
        this.pileSymboles = new Stack<>();
        this.tableSymboles = new TableSymboles();
        this.generateur = new GenerateurCode3Adresses();

        initialiserRegles();
        construireTablesSLR();
    }

    private void initialiserRegles() {
        regles = new ArrayList<>();
        regles.add(new Regle("P'", "P")); // 0
        regles.add(new Regle("P", "programme", "ID", "debut", "L", "fin")); // 1
        regles.add(new Regle("L", "I", "L")); // 2
        regles.add(new Regle("L", "ε")); // 3
        regles.add(new Regle("I", "ID", ":=", "E", ";")); // 4
        regles.add(new Regle("I", "si", "C", "alors", "L", "finsi", ";")); // 5
        regles.add(new Regle("I", "si", "C", "alors", "L", "sinon", "L", "finsi", ";")); // 6
        regles.add(new Regle("I", "tantque", "C", "faire", "L", "fintantque", ";")); // 7
        regles.add(new Regle("I", "ecrire", "E", ";")); // 8
        regles.add(new Regle("I", "lire", "ID", ";")); // 9
        regles.add(new Regle("C", "E", "R", "E")); // 10
        regles.add(new Regle("E", "E", "+", "T")); // 11
        regles.add(new Regle("E", "E", "-", "T")); // 12
        regles.add(new Regle("E", "T")); // 13
        regles.add(new Regle("T", "T", "*", "F")); // 14
        regles.add(new Regle("T", "T", "/", "F")); // 15
        regles.add(new Regle("T", "F")); // 16
        regles.add(new Regle("F", "ID")); // 17
        regles.add(new Regle("F", "NOMBRE")); // 18
        regles.add(new Regle("F", "(", "E", ")")); // 19
        regles.add(new Regle("R", "<")); // 20
        regles.add(new Regle("R", ">")); // 21
        regles.add(new Regle("R", "<=")); // 22
        regles.add(new Regle("R", ">=")); // 23
        regles.add(new Regle("R", "=")); // 24
        regles.add(new Regle("R", "<>")); // 25
    }

    /**
     * Construction des tables ACTION et GOTO pour l'analyseur SLR
     * Cette version simplifie avec des tables codées en dur pour la grammaire
     * MiniLang
     */
    private void construireTablesSLR() {
        tableAction = new HashMap<>();
        tableGoto = new HashMap<>();

        // État 0
        Map<String, ActionEntry> action0 = new HashMap<>();
        action0.put("programme", new ActionEntry(Action.SHIFT, 2));
        tableAction.put(0, action0);

        Map<String, Integer> goto0 = new HashMap<>();
        goto0.put("P", 1);
        tableGoto.put(0, goto0);

        // État 1 - ACCEPT
        Map<String, ActionEntry> action1 = new HashMap<>();
        action1.put("$", new ActionEntry(Action.ACCEPT));
        tableAction.put(1, action1);

        // État 2
        Map<String, ActionEntry> action2 = new HashMap<>();
        action2.put("ID", new ActionEntry(Action.SHIFT, 3));
        tableAction.put(2, action2);

        // État 3
        Map<String, ActionEntry> action3 = new HashMap<>();
        action3.put("debut", new ActionEntry(Action.SHIFT, 4));
        tableAction.put(3, action3);

        // État 4
        Map<String, ActionEntry> action4 = new HashMap<>();
        action4.put("ID", new ActionEntry(Action.SHIFT, 8));
        action4.put("si", new ActionEntry(Action.SHIFT, 9));
        action4.put("tantque", new ActionEntry(Action.SHIFT, 10));
        action4.put("ecrire", new ActionEntry(Action.SHIFT, 11));
        action4.put("lire", new ActionEntry(Action.SHIFT, 12));
        action4.put("fin", new ActionEntry(Action.REDUCE, 3)); // L -> ε
        action4.put("sinon", new ActionEntry(Action.REDUCE, 3));
        action4.put("finsi", new ActionEntry(Action.REDUCE, 3));
        action4.put("fintantque", new ActionEntry(Action.REDUCE, 3));
        tableAction.put(4, action4);

        Map<String, Integer> goto4 = new HashMap<>();
        goto4.put("L", 5);
        goto4.put("I", 6);
        tableGoto.put(4, goto4);

        // État 5
        Map<String, ActionEntry> action5 = new HashMap<>();
        action5.put("fin", new ActionEntry(Action.SHIFT, 7));
        tableAction.put(5, action5);

        // État 6 - L -> I L
        Map<String, ActionEntry> action6 = new HashMap<>();
        action6.put("ID", new ActionEntry(Action.SHIFT, 8));
        action6.put("si", new ActionEntry(Action.SHIFT, 9));
        action6.put("tantque", new ActionEntry(Action.SHIFT, 10));
        action6.put("ecrire", new ActionEntry(Action.SHIFT, 11));
        action6.put("lire", new ActionEntry(Action.SHIFT, 12));
        action6.put("fin", new ActionEntry(Action.REDUCE, 3));
        action6.put("sinon", new ActionEntry(Action.REDUCE, 3));
        action6.put("finsi", new ActionEntry(Action.REDUCE, 3));
        action6.put("fintantque", new ActionEntry(Action.REDUCE, 3));
        tableAction.put(6, action6);

        Map<String, Integer> goto6 = new HashMap<>();
        goto6.put("L", 13);
        goto6.put("I", 6); // Ajout de la transition récursive pour I
        tableGoto.put(6, goto6);

        // État 7 - P -> programme ID debut L fin
        Map<String, ActionEntry> action7 = new HashMap<>();
        action7.put("$", new ActionEntry(Action.REDUCE, 1));
        tableAction.put(7, action7);

        // État 8 - affectation ID
        Map<String, ActionEntry> action8 = new HashMap<>();
        action8.put(":=", new ActionEntry(Action.SHIFT, 14));
        tableAction.put(8, action8);

        // État 9 - si
        Map<String, ActionEntry> action9 = new HashMap<>();
        action9.put("ID", new ActionEntry(Action.SHIFT, 19));
        action9.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action9.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(9, action9);

        Map<String, Integer> goto9 = new HashMap<>();
        goto9.put("C", 15);
        goto9.put("E", 16);
        goto9.put("T", 17);
        goto9.put("F", 18);
        tableGoto.put(9, goto9);

        // État 10 - tantque
        Map<String, ActionEntry> action10 = new HashMap<>();
        action10.put("ID", new ActionEntry(Action.SHIFT, 19));
        action10.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action10.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(10, action10);

        Map<String, Integer> goto10 = new HashMap<>();
        goto10.put("C", 22);
        goto10.put("E", 16);
        goto10.put("T", 17);
        goto10.put("F", 18);
        tableGoto.put(10, goto10);

        // État 11 - ecrire
        Map<String, ActionEntry> action11 = new HashMap<>();
        action11.put("ID", new ActionEntry(Action.SHIFT, 19));
        action11.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action11.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(11, action11);

        Map<String, Integer> goto11 = new HashMap<>();
        goto11.put("E", 23);
        goto11.put("T", 17);
        goto11.put("F", 18);
        tableGoto.put(11, goto11);

        // État 12 - lire
        Map<String, ActionEntry> action12 = new HashMap<>();
        action12.put("ID", new ActionEntry(Action.SHIFT, 24));
        tableAction.put(12, action12);

        // État 13 - L -> I L
        Map<String, ActionEntry> action13 = new HashMap<>();
        action13.put("fin", new ActionEntry(Action.REDUCE, 2));
        action13.put("sinon", new ActionEntry(Action.REDUCE, 2));
        action13.put("finsi", new ActionEntry(Action.REDUCE, 2));
        action13.put("fintantque", new ActionEntry(Action.REDUCE, 2));
        tableAction.put(13, action13);

        // État 14 - :=
        Map<String, ActionEntry> action14 = new HashMap<>();
        action14.put("ID", new ActionEntry(Action.SHIFT, 19));
        action14.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action14.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(14, action14);

        Map<String, Integer> goto14 = new HashMap<>();
        goto14.put("E", 25);
        goto14.put("T", 17);
        goto14.put("F", 18);
        tableGoto.put(14, goto14);

        // Ajouter plus d'états pour gérer complètement la grammaire...
        // Pour la démonstration, j'ajoute les états essentiels

        construireEtatsSupplementaires();
    }

    private void construireEtatsSupplementaires() {
        // État 15 - si C
        Map<String, ActionEntry> action15 = new HashMap<>();
        action15.put("alors", new ActionEntry(Action.SHIFT, 26));
        tableAction.put(15, action15);

        // État 16 - C -> E . R E et E -> E . + T et E -> E . - T
        Map<String, ActionEntry> action16 = new HashMap<>();
        action16.put("<", new ActionEntry(Action.SHIFT, 27));
        action16.put(">", new ActionEntry(Action.SHIFT, 28));
        action16.put("<=", new ActionEntry(Action.SHIFT, 29));
        action16.put(">=", new ActionEntry(Action.SHIFT, 30));
        action16.put("=", new ActionEntry(Action.SHIFT, 31));
        action16.put("<>", new ActionEntry(Action.SHIFT, 32));
        action16.put("+", new ActionEntry(Action.SHIFT, 33));
        action16.put("-", new ActionEntry(Action.SHIFT, 34));
        tableAction.put(16, action16);

        Map<String, Integer> goto16 = new HashMap<>();
        goto16.put("R", 35);
        tableGoto.put(16, goto16);

        // État 17 - E -> T et T -> T . * F et T -> T . / F
        Map<String, ActionEntry> action17 = new HashMap<>();
        action17.put("*", new ActionEntry(Action.SHIFT, 36));
        action17.put("/", new ActionEntry(Action.SHIFT, 37));
        action17.put("+", new ActionEntry(Action.REDUCE, 13));
        action17.put("-", new ActionEntry(Action.REDUCE, 13));
        action17.put("<", new ActionEntry(Action.REDUCE, 13));
        action17.put(">", new ActionEntry(Action.REDUCE, 13));
        action17.put("<=", new ActionEntry(Action.REDUCE, 13));
        action17.put(">=", new ActionEntry(Action.REDUCE, 13));
        action17.put("=", new ActionEntry(Action.REDUCE, 13));
        action17.put("<>", new ActionEntry(Action.REDUCE, 13));
        action17.put(";", new ActionEntry(Action.REDUCE, 13));
        action17.put(")", new ActionEntry(Action.REDUCE, 13));
        action17.put("alors", new ActionEntry(Action.REDUCE, 13));
        action17.put("faire", new ActionEntry(Action.REDUCE, 13));
        tableAction.put(17, action17);

        // État 18 - T -> F
        Map<String, ActionEntry> action18 = new HashMap<>();
        action18.put("*", new ActionEntry(Action.REDUCE, 16));
        action18.put("/", new ActionEntry(Action.REDUCE, 16));
        action18.put("+", new ActionEntry(Action.REDUCE, 16));
        action18.put("-", new ActionEntry(Action.REDUCE, 16));
        action18.put("<", new ActionEntry(Action.REDUCE, 16));
        action18.put(">", new ActionEntry(Action.REDUCE, 16));
        action18.put("<=", new ActionEntry(Action.REDUCE, 16));
        action18.put(">=", new ActionEntry(Action.REDUCE, 16));
        action18.put("=", new ActionEntry(Action.REDUCE, 16));
        action18.put("<>", new ActionEntry(Action.REDUCE, 16));
        action18.put(";", new ActionEntry(Action.REDUCE, 16));
        action18.put(")", new ActionEntry(Action.REDUCE, 16));
        action18.put("alors", new ActionEntry(Action.REDUCE, 16));
        action18.put("faire", new ActionEntry(Action.REDUCE, 16));
        tableAction.put(18, action18);

        // État 19 - F -> ID
        Map<String, ActionEntry> action19 = new HashMap<>();
        action19.put("*", new ActionEntry(Action.REDUCE, 17));
        action19.put("/", new ActionEntry(Action.REDUCE, 17));
        action19.put("+", new ActionEntry(Action.REDUCE, 17));
        action19.put("-", new ActionEntry(Action.REDUCE, 17));
        action19.put("<", new ActionEntry(Action.REDUCE, 17));
        action19.put(">", new ActionEntry(Action.REDUCE, 17));
        action19.put("<=", new ActionEntry(Action.REDUCE, 17));
        action19.put(">=", new ActionEntry(Action.REDUCE, 17));
        action19.put("=", new ActionEntry(Action.REDUCE, 17));
        action19.put("<>", new ActionEntry(Action.REDUCE, 17));
        action19.put(";", new ActionEntry(Action.REDUCE, 17));
        action19.put(")", new ActionEntry(Action.REDUCE, 17));
        action19.put("alors", new ActionEntry(Action.REDUCE, 17));
        action19.put("faire", new ActionEntry(Action.REDUCE, 17));
        tableAction.put(19, action19);

        // État 20 - F -> NOMBRE
        Map<String, ActionEntry> action20 = new HashMap<>();
        action20.put("*", new ActionEntry(Action.REDUCE, 18));
        action20.put("/", new ActionEntry(Action.REDUCE, 18));
        action20.put("+", new ActionEntry(Action.REDUCE, 18));
        action20.put("-", new ActionEntry(Action.REDUCE, 18));
        action20.put("<", new ActionEntry(Action.REDUCE, 18));
        action20.put(">", new ActionEntry(Action.REDUCE, 18));
        action20.put("<=", new ActionEntry(Action.REDUCE, 18));
        action20.put(">=", new ActionEntry(Action.REDUCE, 18));
        action20.put("=", new ActionEntry(Action.REDUCE, 18));
        action20.put("<>", new ActionEntry(Action.REDUCE, 18));
        action20.put(";", new ActionEntry(Action.REDUCE, 18));
        action20.put(")", new ActionEntry(Action.REDUCE, 18));
        action20.put("alors", new ActionEntry(Action.REDUCE, 18));
        action20.put("faire", new ActionEntry(Action.REDUCE, 18));
        tableAction.put(20, action20);

        // Continuer avec les autres états...
        ajouterEtatsFinaux();
    }

    private void ajouterEtatsFinaux() {
        // État 21 - (
        Map<String, ActionEntry> action21 = new HashMap<>();
        action21.put("ID", new ActionEntry(Action.SHIFT, 19));
        action21.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action21.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(21, action21);

        Map<String, Integer> goto21 = new HashMap<>();
        goto21.put("E", 38);
        goto21.put("T", 17);
        goto21.put("F", 18);
        tableGoto.put(21, goto21);

        // État 22 - tantque C
        Map<String, ActionEntry> action22 = new HashMap<>();
        action22.put("faire", new ActionEntry(Action.SHIFT, 39));
        tableAction.put(22, action22);

        // État 23 - ecrire E
        Map<String, ActionEntry> action23 = new HashMap<>();
        action23.put("+", new ActionEntry(Action.SHIFT, 33));
        action23.put("-", new ActionEntry(Action.SHIFT, 34));
        action23.put(";", new ActionEntry(Action.SHIFT, 40));
        tableAction.put(23, action23);

        // État 24 - lire ID
        Map<String, ActionEntry> action24 = new HashMap<>();
        action24.put(";", new ActionEntry(Action.SHIFT, 41));
        tableAction.put(24, action24);

        // État 25 - ID := E
        Map<String, ActionEntry> action25 = new HashMap<>();
        action25.put("+", new ActionEntry(Action.SHIFT, 33));
        action25.put("-", new ActionEntry(Action.SHIFT, 34));
        action25.put(";", new ActionEntry(Action.SHIFT, 42));
        tableAction.put(25, action25);

        // Ajout des réductions et shifts finaux
        ajouterDerniersEtats();
    }

    private void ajouterDerniersEtats() {
        // État 26 - si C alors
        Map<String, ActionEntry> action26 = new HashMap<>();
        action26.put("ID", new ActionEntry(Action.SHIFT, 8));
        action26.put("si", new ActionEntry(Action.SHIFT, 9));
        action26.put("tantque", new ActionEntry(Action.SHIFT, 10));
        action26.put("ecrire", new ActionEntry(Action.SHIFT, 11));
        action26.put("lire", new ActionEntry(Action.SHIFT, 12));
        action26.put("finsi", new ActionEntry(Action.REDUCE, 3));
        action26.put("sinon", new ActionEntry(Action.REDUCE, 3));
        tableAction.put(26, action26);

        Map<String, Integer> goto26 = new HashMap<>();
        goto26.put("L", 43);
        goto26.put("I", 6);
        tableGoto.put(26, goto26);

        // États 27-32 pour les opérateurs relationnels - après R, on doit lire E
        // C -> E R . E donc on shift ID, NOMBRE ou (
        // État 27 - après <
        Map<String, ActionEntry> action27 = new HashMap<>();
        action27.put("ID", new ActionEntry(Action.SHIFT, 19));
        action27.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action27.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(27, action27);
        Map<String, Integer> goto27 = new HashMap<>();
        goto27.put("E", 46);
        goto27.put("T", 17);
        goto27.put("F", 18);
        tableGoto.put(27, goto27);

        // État 28 - après >
        Map<String, ActionEntry> action28 = new HashMap<>();
        action28.put("ID", new ActionEntry(Action.SHIFT, 19));
        action28.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action28.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(28, action28);
        Map<String, Integer> goto28 = new HashMap<>();
        goto28.put("E", 46);
        goto28.put("T", 17);
        goto28.put("F", 18);
        tableGoto.put(28, goto28);

        // État 29 - après <=
        Map<String, ActionEntry> action29 = new HashMap<>();
        action29.put("ID", new ActionEntry(Action.SHIFT, 19));
        action29.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action29.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(29, action29);
        Map<String, Integer> goto29 = new HashMap<>();
        goto29.put("E", 46);
        goto29.put("T", 17);
        goto29.put("F", 18);
        tableGoto.put(29, goto29);

        // État 30 - après >=
        Map<String, ActionEntry> action30 = new HashMap<>();
        action30.put("ID", new ActionEntry(Action.SHIFT, 19));
        action30.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action30.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(30, action30);
        Map<String, Integer> goto30 = new HashMap<>();
        goto30.put("E", 46);
        goto30.put("T", 17);
        goto30.put("F", 18);
        tableGoto.put(30, goto30);

        // État 31 - après =
        Map<String, ActionEntry> action31 = new HashMap<>();
        action31.put("ID", new ActionEntry(Action.SHIFT, 19));
        action31.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action31.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(31, action31);
        Map<String, Integer> goto31 = new HashMap<>();
        goto31.put("E", 46);
        goto31.put("T", 17);
        goto31.put("F", 18);
        tableGoto.put(31, goto31);

        // État 32 - après <>
        Map<String, ActionEntry> action32 = new HashMap<>();
        action32.put("ID", new ActionEntry(Action.SHIFT, 19));
        action32.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action32.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(32, action32);
        Map<String, Integer> goto32 = new HashMap<>();
        goto32.put("E", 46);
        goto32.put("T", 17);
        goto32.put("F", 18);
        tableGoto.put(32, goto32);

        // État 33 - E + (shift T)
        Map<String, ActionEntry> action33 = new HashMap<>();
        action33.put("ID", new ActionEntry(Action.SHIFT, 19));
        action33.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action33.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(33, action33);

        Map<String, Integer> goto33 = new HashMap<>();
        goto33.put("T", 44);
        goto33.put("F", 18);
        tableGoto.put(33, goto33);

        // État 34 - E - (shift T)
        Map<String, ActionEntry> action34 = new HashMap<>();
        action34.put("ID", new ActionEntry(Action.SHIFT, 19));
        action34.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action34.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(34, action34);

        Map<String, Integer> goto34 = new HashMap<>();
        goto34.put("T", 45);
        goto34.put("F", 18);
        tableGoto.put(34, goto34);

        // État 35 - C -> E R . E
        Map<String, ActionEntry> action35 = new HashMap<>();
        action35.put("ID", new ActionEntry(Action.SHIFT, 19));
        action35.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action35.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(35, action35);

        Map<String, Integer> goto35 = new HashMap<>();
        goto35.put("E", 46);
        goto35.put("T", 17);
        goto35.put("F", 18);
        tableGoto.put(35, goto35);

        // États 36-37 pour * et /
        Map<String, ActionEntry> action36 = new HashMap<>();
        action36.put("ID", new ActionEntry(Action.SHIFT, 19));
        action36.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action36.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(36, action36);

        Map<String, Integer> goto36 = new HashMap<>();
        goto36.put("F", 47);
        tableGoto.put(36, goto36);

        Map<String, ActionEntry> action37 = new HashMap<>();
        action37.put("ID", new ActionEntry(Action.SHIFT, 19));
        action37.put("NOMBRE", new ActionEntry(Action.SHIFT, 20));
        action37.put("(", new ActionEntry(Action.SHIFT, 21));
        tableAction.put(37, action37);

        Map<String, Integer> goto37 = new HashMap<>();
        goto37.put("F", 48);
        tableGoto.put(37, goto37);

        ajouterEtatsReductions();
    }

    private void ajouterEtatsReductions() {
        // État 38 - F -> ( E . )
        Map<String, ActionEntry> action38 = new HashMap<>();
        action38.put("+", new ActionEntry(Action.SHIFT, 33));
        action38.put("-", new ActionEntry(Action.SHIFT, 34));
        action38.put(")", new ActionEntry(Action.SHIFT, 49));
        tableAction.put(38, action38);

        // État 39 - tantque C faire
        Map<String, ActionEntry> action39 = new HashMap<>();
        action39.put("ID", new ActionEntry(Action.SHIFT, 8));
        action39.put("si", new ActionEntry(Action.SHIFT, 9));
        action39.put("tantque", new ActionEntry(Action.SHIFT, 10));
        action39.put("ecrire", new ActionEntry(Action.SHIFT, 11));
        action39.put("lire", new ActionEntry(Action.SHIFT, 12));
        action39.put("fintantque", new ActionEntry(Action.REDUCE, 3));
        tableAction.put(39, action39);

        Map<String, Integer> goto39 = new HashMap<>();
        goto39.put("L", 50);
        goto39.put("I", 6);
        tableGoto.put(39, goto39);

        // État 40 - I -> ecrire E ;
        Map<String, ActionEntry> action40 = new HashMap<>();
        action40.put("ID", new ActionEntry(Action.REDUCE, 8));
        action40.put("si", new ActionEntry(Action.REDUCE, 8));
        action40.put("tantque", new ActionEntry(Action.REDUCE, 8));
        action40.put("ecrire", new ActionEntry(Action.REDUCE, 8));
        action40.put("lire", new ActionEntry(Action.REDUCE, 8));
        action40.put("fin", new ActionEntry(Action.REDUCE, 8));
        action40.put("sinon", new ActionEntry(Action.REDUCE, 8));
        action40.put("finsi", new ActionEntry(Action.REDUCE, 8));
        action40.put("fintantque", new ActionEntry(Action.REDUCE, 8));
        tableAction.put(40, action40);

        // État 41 - I -> lire ID ;
        Map<String, ActionEntry> action41 = new HashMap<>();
        action41.put("ID", new ActionEntry(Action.REDUCE, 9));
        action41.put("si", new ActionEntry(Action.REDUCE, 9));
        action41.put("tantque", new ActionEntry(Action.REDUCE, 9));
        action41.put("ecrire", new ActionEntry(Action.REDUCE, 9));
        action41.put("lire", new ActionEntry(Action.REDUCE, 9));
        action41.put("fin", new ActionEntry(Action.REDUCE, 9));
        action41.put("sinon", new ActionEntry(Action.REDUCE, 9));
        action41.put("finsi", new ActionEntry(Action.REDUCE, 9));
        action41.put("fintantque", new ActionEntry(Action.REDUCE, 9));
        tableAction.put(41, action41);

        // État 42 - I -> ID := E ;
        Map<String, ActionEntry> action42 = new HashMap<>();
        action42.put("ID", new ActionEntry(Action.REDUCE, 4));
        action42.put("si", new ActionEntry(Action.REDUCE, 4));
        action42.put("tantque", new ActionEntry(Action.REDUCE, 4));
        action42.put("ecrire", new ActionEntry(Action.REDUCE, 4));
        action42.put("lire", new ActionEntry(Action.REDUCE, 4));
        action42.put("fin", new ActionEntry(Action.REDUCE, 4));
        action42.put("sinon", new ActionEntry(Action.REDUCE, 4));
        action42.put("finsi", new ActionEntry(Action.REDUCE, 4));
        action42.put("fintantque", new ActionEntry(Action.REDUCE, 4));
        tableAction.put(42, action42);

        // État 43 - si C alors L
        Map<String, ActionEntry> action43 = new HashMap<>();
        action43.put("finsi", new ActionEntry(Action.SHIFT, 51));
        action43.put("sinon", new ActionEntry(Action.SHIFT, 52));
        tableAction.put(43, action43);

        // États 44-45 - E -> E + T et E -> E - T
        Map<String, ActionEntry> action44 = new HashMap<>();
        action44.put("*", new ActionEntry(Action.SHIFT, 36));
        action44.put("/", new ActionEntry(Action.SHIFT, 37));
        action44.put("+", new ActionEntry(Action.REDUCE, 11));
        action44.put("-", new ActionEntry(Action.REDUCE, 11));
        action44.put("<", new ActionEntry(Action.REDUCE, 11));
        action44.put(">", new ActionEntry(Action.REDUCE, 11));
        action44.put("<=", new ActionEntry(Action.REDUCE, 11));
        action44.put(">=", new ActionEntry(Action.REDUCE, 11));
        action44.put("=", new ActionEntry(Action.REDUCE, 11));
        action44.put("<>", new ActionEntry(Action.REDUCE, 11));
        action44.put(";", new ActionEntry(Action.REDUCE, 11));
        action44.put(")", new ActionEntry(Action.REDUCE, 11));
        action44.put("alors", new ActionEntry(Action.REDUCE, 11));
        action44.put("faire", new ActionEntry(Action.REDUCE, 11));
        tableAction.put(44, action44);

        Map<String, ActionEntry> action45 = new HashMap<>();
        action45.put("*", new ActionEntry(Action.SHIFT, 36));
        action45.put("/", new ActionEntry(Action.SHIFT, 37));
        action45.put("+", new ActionEntry(Action.REDUCE, 12));
        action45.put("-", new ActionEntry(Action.REDUCE, 12));
        action45.put("<", new ActionEntry(Action.REDUCE, 12));
        action45.put(">", new ActionEntry(Action.REDUCE, 12));
        action45.put("<=", new ActionEntry(Action.REDUCE, 12));
        action45.put(">=", new ActionEntry(Action.REDUCE, 12));
        action45.put("=", new ActionEntry(Action.REDUCE, 12));
        action45.put("<>", new ActionEntry(Action.REDUCE, 12));
        action45.put(";", new ActionEntry(Action.REDUCE, 12));
        action45.put(")", new ActionEntry(Action.REDUCE, 12));
        action45.put("alors", new ActionEntry(Action.REDUCE, 12));
        action45.put("faire", new ActionEntry(Action.REDUCE, 12));
        tableAction.put(45, action45);

        // État 46 - C -> E R E
        Map<String, ActionEntry> action46 = new HashMap<>();
        action46.put("+", new ActionEntry(Action.SHIFT, 33));
        action46.put("-", new ActionEntry(Action.SHIFT, 34));
        action46.put("alors", new ActionEntry(Action.REDUCE, 10));
        action46.put("faire", new ActionEntry(Action.REDUCE, 10));
        tableAction.put(46, action46);

        // États 47-48 - T -> T * F et T -> T / F
        Map<String, ActionEntry> action47 = new HashMap<>();
        action47.put("*", new ActionEntry(Action.REDUCE, 14));
        action47.put("/", new ActionEntry(Action.REDUCE, 14));
        action47.put("+", new ActionEntry(Action.REDUCE, 14));
        action47.put("-", new ActionEntry(Action.REDUCE, 14));
        action47.put("<", new ActionEntry(Action.REDUCE, 14));
        action47.put(">", new ActionEntry(Action.REDUCE, 14));
        action47.put("<=", new ActionEntry(Action.REDUCE, 14));
        action47.put(">=", new ActionEntry(Action.REDUCE, 14));
        action47.put("=", new ActionEntry(Action.REDUCE, 14));
        action47.put("<>", new ActionEntry(Action.REDUCE, 14));
        action47.put(";", new ActionEntry(Action.REDUCE, 14));
        action47.put(")", new ActionEntry(Action.REDUCE, 14));
        action47.put("alors", new ActionEntry(Action.REDUCE, 14));
        action47.put("faire", new ActionEntry(Action.REDUCE, 14));
        tableAction.put(47, action47);

        Map<String, ActionEntry> action48 = new HashMap<>();
        action48.put("*", new ActionEntry(Action.REDUCE, 15));
        action48.put("/", new ActionEntry(Action.REDUCE, 15));
        action48.put("+", new ActionEntry(Action.REDUCE, 15));
        action48.put("-", new ActionEntry(Action.REDUCE, 15));
        action48.put("<", new ActionEntry(Action.REDUCE, 15));
        action48.put(">", new ActionEntry(Action.REDUCE, 15));
        action48.put("<=", new ActionEntry(Action.REDUCE, 15));
        action48.put(">=", new ActionEntry(Action.REDUCE, 15));
        action48.put("=", new ActionEntry(Action.REDUCE, 15));
        action48.put("<>", new ActionEntry(Action.REDUCE, 15));
        action48.put(";", new ActionEntry(Action.REDUCE, 15));
        action48.put(")", new ActionEntry(Action.REDUCE, 15));
        action48.put("alors", new ActionEntry(Action.REDUCE, 15));
        action48.put("faire", new ActionEntry(Action.REDUCE, 15));
        tableAction.put(48, action48);

        ajouterEtatsDerniers();
    }

    private void ajouterEtatsDerniers() {
        // État 49 - F -> ( E )
        Map<String, ActionEntry> action49 = new HashMap<>();
        action49.put("*", new ActionEntry(Action.REDUCE, 19));
        action49.put("/", new ActionEntry(Action.REDUCE, 19));
        action49.put("+", new ActionEntry(Action.REDUCE, 19));
        action49.put("-", new ActionEntry(Action.REDUCE, 19));
        action49.put("<", new ActionEntry(Action.REDUCE, 19));
        action49.put(">", new ActionEntry(Action.REDUCE, 19));
        action49.put("<=", new ActionEntry(Action.REDUCE, 19));
        action49.put(">=", new ActionEntry(Action.REDUCE, 19));
        action49.put("=", new ActionEntry(Action.REDUCE, 19));
        action49.put("<>", new ActionEntry(Action.REDUCE, 19));
        action49.put(";", new ActionEntry(Action.REDUCE, 19));
        action49.put(")", new ActionEntry(Action.REDUCE, 19));
        action49.put("alors", new ActionEntry(Action.REDUCE, 19));
        action49.put("faire", new ActionEntry(Action.REDUCE, 19));
        tableAction.put(49, action49);

        // État 50 - tantque C faire L
        Map<String, ActionEntry> action50 = new HashMap<>();
        action50.put("fintantque", new ActionEntry(Action.SHIFT, 53));
        tableAction.put(50, action50);

        // État 51 - si C alors L finsi
        Map<String, ActionEntry> action51 = new HashMap<>();
        action51.put(";", new ActionEntry(Action.SHIFT, 54));
        tableAction.put(51, action51);

        // État 52 - si C alors L sinon
        Map<String, ActionEntry> action52 = new HashMap<>();
        action52.put("ID", new ActionEntry(Action.SHIFT, 8));
        action52.put("si", new ActionEntry(Action.SHIFT, 9));
        action52.put("tantque", new ActionEntry(Action.SHIFT, 10));
        action52.put("ecrire", new ActionEntry(Action.SHIFT, 11));
        action52.put("lire", new ActionEntry(Action.SHIFT, 12));
        action52.put("finsi", new ActionEntry(Action.REDUCE, 3));
        tableAction.put(52, action52);

        Map<String, Integer> goto52 = new HashMap<>();
        goto52.put("L", 55);
        goto52.put("I", 6);
        tableGoto.put(52, goto52);

        // État 53 - tantque C faire L fintantque
        Map<String, ActionEntry> action53 = new HashMap<>();
        action53.put(";", new ActionEntry(Action.SHIFT, 56));
        tableAction.put(53, action53);

        // État 54 - I -> si C alors L finsi ;
        Map<String, ActionEntry> action54 = new HashMap<>();
        action54.put("ID", new ActionEntry(Action.REDUCE, 5));
        action54.put("si", new ActionEntry(Action.REDUCE, 5));
        action54.put("tantque", new ActionEntry(Action.REDUCE, 5));
        action54.put("ecrire", new ActionEntry(Action.REDUCE, 5));
        action54.put("lire", new ActionEntry(Action.REDUCE, 5));
        action54.put("fin", new ActionEntry(Action.REDUCE, 5));
        action54.put("sinon", new ActionEntry(Action.REDUCE, 5));
        action54.put("finsi", new ActionEntry(Action.REDUCE, 5));
        action54.put("fintantque", new ActionEntry(Action.REDUCE, 5));
        tableAction.put(54, action54);

        // État 55 - si C alors L sinon L
        Map<String, ActionEntry> action55 = new HashMap<>();
        action55.put("finsi", new ActionEntry(Action.SHIFT, 57));
        tableAction.put(55, action55);

        // État 56 - I -> tantque C faire L fintantque ;
        Map<String, ActionEntry> action56 = new HashMap<>();
        action56.put("ID", new ActionEntry(Action.REDUCE, 7));
        action56.put("si", new ActionEntry(Action.REDUCE, 7));
        action56.put("tantque", new ActionEntry(Action.REDUCE, 7));
        action56.put("ecrire", new ActionEntry(Action.REDUCE, 7));
        action56.put("lire", new ActionEntry(Action.REDUCE, 7));
        action56.put("fin", new ActionEntry(Action.REDUCE, 7));
        action56.put("sinon", new ActionEntry(Action.REDUCE, 7));
        action56.put("finsi", new ActionEntry(Action.REDUCE, 7));
        action56.put("fintantque", new ActionEntry(Action.REDUCE, 7));
        tableAction.put(56, action56);

        // État 57 - si C alors L sinon L finsi
        Map<String, ActionEntry> action57 = new HashMap<>();
        action57.put(";", new ActionEntry(Action.SHIFT, 58));
        tableAction.put(57, action57);

        // État 58 - I -> si C alors L sinon L finsi ;
        Map<String, ActionEntry> action58 = new HashMap<>();
        action58.put("ID", new ActionEntry(Action.REDUCE, 6));
        action58.put("si", new ActionEntry(Action.REDUCE, 6));
        action58.put("tantque", new ActionEntry(Action.REDUCE, 6));
        action58.put("ecrire", new ActionEntry(Action.REDUCE, 6));
        action58.put("lire", new ActionEntry(Action.REDUCE, 6));
        action58.put("fin", new ActionEntry(Action.REDUCE, 6));
        action58.put("sinon", new ActionEntry(Action.REDUCE, 6));
        action58.put("finsi", new ActionEntry(Action.REDUCE, 6));
        action58.put("fintantque", new ActionEntry(Action.REDUCE, 6));
        tableAction.put(58, action58);
    }

    public boolean analyser() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                        ANALYSE SLR - ÉTAPES DÉTAILLÉES                                        ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════════════════════════════════════════════╝\n");

        pile.push(0);
        pileSymboles.push("$");
        position = 0;

        int etape = 1;

        // Afficher l'en-tête du tableau
        afficherEnTeteTableau();

        while (true) {
            int etat = pile.peek();
            String symbole = obtenirSymbole();

            ActionEntry action = obtenirAction(etat, symbole);

            if (action == null || action.action == Action.ERROR) {
                afficherLigneTableau(etape, "ERREUR");
                System.out.println("╚════════╩══════════════════════════════════════════╩══════════════════════════════════════╩════════════════════════════════════════╝");
                System.err.println("\n❌ ERREUR: Aucune action définie pour l'état " + etat +
                        " et le symbole '" + symbole + "'");
                return false;
            }

            String actionStr = "";
            switch (action.action) {
                case SHIFT:
                    actionStr = "Décaler " + symbole + " et empiler état " + action.numero;
                    afficherLigneTableau(etape++, actionStr);
                    pile.push(action.numero);
                    pileSymboles.push(symbole);
                    position++;
                    break;

                case REDUCE:
                    Regle regle = regles.get(action.numero);
                    actionStr = "Réduire par " + regle.gauche + " → " + String.join(" ", regle.droite);
                    afficherLigneTableau(etape++, actionStr);

                    // Dépiler selon la longueur de la partie droite
                    int longueur = regle.droite.length;
                    if (!regle.droite[0].equals("ε")) {
                        for (int i = 0; i < longueur; i++) {
                            pile.pop();
                            pileSymboles.pop();
                        }
                    }

                    // Empiler le non-terminal de la partie gauche
                    int etatCourant = pile.peek();
                    Integer nouvelEtat = obtenirGoto(etatCourant, regle.gauche);

                    if (nouvelEtat == null) {
                        System.out.println("╚════════╩══════════════════════════════════════╩══════════════════════════════════════╩════════════════════════════════════════╝");
                        System.err.println("\n❌ ERREUR: Pas de transition GOTO pour état " +
                                etatCourant + " et symbole '" + regle.gauche + "'");
                        return false;
                    }

                    pile.push(nouvelEtat);
                    pileSymboles.push(regle.gauche);
                    break;

                case ACCEPT:
                    actionStr = "ACCEPTER";
                    afficherLigneTableau(etape, actionStr);
                    System.out.println("╚════════╩══════════════════════════════════════════╩══════════════════════════════════════╩════════════════════════════════════════╝");
                    System.out.println("\n✅ ACCEPTATION - Analyse syntaxique réussie!");
                    return true;

                default:
                    return false;
            }
        }
    }

    private void afficherEnTeteTableau() {
        System.out.println("╔════════╦══════════════════════════════════════════╦══════════════════════════════════════╦════════════════════════════════════════╗");
        System.out.println("║ Étape  ║                  Pile                    ║                Entrée                ║                 Action                 ║");
        System.out.println("╠════════╬══════════════════════════════════════════╬══════════════════════════════════════╬════════════════════════════════════════╣");
    }

    private void afficherLigneTableau(int etape, String action) {
        String pileStr = formatPileTableau();
        String entreeStr = formatEntreeTableau();
        System.out.printf("║ %6d ║ %-40s ║ %-36s ║ %-38s ║\n", etape, pileStr, entreeStr, action);
    }

    private void afficherSeparateurTableau() {
        System.out.println("╠════════╬══════════════════════════════════════════╬══════════════════════════════════════╬════════════════════════════════════════╣");
    }

    private String formatPileTableau() {
        StringBuilder sb = new StringBuilder();
        // Afficher les états et symboles intercalés
        Object[] etats = pile.toArray();
        Object[] symboles = pileSymboles.toArray();
        
        for (int i = 0; i < etats.length; i++) {
            if (i < symboles.length) {
                sb.append(symboles[i]).append(" ");
            }
            sb.append(etats[i]).append(" ");
        }
        
        String result = sb.toString().trim();
        if (result.length() > 40) {
            result = "..." + result.substring(result.length() - 37);
        }
        return result;
    }

    private String formatEntreeTableau() {
        StringBuilder sb = new StringBuilder();
        for (int i = position; i < tokens.size(); i++) {
            sb.append(categorieVersSymbole(tokens.get(i))).append(" ");
        }
        sb.append("$");
        
        String result = sb.toString().trim();
        if (result.length() > 36) {
            result = result.substring(0, 33) + "...";
        }
        return result;
    }

    private void afficherEtape(int numero, int etat, String symbole) {
        System.out.printf("┌─ Étape %3d ─────────────────────────────────────────────────────────────────┐\n", numero);
        System.out.println("│ Pile d'états: " + formatPile(pile));
        System.out.println("│ Pile symboles: " + formatPileSymboles(pileSymboles));
        System.out.println("│ Entrée: " + formatEntree());
        System.out.printf("│ État actuel: %d   Symbole courant: %s\n", etat, symbole);
        System.out.println("└──────────────────────────────────────────────────────────────────────────────┘");
    }

    private String formatPile(Stack<Integer> pile) {
        StringBuilder sb = new StringBuilder();
        for (Integer val : pile) {
            sb.append(val).append(" ");
        }
        return String.format("%-50s", sb.toString());
    }

    private String formatPileSymboles(Stack<String> pile) {
        StringBuilder sb = new StringBuilder();
        for (String val : pile) {
            sb.append(val).append(" ");
        }
        return String.format("%-50s", sb.toString());
    }

    private String formatEntree() {
        StringBuilder sb = new StringBuilder();
        for (int i = position; i < Math.min(position + 10, tokens.size()); i++) {
            sb.append(categorieVersSymbole(tokens.get(i))).append(" ");
        }
        if (position + 10 < tokens.size()) {
            sb.append("...");
        }
        return String.format("%-50s", sb.toString());
    }

    private String obtenirSymbole() {
        if (position >= tokens.size()) {
            return "$";
        }
        return categorieVersSymbole(tokens.get(position));
    }

    private String categorieVersSymbole(UniteLexicale token) {
        switch (token.getCategorie()) {
            case PROGRAMME:
                return "programme";
            case DEBUT:
                return "debut";
            case FIN:
                return "fin";
            case SI:
                return "si";
            case ALORS:
                return "alors";
            case SINON:
                return "sinon";
            case FINSI:
                return "finsi";
            case TANTQUE:
                return "tantque";
            case FAIRE:
                return "faire";
            case FINTANTQUE:
                return "fintantque";
            case LIRE:
                return "lire";
            case ECRIRE:
                return "ecrire";
            case ID:
                return "ID";
            case NOMBRE:
                return "NOMBRE";
            case AFFECT:
                return ":=";
            case PV:
                return ";";
            case PLUS:
                return "+";
            case MOINS:
                return "-";
            case MULT:
                return "*";
            case DIV:
                return "/";
            case PARG:
                return "(";
            case PARD:
                return ")";
            case INF:
                return "<";
            case SUP:
                return ">";
            case INFEGAL:
                return "<=";
            case SUPEGAL:
                return ">=";
            case EGAL:
                return "=";
            case DIFF:
                return "<>";
            case EOF:
                return "$";
            default:
                return token.getLexeme();
        }
    }

    private ActionEntry obtenirAction(int etat, String symbole) {
        Map<String, ActionEntry> actions = tableAction.get(etat);
        if (actions == null) {
            return new ActionEntry(Action.ERROR);
        }
        ActionEntry action = actions.get(symbole);
        return action != null ? action : new ActionEntry(Action.ERROR);
    }

    private Integer obtenirGoto(int etat, String nonTerminal) {
        Map<String, Integer> gotos = tableGoto.get(etat);
        if (gotos == null) {
            return null;
        }
        return gotos.get(nonTerminal);
    }

    public TableSymboles getTableSymboles() {
        return tableSymboles;
    }

    public GenerateurCode3Adresses getGenerateur() {
        return generateur;
    }

    public void afficherTablesSLR() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                  TABLES SLR GÉNÉRÉES                     ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");

        System.out.println("GRAMMAIRE:");
        for (int i = 0; i < regles.size(); i++) {
            System.out.printf("%2d. %s\n", i, regles.get(i));
        }

        System.out.println("\nNombre d'états: " + tableAction.size());
        System.out.println("Tables ACTION et GOTO construites avec succès.\n");

        // Afficher la table ACTION
        afficherTableAction();

        // Afficher la table GOTO
        afficherTableGoto();
    }

    private void afficherTableAction() {
        // Liste des terminaux à afficher
        String[] terminaux = { "debut", "fin", "ID", ":=", ";", "+", "-", "*", "/",
                "si", "alors", "sinon", "finsi", "faire", "lire", "<", ">", "<=", ">=", "=", "<>", "(", ")", "$" };

        int largeurCol = 6; // Largeur fixe pour chaque colonne

        // Calculer la largeur totale
        int largeurContenu = 6 + (terminaux.length * largeurCol); // 6 pour "État ║"

        System.out.println("\n╔" + "═".repeat(largeurContenu) + "╗");
        System.out.println("║" + centrer("TABLE ACTION", largeurContenu) + "║");
        System.out.println("╠═════╦" + "═".repeat(largeurContenu - 6) + "╣");
        System.out.println("║État ║" + centrer("Terminaux", largeurContenu - 6) + "║");
        System.out.println("╠═════╬" + "═".repeat(largeurContenu - 6) + "╣");

        // En-tête avec les terminaux
        System.out.print("║     ║");
        for (String term : terminaux) {
            System.out.printf("%-" + largeurCol + "s", term);
        }
        System.out.println("║");
        System.out.println("╠═════╬" + "─".repeat(largeurContenu - 6) + "╣");

        // Afficher les 20 premiers états
        for (int etat = 0; etat < Math.min(20, tableAction.size()); etat++) {
            System.out.printf("║ %3d ║", etat);

            Map<String, ActionEntry> actions = tableAction.get(etat);
            for (String term : terminaux) {
                ActionEntry action = (actions != null) ? actions.get(term) : null;
                if (action != null && action.action != Action.ERROR) {
                    System.out.printf("%-" + largeurCol + "s", action.toString());
                } else {
                    System.out.printf("%-" + largeurCol + "s", ".");
                }
            }
            System.out.println("║");
        }

        System.out.println("╚═════╩" + "═".repeat(largeurContenu - 6) + "╝");
        System.out.println("Note: s = shift, r = reduce, acc = accept, . = erreur");
        System.out.println("      (Affichage des 20 premiers états uniquement)\n");
    }

    private String centrer(String texte, int largeur) {
        if (texte.length() >= largeur)
            return texte.substring(0, largeur);
        int padding = (largeur - texte.length()) / 2;
        return " ".repeat(padding) + texte + " ".repeat(largeur - texte.length() - padding);
    }

    private void afficherTableGoto() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                       TABLE GOTO                          ║");
        System.out.println("╠═════╦════════════════════════════════════════════════════╣");
        System.out.println("║État ║  Non-Terminaux                                     ║");
        System.out.println("╠═════╬════════════════════════════════════════════════════╣");

        // Liste des non-terminaux
        String[] nonTerminaux = { "P", "L", "I", "C", "E", "T", "F", "R" };

        // En-tête
        System.out.print("║     ║");
        for (String nt : nonTerminaux) {
            System.out.printf("  %-2s ", nt);
        }
        System.out.println(" ║");
        System.out.println("╠═════╬════════════════════════════════════════════════════╣");

        // Afficher les 20 premiers états
        for (int etat = 0; etat < Math.min(20, tableGoto.size() + 10); etat++) {
            System.out.printf("║ %3d ║", etat);

            Map<String, Integer> gotos = tableGoto.get(etat);
            if (gotos != null) {
                for (String nt : nonTerminaux) {
                    Integer destination = gotos.get(nt);
                    if (destination != null) {
                        System.out.printf(" %3d ", destination);
                    } else {
                        System.out.print("  .  ");
                    }
                }
            } else {
                for (int i = 0; i < nonTerminaux.length; i++) {
                    System.out.print("  .  ");
                }
            }
            System.out.println(" ║");
        }

        System.out.println("╚═════╩════════════════════════════════════════════════════╝");
        System.out.println("Note: Les nombres indiquent l'état de destination");
        System.out.println("      . = pas de transition");
        System.out.println("      (Affichage des 20 premiers états uniquement)\n");
    }
}
