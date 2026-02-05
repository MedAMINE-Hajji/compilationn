import java.util.*;

/**
 * Analyseur syntaxique SLR (Simple LR) avec table statique
 * 
 * Grammaire du langage MiniLang:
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

    // Règles de la grammaire
    private String[] regles = {
            "P' -> P", // 0
            "P -> programme ID debut L fin", // 1
            "L -> I L", // 2
            "L -> ε", // 3
            "I -> ID := E ;", // 4
            "I -> si C alors L finsi ;", // 5
            "I -> si C alors L sinon L finsi ;", // 6
            "I -> tantque C faire L fintantque ;", // 7
            "I -> ecrire E ;", // 8
            "I -> lire ID ;", // 9
            "C -> E R E", // 10
            "E -> E + T", // 11
            "E -> E - T", // 12
            "E -> T", // 13
            "T -> T * F", // 14
            "T -> T / F", // 15
            "T -> F", // 16
            "F -> ID", // 17
            "F -> NOMBRE", // 18
            "F -> ( E )" // 19
    };

    // Table SLR statique : [état][symbole] -> action
    // Format : s# = shift vers état #, r# = reduce par règle #, acc = accepter, err
    // = erreur
    private String[][] tableSLR = {
            // État, programme, debut, fin, si, alors, sinon, finsi, tantque, faire,
            // fintantque, lire, ecrire, ID, :=, ;, (, ), +, -, *, /, <, >, <=, >=, =, <>,
            // NOMBRE, $, P, L, I, C, E, T, F, R
            { "0", "s2", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "1", "err", "err", "err", "err", "err", "err", "err" },
            { "1", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "acc", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "2", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s3", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "3", "err", "s4", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "4", "err", "err", "r3", "s9", "err", "r3", "r3", "s10", "err", "r3", "s12", "s11", "s8", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "5", "6", "err", "err", "err", "err", "err" },
            { "5", "err", "err", "s7", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "6", "err", "err", "r3", "s9", "err", "r3", "r3", "s10", "err", "r3", "s12", "s11", "s8", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "13", "6", "err", "err", "err", "err", "err" },
            { "7", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "r1", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "8", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s14",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "9", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "15", "16", "17", "18", "err" },
            { "10", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "22", "16", "17", "18", "err" },
            { "11", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "23", "17", "18", "err" },
            { "12", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s24", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "13", "err", "err", "r2", "err", "err", "r2", "r2", "err", "err", "r2", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err" },
            { "14", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "25", "17", "18", "err" },
            { "15", "err", "err", "err", "err", "s26", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "16", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "s33", "s34", "err", "err", "s27", "s28", "s29", "s30", "s31", "s32", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "35" },
            { "17", "err", "err", "err", "err", "r13", "err", "err", "err", "r13", "err", "err", "err", "err", "err",
                    "r13", "err", "r13", "r13", "r13", "s36", "s37", "r13", "r13", "r13", "r13", "r13", "r13", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "18", "err", "err", "err", "err", "r16", "err", "err", "err", "r16", "err", "err", "err", "err", "err",
                    "r16", "err", "r16", "r16", "r16", "r16", "r16", "r16", "r16", "r16", "r16", "r16", "r16", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "19", "err", "err", "err", "err", "r17", "err", "err", "err", "r17", "err", "err", "err", "err", "err",
                    "r17", "err", "r17", "r17", "r17", "r17", "r17", "r17", "r17", "r17", "r17", "r17", "r17", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "20", "err", "err", "err", "err", "r18", "err", "err", "err", "r18", "err", "err", "err", "err", "err",
                    "r18", "err", "r18", "r18", "r18", "r18", "r18", "r18", "r18", "r18", "r18", "r18", "r18", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "38", "17", "18", "err" },
            { "22", "err", "err", "err", "err", "err", "err", "err", "err", "s39", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "23", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "s40", "err", "err", "s33", "s34", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "24", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "s41", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "25", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "s42", "err", "err", "s33", "s34", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "26", "err", "err", "r3", "s9", "err", "r3", "r3", "s10", "err", "r3", "s12", "s11", "s8", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "43", "6", "err", "err", "err", "err", "err" },
            { "27", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "44", "17", "18", "err" },
            { "28", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "44", "17", "18", "err" },
            { "29", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "44", "17", "18", "err" },
            { "30", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "44", "17", "18", "err" },
            { "31", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "44", "17", "18", "err" },
            { "32", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "44", "17", "18", "err" },
            { "33", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "err", "45", "18", "err" },
            { "34", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "err", "46", "18", "err" },
            { "35", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "44", "17", "18", "err" },
            { "36", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "err", "err", "47", "err" },
            { "37", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s19", "err",
                    "err", "s21", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s20",
                    "err", "err", "err", "err", "err", "err", "err", "48", "err" },
            { "38", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "s49", "err", "s33", "s34", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "39", "err", "err", "r3", "s9", "err", "r3", "r3", "s10", "err", "r3", "s12", "s11", "s8", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "50", "6", "err", "err", "err", "err", "err" },
            { "40", "err", "err", "r8", "r8", "err", "r8", "r8", "r8", "err", "r8", "r8", "r8", "r8", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err" },
            { "41", "err", "err", "r9", "r9", "err", "r9", "r9", "r9", "err", "r9", "r9", "r9", "r9", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err" },
            { "42", "err", "err", "r4", "r4", "err", "r4", "r4", "r4", "err", "r4", "r4", "r4", "r4", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err" },
            { "43", "err", "err", "err", "err", "err", "s52", "s51", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "44", "err", "err", "err", "err", "r10", "err", "err", "err", "r10", "err", "err", "err", "err", "err",
                    "err", "err", "err", "s33", "s34", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "45", "err", "err", "err", "err", "r11", "err", "err", "err", "r11", "err", "err", "err", "err", "err",
                    "r11", "err", "r11", "r11", "r11", "s36", "s37", "r11", "r11", "r11", "r11", "r11", "r11", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "46", "err", "err", "err", "err", "r12", "err", "err", "err", "r12", "err", "err", "err", "err", "err",
                    "r12", "err", "r12", "r12", "r12", "s36", "s37", "r12", "r12", "r12", "r12", "r12", "r12", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "47", "err", "err", "err", "err", "r14", "err", "err", "err", "r14", "err", "err", "err", "err", "err",
                    "r14", "err", "r14", "r14", "r14", "r14", "r14", "r14", "r14", "r14", "r14", "r14", "r14", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "48", "err", "err", "err", "err", "r15", "err", "err", "err", "r15", "err", "err", "err", "err", "err",
                    "r15", "err", "r15", "r15", "r15", "r15", "r15", "r15", "r15", "r15", "r15", "r15", "r15", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "49", "err", "err", "err", "err", "r19", "err", "err", "err", "r19", "err", "err", "err", "err", "err",
                    "r19", "err", "r19", "r19", "r19", "r19", "r19", "r19", "r19", "r19", "r19", "r19", "r19", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "50", "err", "err", "err", "err", "err", "err", "err", "err", "err", "s53", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "51", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "s54", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "52", "err", "err", "r3", "s9", "err", "r3", "r3", "s10", "err", "r3", "s12", "s11", "s8", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "55", "6", "err", "err", "err", "err", "err" },
            { "53", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "s56", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "54", "err", "err", "r5", "r5", "err", "r5", "r5", "r5", "err", "r5", "r5", "r5", "r5", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err" },
            { "55", "err", "err", "err", "err", "err", "err", "s57", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "56", "err", "err", "r7", "r7", "err", "r7", "r7", "r7", "err", "r7", "r7", "r7", "r7", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err" },
            { "57", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "s58", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err" },
            { "58", "err", "err", "r6", "r6", "err", "r6", "r6", "r6", "err", "r6", "r6", "r6", "r6", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err", "err",
                    "err", "err", "err", "err", "err", "err", "err", "err" }
    };

    private List<UniteLexicale> tokens;
    private int position;
    private Stack<String> pileEtats;
    private Stack<String> pileSymboles;
    private TableSymboles tableSymboles;

    public ParserSLR(List<UniteLexicale> tokens) {
        this.tokens = tokens;
        this.position = 0;
        this.pileEtats = new Stack<>();
        this.pileSymboles = new Stack<>();
        this.tableSymboles = new TableSymboles();
    }

    /**
     * Obtient l'action depuis la table SLR statique
     */
    private String getAction(String etat, String symbole) {
        // Mapping des symboles aux colonnes de la table
        Map<String, Integer> colonnes = new HashMap<>();
        colonnes.put("programme", 1);
        colonnes.put("debut", 2);
        colonnes.put("fin", 3);
        colonnes.put("si", 4);
        colonnes.put("alors", 5);
        colonnes.put("sinon", 6);
        colonnes.put("finsi", 7);
        colonnes.put("tantque", 8);
        colonnes.put("faire", 9);
        colonnes.put("fintantque", 10);
        colonnes.put("lire", 11);
        colonnes.put("ecrire", 12);
        colonnes.put("ID", 13);
        colonnes.put(":=", 14);
        colonnes.put(";", 15);
        colonnes.put("(", 16);
        colonnes.put(")", 17);
        colonnes.put("+", 18);
        colonnes.put("-", 19);
        colonnes.put("*", 20);
        colonnes.put("/", 21);
        colonnes.put("<", 22);
        colonnes.put(">", 23);
        colonnes.put("<=", 24);
        colonnes.put(">=", 25);
        colonnes.put("=", 26);
        colonnes.put("<>", 27);
        colonnes.put("NOMBRE", 28);
        colonnes.put("$", 29);
        colonnes.put("P", 30);
        colonnes.put("L", 31);
        colonnes.put("I", 32);
        colonnes.put("C", 33);
        colonnes.put("E", 34);
        colonnes.put("T", 35);
        colonnes.put("F", 36);
        colonnes.put("R", 37);

        try {
            int ligne = Integer.parseInt(etat);
            Integer col = colonnes.get(symbole);

            if (col != null && ligne < tableSLR.length) {
                return tableSLR[ligne][col];
            }
        } catch (NumberFormatException e) {
            return "err";
        }

        return "err";
    }

    /**
     * Convertit un token en symbole de la grammaire
     */
    private String tokenToSymbol(UniteLexicale token) {
        Categorie cat = token.getCategorie();

        switch (cat) {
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
            case PARG:
                return "(";
            case PARD:
                return ")";
            case PLUS:
                return "+";
            case MOINS:
                return "-";
            case MULT:
                return "*";
            case DIV:
                return "/";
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
                return "err";
        }
    }

    /**
     * Lance l'analyse SLR avec affichage détaillé
     */
    public boolean analyser() {
        pileEtats.push("0");
        pileSymboles.push("$");

        System.out.println(
                "\n╔════════════════════════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println(
                "║                                        ANALYSE SLR - ÉTAPES DÉTAILLÉES                                     ║");
        System.out.println(
                "╚════════════════════════════════════════════════════════════════════════════════════════════════════════════╝");
        System.out.println(
                "╔════════╦══════════════════════════════════════════╦══════════════════════════════════════╦═══════════════════════════════════════╗");
        System.out.println(
                "║ Étape  ║                  Pile                    ║                Entrée                ║                Action                 ║");
        System.out.println(
                "╠════════╬══════════════════════════════════════════╬══════════════════════════════════════╬═══════════════════════════════════════╣");

        int etape = 1;

        while (true) {
            // Afficher l'état actuel
            afficherEtape(etape);

            String etatActuel = pileEtats.peek();
            UniteLexicale tokenActuel = tokens.get(position);
            String symboleEntree = tokenToSymbol(tokenActuel);

            String action = getAction(etatActuel, symboleEntree);

            if (action.equals("err")) {
                System.out.println("\n❌ ERREUR SYNTAXIQUE à la ligne " + tokenActuel.getLigne() +
                        " : symbole inattendu '" + tokenActuel.getLexeme() + "'");
                return false;
            }

            if (action.equals("acc")) {
                System.out.println(
                        "╚════════╩══════════════════════════════════════════╩══════════════════════════════════════╩═══════════════════════════════════════╝");
                System.out.println("\n✅ ACCEPTATION - Analyse syntaxique réussie!");
                return true;
            }

            if (action.startsWith("s")) {
                // Shift
                int nouvelEtat = Integer.parseInt(action.substring(1));
                pileEtats.push(String.valueOf(nouvelEtat));
                pileSymboles.push(symboleEntree);

                // Ajouter l'identifiant à la table des symboles
                if (symboleEntree.equals("ID")) {
                    tableSymboles.ajouter(tokenActuel.getLexeme(), "entier");
                }

                position++;

            } else if (action.startsWith("r")) {
                // Reduce
                int numRegle = Integer.parseInt(action.substring(1));
                appliquerReduction(numRegle);
            }

            etape++;
        }
    }

    /**
     * Applique une réduction selon la règle spécifiée
     */
    private void appliquerReduction(int numRegle) {
        String regle = regles[numRegle];
        String[] parties = regle.split(" -> ");
        String gauche = parties[0];
        String droite = parties[1];

        // Cas spécial pour epsilon
        if (!droite.equals("ε")) {
            String[] symboles = droite.split(" ");

            // Dépiler les symboles
            for (int i = 0; i < symboles.length; i++) {
                pileSymboles.pop();
                pileEtats.pop();
            }
        }

        // Empiler le non-terminal gauche
        pileSymboles.push(gauche);

        // Utiliser GOTO pour trouver le nouvel état
        String etatSommet = pileEtats.peek();
        String nouvelEtat = getAction(etatSommet, gauche);
        pileEtats.push(nouvelEtat);
    }

    /**
     * Affiche une étape de l'analyse
     */
    private void afficherEtape(int etape) {
        StringBuilder pileStr = new StringBuilder("$ ");
        for (int i = 0; i < pileEtats.size(); i++) {
            if (i > 0) {
                pileStr.append(pileSymboles.get(i)).append(" ").append(pileEtats.get(i)).append(" ");
            }
        }

        StringBuilder entreeStr = new StringBuilder();
        for (int i = position; i < tokens.size(); i++) {
            entreeStr.append(tokenToSymbol(tokens.get(i))).append(" ");
        }

        String etatActuel = pileEtats.peek();
        UniteLexicale tokenActuel = tokens.get(position);
        String symboleEntree = tokenToSymbol(tokenActuel);
        String action = getAction(etatActuel, symboleEntree);

        String actionStr = "";
        if (action.startsWith("s")) {
            actionStr = "Décaler " + symboleEntree + " et empiler état " + action.substring(1);
        } else if (action.startsWith("r")) {
            actionStr = "Réduire par " + regles[Integer.parseInt(action.substring(1))];
        } else if (action.equals("acc")) {
            actionStr = "ACCEPTER";
        }

        System.out.printf("║ %6d ║ %-70s ║ %-60s ║ %-40s ║%n",
                etape,
                truncate(pileStr.toString(), 70),
                truncate(entreeStr.toString(), 60),
                truncate(actionStr, 40));
    }

    /**
     * Tronque une chaîne à la longueur spécifiée
     */
    private String truncate(String str, int length) {
        if (str.length() <= length) {
            return str;
        }
        return str.substring(0, length - 3) + "...";
    }

    public TableSymboles getTableSymboles() {
        return tableSymboles;
    }
}
