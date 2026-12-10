# Declaració d'Ús d'Intel·ligència Artificial Generativa

Aquest document recull de manera breu les intervencions d'eines d'IA generativa en el desenvolupament del compilador, tal com requereix l'enunciat de l'assignatura Compiladors (21780, curs 2026-2027).

---

## Sessió 1: Verificació de l'entorn, revisió del projecte i Pas 2.5
- **Data:** 15/11/2026
- **Tasca realitzada:**
  - Detecció del sistema operatiu (Windows) i comprovació de l'entorn (JDK i Maven).
  - Configuració de l'entorn de treball: resolució de concurrència de versions de Java prioritzant Temurin JDK 25 LTS, instal·lació d'Apache Maven 3.9.9 i creació de `.gitignore`.
  - Verificació i acarament de la llista de 54 terminals i tipus associats de `Parser.cup` respecte a la taula de tokens del document de disseny.
  - Execució i validació completa del Pas 2.5 (`mvn generate-sources`) per comprovar la generació de codi amb CUP i JFlex.
- **Abast de la intervenció de la IA:**
  - Suport en el diagnòstic i configuració d'eines externes (Maven, Java, gitignore).
  - Validació de concordança 1:1 dels tokens de la gramàtica amb l'especificació lèxica.
  - Diagnòstic de la necessitat de declarar `package compilador;` a `Parser.cup` per al funcionament de `cup-maven-plugin`.
  - Diagnòstic de l'estructura mínima requerida per JFlex a la secció de regles de `Lexer.flex`.
  - Verificació satisfactòria de la generació de fonts amb `BUILD SUCCESS` (CUP s'executa primer i genera `sym.java` i `parser.java`; tot seguit JFlex genera `Lexer.java`).

---

## Sessió 2: Gestor d'errors del compilador (Pas 3.1)
- **Data:** 15/11/2026
- **Tasca realitzada:**
  - Creació de les classes de suport per a la gestió centralitzada d'errors del compilador: `TipusError.java`, `ErrorCompilacio.java` i `GestorErrors.java` a `src/main/java/compilador/`.
- **Abast de la intervenció de la IA:**
  - Estructuració del model d'errors segons l'enunciat (línia, columna, tipus d'error i missatge explicatiu) i suport a l'exportació en fitxer UTF-8. No interromp l'anàlisi per continuar la detecció.

---

## Sessió 3: Implementació guiada del Lexer i classe principal (Passos 3.2 i 3.3)
- **Data:** 17/11/2026
- **Tasca realitzada:**
  - Anàlisi dels exemples docents (`lexic1.l`, `prova.flex`, `lexic2.l` i `calculadora.v1.0.zip`).
  - Desenvolupament incremental i guiat de l'especificació lèxica `src/main/jflex/Lexer.flex` (subpassos 3.2.1 a 3.2.7): directrius `%cup`, `%unicode`, `%line`, `%column`, estats exclusius `%xstate` (`CADENA`, `CARACTER`), les 22 paraules reservades abans d'identificadors, els 28 operadors/delimitadors, control de desbordament d'enters (`INT_LIT` > 2147483647), decodificació de seqüències d'escapament i regla de caràcters il·legals.
  - Guia en la creació de la classe principal executora `Compilador.java` (Pas 3.3) per rebre el fitxer d'entrada per argument, processar-lo en UTF-8 i generar els fitxers de sortida de tókens (`.tokens.txt`) i d'errors (`.errors.txt`).
  - Preparació dels casos de prova per al Pas 3.4 (correcte amb `Example.txt` i tipificació d'errors a `ExampleErrors.txt`).
- **Abast de la intervenció de la IA:**
  - Suport consultiu i explicatiu: resolució de dubtes teòrics (ús de `yybegin()`, estats exclusius i gestió de memòria amb `StringBuilder`), i diagnòstic de la sincronització de l'IDE amb `target/generated-sources/`.
  - El codi ha estat escrit i integrat directament pels alumnes, assegurant la comprensió i justificació de cada decisió de disseny.

---

## Sessió 4: Desenvolupament de l'Anàlisi Sintàctic amb Java CUP (Passos 4.1 a 4.6)
- **Data:** 24/11/2026 - 25/11/2026
- **Tasca realitzada:**
  - Definició de la taula de precedències i associativitats d'operadors a `src/main/cup/Parser.cup` (Pas 4.1), incloent el terminal fictici `UMINUS` per al menys unari. (Posteriorment es van eliminar les directives redundants `IF`/`ELSE` en confirmar que els blocs amb `{}` obligatoris eliminen el *dangling-else* per disseny).
  - Resolució de l'error d'ordenació a CUP en què els símbols `non terminal` s'han de declarar estrictament abans de les seccions `precedence`.
  - Disseny de l'estructura general del programa i dels subprogrames (Pas 4.2): procediments (`def nom(...)`), funcions (`def tipus nom(...)`), mètode principal `def main()`, paràmetres formals i sistema de tipus recursiu (`int`, `bool`, `char`, `str`, `tipus[]`, `tipus[][]`).
  - Integració de la gestió d'errors sintàctics sobrecarregant `syntax_error` i `unrecovered_syntax_error` a la secció `parser code` per connectar amb `GestorErrors` sense interrompre l'anàlisi de forma no controlada.
  - Implementació de les declaracions de variables (`int x;`, `int x = expr;`), constants amb inicialitzador obligatori (`const char z = 'A';`) i suport recursiu per a llistes i matrius literals (`[]`, `[1, 2]`, `[[1, 2], [3, 4]]`) juntament amb la jerarquia bàsica d'expressions (Pas 4.3).
  - Implementació de les sentències i estructures de control (Pas 4.4): assignacions simples i compostes (`=`, `+=`, `-=`), pre/post-increments i decrements (`++`, `--`), estructures condicionals (`if-else` amb blocs `{}` obligatoris), bucles (`while`, `for-in`), crides a subprogrames, operacions `append` de llistes, instruccions d'E/S (`print`, `println`) i sentències de retorn (`return;`, `return expr;`).
  - Completitud de la jerarquia d'expressions (Pas 4.5): accés indexat a elements de llistes i matrius (`llista[i]`, `matriu[i][j]`) i mètode de longitud (`llista.len()`, `matriu[0].len()`).
  - Connexió del `parser` dins `Compilador.java` (Pas 4.6) en dues passades coordinades (lèxica i sintàctica) sense duplicar errors lèxics, i incorporació de regles de recuperació d'errors sintàctics (`error bloc` a `subprograma` i `error SEMI` a `sentencia`) mantenint 0 conflictes LALR(1).
  - Validació satisfactòria tant amb casos amb múltiples errors sintàctics (`Example.txt`) com amb el programa complet de referència del document de disseny (0 errors lèxics i 0 errors sintàctics).
- **Abast de la intervenció de la IA:**
  - Suport en el disseny formal de la gramàtica lliure de context LALR(1) a CUP, assegurant zero conflictes shift/reduce i reduce/reduce.
  - Explicació teòrica detallada del funcionament de `parser code`, del pas de paràmetres al constructor, de la recuperació d'errors en CUP i de la captura d'errors per coordenades de línia i columna.
  - Diagnòstic del conflicte de versions de Java en execució (`UnsupportedClassVersionError` entre Java 8 i JDK 25).
  - El codi ha estat integrat i validat directament pels alumnes a partir de les propostes i explicacions guiades.

---

## Sessió 5: Disseny, construcció de l'AST, Taula de Símbols i Anàlisi Semàntic (Passos 5.1 a 5.11)
- **Data:** 01/12/2026
- **Tasca realitzada:**
  - Verificació empírica amb CUP i neteja de les directives redundants `IF`/`ELSE` i `%prec IF` a `Parser.cup`.
  - Creació del paquet `compilador.ast` amb el model de tipus i la classe base de l'AST (Pas 5.1): `TipusBase.java`, `TipusDada.java` (amb suport genèric per a llistes i matrius d'$N$ dimensions) i `NodeAST.java`.
  - Creació dels nodes d'expressions de l'AST (Passos 5.2 i 5.3): `ExpressioNode.java`, `LiteralNode.java`, `LiteralLlistaNode.java`, `AccesVariableNode.java`, `OperacioBinariaNode.java`, `OperacioUnariaNode.java`, `CridaFuncioNode.java`, `LenNode.java` i `LecturaNode.java`.
  - Creació dels nodes d'estructura del programa i sentències (Passos 5.4 a 5.6): `SentenciaNode.java`, `BlocNode.java`, `ParametreNode.java`, `SubprogramaNode.java`, `ProgramaNode.java`, `DeclaracioNode.java`, `AssignacioNode.java`, `IncrementDecrementNode.java`, `RetornNode.java`, `CondicionalNode.java`, `WhileNode.java`, `ForInNode.java`, `CridaSentenciaNode.java`, `AppendNode.java` i `PrintNode.java`.
  - Incorporació dels tipus de retorn als no terminals i de les accions semàntiques `{: RESULT = ...; :}` a `src/main/cup/Parser.cup` per construir automàticament l'AST complet (`ProgramaNode`) amb coordenades exactes de línia i columna (Pas 5.7).
  - Creació d'`ExportadorAST.java` i integració a `Compilador.java` (Pas 5.8) per generar la imatge vectorial de l'arbre sintàctic (`.ast.svg`, autocontinguda i codificada per colors) i el fitxer Graphviz (`.ast.dot`).
  - Creació del paquet `compilador.semantic` amb la Taula de Símbols (Pas 5.9): `SimbolVariable.java`, `SimbolSubprograma.java`, `Ambit.java` i `TaulaSimbols.java` (pila d'àmbits per prohibir l'ombrat, registre global de subprogrames i històric de variables amb exportació a `.taules.txt`).
  - Implementació d'`AnalitzadorSemantic.java` en dues passades sobre l'AST (Pas 5.10): registre previ de signatures per a crides avançades i recursivitat, validació de `def main()`, prohibició d'ombrat (*shadowing*), paràmetres al mateix àmbit del cos, constants immutables, comprovació de tipus $N$-dimensionals, literal buit `[]` contextual i anàlisi exhaustiva de camins de `return`.
  - Integració completa del *front-end* a `Compilador.java` i validació experimental (Pas 5.11) amb `proves/ValidComplet.txt` (0 errors, generació de `.tokens.txt`, `.ast.svg`, `.ast.dot` i `.taules.txt`) i `proves/ErrorsSemantics.txt` (detecció precisa dels 12 errors semàntics tipificats sense errors en cascada).
  - Redacció de la proposta de documentació tècnica de la Fase 5 (Pas 5.12, 09/12/2026): traducció dirigida per la sintaxi, organització de la Taula de Símbols, sistema de tipus $N$-dimensional i taula de regles i errors semàntics.
- **Abast de la intervenció de la IA:**
  - Disseny incremental de la jerarquia completa de tipus i nodes de l'AST, accions de construcció a Java exportador SVG/DOT.
  - Revisió dels resultats de prova, suport en l'estructuració de la documentació tècnica en català i diagnòstic d'errors puntuals de compilació. La resta de codi ha estat creat, integrat i verificat directament pels alumnes.

---

## Sessió 6: Generació de Codi Intermedi (C3@), Taules TP/TV i Disposició de Memòria (Passos 6.1 a 6.5)
- **Data:** 09/12/2026 - 10/12/2026
- **Tasca realitzada:**
  - Anotació dels nodes de l'AST (`ParametreNode`, `DeclaracioNode`, `ForInNode`, `AccesVariableNode`) amb el `SimbolVariable` resolt durant l'anàlisi semàntic (`AnalitzadorSemantic.java`) per desambiguar variables del mateix nom en àmbits germans en $O(1)$ (Pas 6.1).
  - Creació del paquet `compilador.ri` (*representació intermèdia*) amb el model de quàdruples C3@ i taules internes (Pas 6.2): `OperacioC3A.java`, `InstruccioC3A.java`, `EntradaTV.java`, `EntradaTP.java` i `ProgramaC3A.java`, incloent les primitives `nouProc()`, `novaVar()`, `novaEtiqueta()`, `genera(...)`, el registre de rutines externes de *runtime* (E/S i llistes dinàmiques al *heap*) i el càlcul reutilitzable de la disposició de memòria a la pila (`calcularDisposicioMemoria()`, amb desplaçaments respecte `BP` i `ocupVL`).
  - Implementació completa de `GeneradorC3A.java` per recorregut explícit de l'AST (Passos 6.3 i 6.4): generació d'expressions aritmètiques/relacionals/lògiques amb convenció booleana (`0` = fals, `-1` = cert), avaluació en curtcircuit (`&&`, `||`, `!`) sense *backpatching*, llistes i matrius dinàmiques $N$-dimensionals (`list_new`, `list_append`, `IND_VAL`/`IND_ASS` encadenats), avaluació prèvia d'arguments per a crides niades segures, baixada (*lowering*) de `for-in` a bucle indexat, inicialització per defecte de variables sense inicialitzador i despatx de `print`/`println`/`read*`.
  - Integració de la fase de generació de C3@ a `Compilador.java` i validació experimental sobre `proves/ValidComplet.txt` (Pas 6.5), generant correctament `ValidComplet.c3a.txt` (297 línies) i `ValidComplet.taules.txt` amb `TP` (4 subprogrames d'usuari + 13 rutines externes) i `TV` (18 variables d'usuari `v0..v17` + 39 temporals `t0..t38` amb desplaçaments verificats al byte).
- **Abast de la intervenció de la IA:**
  - Alineament del disseny del *middle-end* amb el material teòric de l'assignatura (C3@ i gestió de memòria en temps d'execució), propostes de codi guiades pas a pas, explicació detallada de cada bloc del generador i auditoria dels fitxers generats (`.c3a.txt` i `.taules.txt`). El codi ha estat creat, adaptat (`compilador.ri`), compilat i executat pels alumnes.
