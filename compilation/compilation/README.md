# Compilateur MiniLang - Version 2.0 SLR

## Description
Compilateur complet pour le langage de programmation MiniLang, utilisant l'analyse syntaxique SLR (Simple LR) bottom-up. Le compilateur transforme le code source MiniLang en code intermédiaire à 3 adresses.

## Architecture du Compilateur

Le compilateur suit une architecture en couches avec deux phases principales :
1. **Analyse Lexicale** - Transformation du code source en tokens
2. **Analyse Syntaxique SLR** - Analyse de la structure et génération de code intermédiaire

---

## Classes du Projet

### 1. `Main.java`
**Rôle** : Point d'entrée du compilateur

**Responsabilités** :
- Gestion de l'exécution du compilateur
- Lecture du fichier source (ou utilisation d'un programme exemple)
- Orchestration des différentes phases de compilation
- Affichage des résultats et messages de statut

**Utilisation** :
```bash
java Main [fichier_source.minilang]
```
Si aucun fichier n'est spécifié, un programme exemple est compilé.

**Flux d'exécution** :
1. Chargement du code source
2. Phase 1 : Analyse lexicale via `Scanner`
3. Phase 2 : Analyse syntaxique via `ParserSLR`
4. Affichage de la table des symboles
5. Confirmation du succès ou échec de la compilation

---

### 2. `Scanner.java`
**Rôle** : Analyseur lexical (lexer/tokenizer)

**Responsabilités** :
- Parcourir le code source caractère par caractère
- Identifier et créer les unités lexicales (tokens)
- Gérer les mots-clés du langage MiniLang
- Reconnaître les identificateurs, nombres, opérateurs et symboles
- Gérer les erreurs lexicales et les commentaires

**Caractéristiques** :
- Détection automatique des mots-clés : `programme`, `debut`, `fin`, `si`, `alors`, `sinon`, `tantque`, `faire`, `lire`, `ecrire`, etc.
- Reconnaissance des opérateurs arithmétiques : `+`, `-`, `*`, `/`
- Reconnaissance des opérateurs relationnels : `<`, `>`, `<=`, `>=`, `=`, `<>`
- Suivi de la position (ligne et colonne) pour les messages d'erreur

**Sortie** :
Liste d'objets `UniteLexicale` représentant les tokens du programme.

---

### 3. `ParserSLR.java`
**Rôle** : Analyseur syntaxique SLR (Simple LR)

**Responsabilités** :
- Analyser la structure syntaxique du programme en utilisant l'algorithme SLR
- Vérifier que le code respecte la grammaire du langage MiniLang
- Construire la table des symboles pour les variables
- Générer le code intermédiaire à 3 adresses
- Gérer les erreurs syntaxiques avec messages détaillés

**Méthode d'analyse** :
- **Bottom-Up** (ascendante) : Construction de l'arbre syntaxique des feuilles vers la racine
- Utilisation de tables ACTION et GOTO pour le parsing
- Pile d'états et de symboles pour le suivi de l'analyse

**Grammaire supportée** :
```
Programme → programme ID debut ListeInstr fin
Instruction → Affectation | Condition | Boucle | Lire | Ecrire
Expression → Expression + Terme | Expression - Terme | Terme
Terme → Terme * Facteur | Terme / Facteur | Facteur
Facteur → ID | NOMBRE | ( Expression )
```

**Sortie** :
- Code intermédiaire à 3 adresses (via `GenerateurCode3Adresses`)
- Table des symboles remplie

---

### 4. `UniteLexicale.java`
**Rôle** : Représentation d'un token (unité lexicale)

**Responsabilités** :
- Stocker les informations d'un token reconnu par le scanner
- Fournir les accesseurs pour les différents attributs du token

**Attributs** :
- `categorie` : Type du token (mot-clé, identificateur, opérateur, etc.)
- `lexeme` : Valeur textuelle du token
- `ligne` : Numéro de ligne dans le code source
- `colonne` : Position dans la ligne

**Exemple** :
```
<ID, "x", L5:12>        // Variable 'x' à la ligne 5, colonne 12
<NOMBRE, "42", L7:8>    // Nombre '42' à la ligne 7, colonne 8
<PLUS, "+", L10:15>     // Opérateur '+' à la ligne 10, colonne 15
```

---

### 5. `Categorie.java`
**Rôle** : Énumération des catégories de tokens

**Responsabilités** :
- Définir tous les types de tokens possibles du langage MiniLang
- Servir de classification pour les unités lexicales

**Catégories définies** :
- **Mots-clés** : `PROGRAMME`, `DEBUT`, `FIN`, `SI`, `ALORS`, `SINON`, `FINSI`, `TANTQUE`, `FAIRE`, `FINTANTQUE`, `LIRE`, `ECRIRE`, `ET`, `OU`, `NON`
- **Identificateurs et littéraux** : `ID`, `NOMBRE`
- **Opérateurs arithmétiques** : `PLUS`, `MOINS`, `MULT`, `DIV`
- **Opérateurs relationnels** : `INF`, `SUP`, `INFEGAL`, `SUPEGAL`, `EGAL`, `DIFF`
- **Opérateur d'affectation** : `AFFECT` (`:=`)
- **Séparateurs** : `PV` (`;`), `PARG` (`(`), `PARD` (`)`), `VIRG` (`,`)
- **Spécial** : `EOF` (fin de fichier)

---

### 6. `TableSymboles.java`
**Rôle** : Gestion de la table des symboles

**Responsabilités** :
- Stocker les informations sur toutes les variables du programme
- Gérer l'ajout, la recherche et la modification des symboles
- Attribuer des adresses mémoire aux variables
- Fournir l'affichage formaté de la table

**Classe interne `Symbole`** :
- `nom` : Nom de la variable
- `type` : Type de données (actuellement tous les types sont des entiers)
- `adresse` : Adresse mémoire allouée
- `valeur` : Valeur de la variable (pour l'exécution)

**Méthodes principales** :
- `ajouter(String nom)` : Ajoute un nouveau symbole
- `existe(String nom)` : Vérifie si un symbole existe
- `getSymbole(String nom)` : Récupère un symbole
- `afficher()` : Affiche la table formatée

**Exemple de sortie** :
```
═══════════════════════════════════════
           TABLE DES SYMBOLES          
═══════════════════════════════════════
Nom        Type       Adresse   
-----------------------------------
n          int        0         
fact       int        4         
i          int        8         
```

---

### 7. `GenerateurCode3Adresses.java`
**Rôle** : Générateur de code intermédiaire

**Responsabilités** :
- Générer le code intermédiaire à 3 adresses pendant l'analyse syntaxique
- Créer des variables temporaires pour les expressions complexes
- Générer des étiquettes pour les structures de contrôle
- Maintenir la liste des instructions générées

**Format du code à 3 adresses** :
```
x := y op z        // Affectation binaire
x := y             // Copie
x := op y          // Opération unaire
L:                 // Étiquette
aller_a L          // Saut inconditionnel
si x oprel y aller_a L  // Saut conditionnel
lire x             // Lecture
ecrire x           // Écriture
```

**Méthodes principales** :
- `nouvTemp()` : Génère un nouveau nom de variable temporaire (`t1`, `t2`, ...)
- `nouvEtiquette()` : Génère une nouvelle étiquette (`L1`, `L2`, ...)
- `genAffectation()` : Génère une instruction d'affectation
- `genCopie()` : Génère une instruction de copie
- `genSaut()` : Génère un saut inconditionnel
- `genSautSiFaux()` : Génère un saut conditionnel

**Exemple de génération** :
Code source :
```
x := a + b * c;
```
Code à 3 adresses :
```
1. t1 := b * c
2. t2 := a + t1
3. x := t2
```

---

### 8. `Instruction3Adresses.java`
**Rôle** : Représentation d'une instruction de code intermédiaire

**Responsabilités** :
- Modéliser une instruction du code à 3 adresses
- Fournir des constructeurs statiques pour chaque type d'instruction
- Permettre l'affichage formaté des instructions

**Types d'instructions** (énumération `TypeInstruction`) :
- `AFFECTATION` : `x := y op z`
- `COPIE` : `x := y`
- `UNAIRE` : `x := op y`
- `ETIQUETTE` : `L:`
- `SAUT` : `aller_a L`
- `SAUT_COND` : `si x oprel y aller_a L`
- `SAUT_SI_FAUX` : `si x = 0 aller_a L`
- `LIRE` : `lire x`
- `ECRIRE` : `ecrire x`
- `NOP` : pas d'opération

**Attributs** :
- `type` : Type de l'instruction
- `resultat` : Variable résultat
- `operande1` : Premier opérande
- `operateur` : Opérateur (`+`, `-`, `*`, `/`, etc.)
- `operande2` : Second opérande
- `etiquette` : Étiquette pour les sauts
- `numero` : Numéro séquentiel de l'instruction

**Méthodes factory** :
- `affectation()` : Crée une instruction d'affectation
- `copie()` : Crée une instruction de copie
- `unaire()` : Crée une instruction unaire
- `etiquette()` : Crée une étiquette
- `saut()` : Crée un saut inconditionnel
- `sautSiFaux()` : Crée un saut conditionnel
- `lire()` : Crée une instruction de lecture
- `ecrire()` : Crée une instruction d'écriture

---

## Grammaire du Langage MiniLang

### Mots-clés
`programme`, `debut`, `fin`, `si`, `alors`, `sinon`, `finsi`, `tantque`, `faire`, `fintantque`, `lire`, `ecrire`, `et`, `ou`, `non`

### Structure d'un programme
```
programme NomProgramme
debut
    // Instructions
fin
```

### Instructions supportées

#### 1. Affectation
```
variable := expression;
```

#### 2. Condition simple
```
si condition alors
    // instructions
finsi;
```

#### 3. Condition avec alternative
```
si condition alors
    // instructions si vrai
sinon
    // instructions si faux
finsi;
```

#### 4. Boucle tantque
```
tantque condition faire
    // instructions à répéter
fintantque;
```

#### 5. Lecture
```
lire variable;
```

#### 6. Écriture
```
ecrire expression;
```

### Expressions
- Opérateurs arithmétiques : `+`, `-`, `*`, `/`
- Opérateurs de comparaison : `<`, `>`, `<=`, `>=`, `=`, `<>`
- Opérateurs logiques : `et`, `ou`, `non`
- Parenthèses pour la priorité : `(`, `)`

---

## Exemple de Programme MiniLang

```minilang
programme CalculFactorielle
debut
    // Calcul de la factorielle de 5
    n := 5;
    fact := 1;
    i := 1;
    
    // Boucle tantque
    tantque i <= n faire
        fact := fact * i;
        i := i + 1;
    fintantque;
    
    // Afficher le résultat
    ecrire fact;
    
    // Test conditionnel
    si fact > 100 alors
        resultat := 1;
    sinon
        resultat := 0;
    finsi;
    
    ecrire resultat;
fin
```

---

## Fichiers de Test

Le projet inclut plusieurs fichiers de test (`.minilang`) pour vérifier différentes fonctionnalités :

- `test_simple.minilang` : Test basique
- `test1_affectation.minilang` : Test des affectations
- `test2_expressions.minilang` : Test des expressions arithmétiques
- `test3_si_simple.minilang` : Test de la structure `si` simple
- `test4_si_sinon.minilang` : Test de la structure `si-sinon`
- `test5_tantque.minilang` : Test de la boucle `tantque`
- `test6_parentheses.minilang` : Test de la priorité des opérateurs avec parenthèses
- `test7_comparaisons.minilang` : Test des opérateurs de comparaison
- `test8_complet.minilang` : Test complet avec toutes les fonctionnalités
- `test9_lire.minilang` : Test de l'instruction `lire`
- `exemple.minilang`, `exemple2.minilang`, `exemple_simple.minilang` : Exemples variés

---

## Compilation et Exécution

### Compilation du compilateur
```bash
javac *.java
```

### Exécution avec un fichier source
```bash
java Main test8_complet.minilang
```

### Exécution avec le programme exemple intégré
```bash
java Main
```

---

## Sortie du Compilateur

Le compilateur affiche :
1. **Code source** - Le programme à compiler
2. **Tokens générés** - Liste des unités lexicales identifiées
3. **Étapes de l'analyse SLR** - Détails de l'analyse syntaxique (pile, actions, transitions)
4. **Table des symboles** - Variables déclarées avec leurs adresses
5. **Code à 3 adresses** - Code intermédiaire généré
6. **Statut de compilation** - Succès ou échec avec messages d'erreur

---

## Phases du Compilateur

### Phase 1 : Analyse Lexicale
- **Entrée** : Code source MiniLang (texte)
- **Traitement** : `Scanner.analyser()`
- **Sortie** : Liste de `UniteLexicale` (tokens)

### Phase 2 : Analyse Syntaxique SLR
- **Entrée** : Liste de tokens
- **Traitement** : `ParserSLR.analyser()`
- **Sortie** : 
  - Table des symboles (`TableSymboles`)
  - Code à 3 adresses (`List<Instruction3Adresses>`)

---

## Technologies Utilisées

- **Langage** : Java
- **Méthode d'analyse** : SLR (Simple LR) - Analyse bottom-up
- **Code intermédiaire** : Format à 3 adresses
- **Structures de données** : Piles, tables de hachage, listes

---

## Auteur
Compilateur MiniLang - Version 2.0 SLR

## Licence
Projet éducatif
