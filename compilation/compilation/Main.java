import java.io.*;
import java.util.*;

/**
 * Programme principal du compilateur MiniLang
 * 
 * Usage: java Main [fichier_source]
 * Si aucun fichier n'est spécifié, un programme exemple est utilisé
 */
public class Main {

	public static void main(String[] args) {
		System.out.println("╔══════════════════════════════════════════════════════════╗");
		System.out.println("║           COMPILATEUR MINILANG - Version 2.0 SLR         ║");
		System.out.println("║                                                          ║");
		System.out.println("║  Méthode: Analyseur SLR (Simple LR) Bottom-Up            ║");
		System.out.println("║  Phases: Analyse Lexicale -> Analyse Syntaxique SLR      ║");
		System.out.println("╚══════════════════════════════════════════════════════════╝");

		String codeSource;

		if (args.length > 0) {
			// Lire depuis un fichier
			try {
				codeSource = lireFichier(args[0]);
				System.out.println("\nCompilation du fichier: " + args[0]);
			} catch (IOException e) {
				System.err.println("Erreur de lecture du fichier: " + e.getMessage());
				return;
			}
		} else {
			// Utiliser un programme exemple
			codeSource = getProgrammeExemple();
			System.out.println("\nUtilisation du programme exemple intégré.");
		}

		// Afficher le code source
		System.out.println("\n╔══════════════════════════════════════════════════════════╗");
		System.out.println("║                    CODE SOURCE                            ║");
		System.out.println("╠══════════════════════════════════════════════════════════╣");
		for (String ligne : codeSource.split("\n")) {
			System.out.println("║ " + String.format("%-56s", ligne) + " ║");
		}
		System.out.println("╚══════════════════════════════════════════════════════════╝");

		// Phase 1: Analyse Lexicale
		System.out.println("\n══════════════ PHASE 1: ANALYSE LEXICALE ══════════════════");
		Scanner scanner = new Scanner(codeSource);
		List<UniteLexicale> tokens = scanner.analyser();

		System.out.println("\nTokens générés:");
		for (UniteLexicale token : tokens) {
			System.out.println("  " + token);
		}

		// Phase 2: Analyse Syntaxique SLR
		System.out.println("\n══════════════ PHASE 2: ANALYSE SLR ════════════════════════");

		// Recréer le scanner pour le parser
		Scanner scanner2 = new Scanner(codeSource);
		List<UniteLexicale> tokens2 = scanner2.analyser();

		ParserSLR parser = new ParserSLR(tokens2);

		// Lancer l'analyse avec affichage des étapes
		boolean succes = parser.analyser();

		if (!succes) {
			System.out.println("\n❌ Compilation échouée!");
			return;
		}

		// Afficher la table des symboles
		parser.getTableSymboles().afficher();

		System.out.println("\n╔══════════════════════════════════════════════════════════╗");
		System.out.println("║              COMPILATION TERMINEE AVEC SUCCES             ║");
		System.out.println("╚══════════════════════════════════════════════════════════╝");
	}

	private static String lireFichier(String nomFichier) throws IOException {
		StringBuilder sb = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(new FileReader(nomFichier))) {
			String ligne;
			while ((ligne = reader.readLine()) != null) {
				sb.append(ligne).append("\n");
			}
		}
		return sb.toString();
	}

	/**
	 * Programme exemple démontrant les fonctionnalités du langage MiniLang
	 */
	private static String getProgrammeExemple() {
		return "programme CalculFactorielle\n" +
				"debut\n" +
				"    // Calcul de la factorielle de n\n" +
				"    n := 5;\n" +
				"    fact := 1;\n" +
				"    i := 1;\n" +
				"    \n" +
				"    // Boucle tantque\n" +
				"    tantque i <= n faire\n" +
				"        fact := fact * i;\n" +
				"        i := i + 1;\n" +
				"    fintantque;\n" +
				"    \n" +
				"    // Afficher le résultat\n" +
				"    ecrire fact;\n" +
				"    \n" +
				"    // Test conditionnel\n" +
				"    si fact > 100 alors\n" +
				"        resultat := 1;\n" +
				"    sinon\n" +
				"        resultat := 0;\n" +
				"    finsi;\n" +
				"    \n" +
				"    ecrire resultat;\n" +
				"fin\n";
	}
}
