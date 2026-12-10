# Compiladors \- Pràctica de l’assignatura

## Autors: Daniel Casado i Pau Salillas

# **Índex** {#índex}

[**Índex	2**](#índex)

[**Disseny del llenguatge	3**](#disseny-del-llenguatge)

[Tipus de dades	3](#tipus-de-dades)

[Detalls dels tipus:	3](#detalls-dels-tipus:)

[Declaracions, constants i àmbits	4](#declaracions,-constants-i-àmbits)

[Expressions i operadors	4](#expressions-i-operadors)

[Instruccions i sentències	5](#instruccions-i-sentències)

[Subprogrames	5](#subprogrames)

[Funcions i mètodes predefinits	5](#funcions-i-mètodes-predefinits)

[Especificació lèxica	6](#especificació-lèxica)

[Exemple de Codi:	7](#exemple-de-codi:)

[Característiques opcionals incloses	9](#característiques-opcionals-incloses)

[**Anàlisi Lèxic	10**](#anàlisi-lèxic)

[Patrons Auxiliars:	11](#patrons-auxiliars:)

[Taula d’errors lèxics:	11](#taula-d’errors-lèxics:)

[Implementació de l'Analitzador Lèxic	12](#implementació-de-l'analitzador-lèxic)

[Decisions de disseny i tècniques emprades:	12](#decisions-de-disseny-i-tècniques-emprades:)

[**Anàlisi Sintàctic	13**](#anàlisi-sintàctic)

[Estructura de la gramàtica	13](#estructura-de-la-gramàtica)

[Precedències i resolució d'ambigüitats	14](#precedències-i-resolució-d'ambigüitats)

[**Anàlisi Semàntic	15**](#heading=h.up4zyfajhc50)

[**Generació de Codi Intermig	16**](#generació-de-codi-intermig)

[**Optimització	17**](#heading)

[**Generació de Codi Assemblador	18**](#generació-de-codi-assemblador)

# **Disseny del llenguatge** {#disseny-del-llenguatge}

En el nostre llenguatge existeix un mètode principal anomenat def main(), que és el punt d’entrada del programa. Un subprograma pot cridar-ne d’altres, tant si estan definits més avall com a sí mateix.

## **Tipus de dades** {#tipus-de-dades}

| Tipus | Valors d’exemple | Notes |
| :---- | :---- | :---- |
| int | 42, 0 | Literals sense signe. |
| bool | true, false | Valors booleans bàsics. |
| char | 'A' | Caràcters individuals. |
| str | "Hello" | Tipus cadenes de text: opcional afegit |
| tipus\[\] | char\[\] | Llista d’elements d’un mateix tipus. Tipus definit per l’usuari. |
| tipus\[\]\[\] | int\[\]\[\] | Llista de llistes (o matriu). Tipus definit per l’usuari. |

### **Detalls dels tipus:** {#detalls-dels-tipus:}

- Els tamanys dels tipus primitius són: int 4 bytes, char 1 byte i bool 1 byte.

- Les llistes són de mida dinàmica. Es creen amb un literal (\[1, 2, 3\]) o amb llista.append() i la manera d’accedir és l’usual, començant per 0 (llista\[i\]). Si es declara sense inicialitzar és una llista buida (p. ex. int\[\] l;). En quant a les matrius, com hem dit són llistes de llistes, i les files poden tenir longituds diferents. 

  Evidentment, accedir a una posició fora de rang produeix un error d’execució; els índexs negatius no estan permesos.

  El literal buit \[\] únicament és vàlid quan el context determina el tipus (p. ex. int\[\] l \= \[\];). En qualsevol altre context, és un error semàntic.

## 

## **Declaracions, constants i àmbits** {#declaracions,-constants-i-àmbits}

- **Declaració:** \[const\] tipus ID \[= expr\]; (tipatge explícit, els camps entre \[ \] són opcionals).

- **Constants:** Una constant (const) ha de tenir obligatòriament un inicialitzador; reassignar-hi un valor posteriorment constitueix un error semàntic.

- **Identificadors:** Lletra o ‘\_’, seguida de lletres, dígits o ‘\_’.

- **Àmbits:** Cada bloc de codi delimitat per {} defineix el seu propi àmbit. No es permet fer ombrat d’una variable visible d’un bloc exterior, i els paràmetres d’un subprograma pertanyen al mateix àmbit que el cos de la funció, per tant, declarar dins del cos una variable amb el nom d’un paràmetre és un error semàntic.

- **Reutilització de noms:** És vàlid declarar el mateix nom d’identificador en blocs germans o en un bloc intern un cop tancat l’àmbit anterior.

## **Expressions i operadors** {#expressions-i-operadors}

| Nivell | Operadors | Associativitat |
| :---- | :---- | :---- |
| 1 | \|\| | Esquerra |
| 2 | && | Esquerra |
| 3 | \==, \!= | No associatiu |
| 4 | \<, \>, \<=, \>= | No associatiu |
| 5 | \+, \- | Esquerra |
| 6 | \*, /, % | Esquerra |
| 7 | \!, \- (unaris) | Dreta |
| 8 | Indexació a\[i\], crida f(x), crida a mètode a.f(x), parèntesis () | Esquerra |

## 

## **Instruccions i sentències** {#instruccions-i-sentències}

- **Declaració i assignació:** x \= expr;, x \+= expr;, x \-= expr;, llista\[2\] \= 10;, matriu\[1\]\[1\] \= 20; La declaració sense inicialitzar, tindrà valor per defecte (int → 0, bool → false, char → '\\0', str → "", lista → \[\]).

- **Increments i decrements:** i++; i--;++i; \--i;

- **Estructura condicional:** if cond { ... } else { ... } (sense parèntesis en la condició, claudàtors obligatoris i bloc else opcional).

- **Bucle iteratiu:** while cond { ... }

- **Bucle per elements:** for tipus ID in llista { ... } (la variable de control ha de ser del mateix tipus que els elements de la llista).

- **Crida a subprograma:** helper(3, 4);

- **Retorn:** return expr; en funcions (comprovant que es retorna el tipus que toca) i return; en procediments. A més, ha de retornar un valor en tots els camins d’execució. Si es pot arribar al final del cos de la funció sense return, serà un error semàntic.

- **Sintaxi:** Totes les instruccions simples finalitzen amb punt i coma (;).

## **Subprogrames** {#subprogrames}

- **Procediments:** def nom(tipus p1, tipus p2) { ... }

- **Funcions:** def tipus nom(tipus p1, tipus p2) { ... return expr; }

- **Pas de paràmetres:** El pas de paràmetres es realitza sempre per valor en el cas de les variables primitives junt amb els str. En canvi, les llistes es passen per referència: la funció treballa sobre la mateixa llista que el cridador. De la mateixa manera, l’assignació entre llistes (b \= a) fa que les dues variables apuntin a la mateixa llista, no es crea una còpia.

- **Ús en expressions:** Les funcions es poden avaluar directament en expressions (p. ex., int r \= helper(3, 4);).

## **Funcions i mètodes predefinits** {#funcions-i-mètodes-predefinits}

- print(e1, e2, ...): Imprimeix per pantalla cada expressió adaptada al seu tipus.

- println(e1,e2,...): Imprimeix per pantalla afegint un salt de línia.

- readInt(), readBool(), readChar(), readStr(): Expressions que llegeixen de l’entrada estàndard i retornen un valor del tipus corresponent.

- llista.len(): Retorna el nombre d’elements d’una llista.

- llista.append(x): Afegeix l’element x al final de la llista. Aquest element ha de ser del mateix tipus de la llista, i no retorna cap valor aquesta funció.

## **Especificació lèxica** {#especificació-lèxica}

- **Comentaris:** Comentaris d’una sola línia utilitzant //.

- **Separadors:** Els espais, tabulacions i salts de línia s’ignoren (el salt de línia s’utilitza per comptar línies).

- **Seqüències d’escapament** (dins de cadenes i caràcters): \\n, \\t, \\", \\', \\\\, \\0. Qualsevol altra seqüència és un error lèxic.

- **Errors lèxics:** Caràcters il·legals (p. ex., @, \#,\$), cadenes sense tancar o literals de caràcter mal formats, a més de com hem dit abans seqüències d’escapament mal formades. L’analitzador anotarà els errors, però continuarà analitzant, per poder detectar la major quantitat d’errors en una sola passada. Un literal enter que supera el valor màxim representable (2.147.483.647) és un error lèxic.

- **Paraules reservades**: def, if, else, while, for, in, return, const, int, bool, char, str, true, false, print, println, readInt, readBool, readChar, readStr, len, append.

- **Posició:** Tots els tokens mantenen la informació de línia i columna per facilitar la gestió d’errors.

## 

## **Exemple de Codi:** {#exemple-de-codi:}

def main() {  
    // Declaracions i constants  
    int x \= 10 \- 3;  
    bool y \= true;  
    const char z \= 'A';  
    str text \= "Hola, món\!";  
    int\[\] llista \= \[1, 2, 3, 4, 5\];  
    int\[\]\[\] matriu \= \[\[1, 2\], \[3, 4\], \[5, 6\]\];

    // Condicional i entrada de dades  
    if x \> 5 {  
        print("Introdueix un enter: ");  
        int s \= readInt();  
        println("Has escrit: ", s);  
    } else {  
        println("x no és major que 5");  
    }

    // Bucle while amb curtcircuit  
    int s \= 0;  
    while y \== true \|\| s \== 40 {  
        println("Dins del bucle iteratiu");  
        s++;  
        if s \>= 3 {  
            y \= false;  
        }  
    }

    // Bucle for-in i operacions amb llistes  
    for int j in llista {  
        println("Element: ", j);  
    }  
    llista.append(6);  
    llista\[2\] \= 10;  
    matriu\[1\]\[1\] \= 20;  
    matriu.append(\[7, 8\]);  
    println("Mida de la llista: ", llista.len());  
    println("Mida de la primera fila: ", matriu\[0\].len());

    // Crides a subprogrames  
    int r \= helper(3, 4);  
    println("Resultat de helper: ", r);  
    println("Factorial de 5: ", factorial(5));  
    afegeixDoble(llista, 7);  
    println("Mida després d'afegir: ", llista.len());

    // Operadors addicionals  
    x \-= 1;  
    x--;  
    if r \!= 0 && \!y {  
        println("Residu: ", r % 3, " Quocient: ", r / 3);  
    }  
    println("Constant: ", z, " ", text);  
    println("Ell va dir \\"hola\\"\\tfi");  
}

def int helper(int a, int b) {  
    // Subprograma auxiliar  
    int sum \= a \+ b;  
    sum++;  
    sum \+= b;  
    sum \-= 1;  
    if sum \> 20 && sum \< 30 {  
        println("La suma és entre 20 i 30");  
    } else {  
        println("La suma no pertany a l'interval (20, 30)");  
    }  
    return sum;  
}

def int factorial(int n) {  
    if n \<= 1 {  
        return 1;  
    }  
    return n \* factorial(n \- 1);  
}

def afegeixDoble(int\[\] l, int v) {  
    // Les llistes es passen per referència  
    l.append(v);  
    l.append(v \* 2);  
}

## **Característiques opcionals incloses** {#característiques-opcionals-incloses}

Hem afegit les següents característiques opcionals del llenguatge, extretes de l’enunciat:

- **Cadena de caràcters (str):** tipus primitiu amb literals entre cometes dobles.

- **Operadors especials:** pre/post-increment (++) i pre/post-decrement (--), i les assignacions compostes \+= i \-=.

- **println:** variant de print que afegeix un salt de línia al final.

- **Llistes dinàmiques:** les llistes (tipus\[\]) tenen mida variable en temps d’execució, amb operacions llista.len() i llista.append(x). 

# 

# **Anàlisi Lèxic** {#anàlisi-lèxic}

| Tipus | Tokens | Patrons |
| :---- | :---- | :---- |
| Paraules reservades | DEF, IF, ELSE, WHILE, FOR, IN, RETURN, CONST, INT, BOOL, CHAR, STR, TRUE, FALSE, PRINT, PRINTLN, READINT, READBOOL, READCHAR, READSTR, LEN, APPEND | def, if, else, while, for, in, return, const, int, bool, char, str, true, false, print, println, readInt, readBool, readChar, readStr, len, append (tal com s’escriuen, distingeix majúscules) |
| Identificador | ID | lletra (lletra \| digit)\* |
| Literals | INT\_LIT CHAR\_LIT STR\_LIT | digit\+  'car\_caracter' "car\_cadena\*" |
| Aritmètics | PLUS MINUS TIMES DIV MOD | \+ \- \* / % |
| Relacionals | EQ NEQ LT GT LE GE | \== \!= \< \> \<= \>= |
| Lògics | AND OR NOT | && \|\| \! |
| Assignació | ASSIGN PLUSEQ MINUSEQ INC DEC | \= \+= \-= \++ \-- |
| Separadors | LPAREN RPAREN LBRACE RBRACE LBRACKET RBRACKET SEMI COMMA DOT | ( ) { } \[ \] ; , . |
| S’ignora espais | (cap token)  | \[ \\t\\r\\n\]\+  |
| S’ignora comentaris | (cap token) | "//"\[^\\r\\n\]\* |

## **Patrons Auxiliars:** {#patrons-auxiliars:}

| Patró auxiliar | Expressió | Descripció |
| :---- | :---- | :---- |
| dígit | \[0-9\] | Un dígit |
| enter | \[digit\]+ | Número enter |
| lletra | \[A-Za-z\_\]  | Lletra o guió baix (sense dígits) |
| escapament | \\\\\[nt"'\\\\0\] | Barra invertida seguida de n, t, ", ', \\ o 0 |
| car\_cadena | \[^"\\\\\\n\\r\] \| escapament | Caràcter permès dins d’una cadena |
| car\_caracter | \[^'\\\\\\n\\r\] \| escapament | Caràcter permès dins d’un literal de caràcter |

## 

## **Taula d’errors lèxics:** {#taula-d’errors-lèxics:}

| Error | Patró | Missatge |
| :---- | :---- | :---- |
| Caràcter illegal  | \[^\]  | Caràcter ilegal (qualsevol altre caracter, incloent & o \| aïllats, @, \#, \$) |
| Cadena sense tancar o amb escapament desconegut | " \[^"\\r\\n\]\* "? | Cadena mal formada |
| Literal de caràcter mal format | ' \[^'\\r\\n\]\* '? | Literal de caràcter mal format |
| Enter fora de rang | digit+ amb valor superior a 2147483647 | Enter fora de rang |

## 

## **Implementació de l'Analitzador Lèxic** {#implementació-de-l'analitzador-lèxic}

L'analitzador lèxic s'ha implementat mitjançant l'eina Flex, integrat dins Maven i enllaçat amb CUP. 

### **Decisions de disseny i tècniques emprades:** {#decisions-de-disseny-i-tècniques-emprades:}

**Codificació i posició:**

Hem decidit utilitzar la directiva Unicode i la lectura del fitxer font es força mitjançant \`InputStreamReader\` amb UTF-8 per garantir la portabilitat independentment del sistema operatiu.

**Resolució de conflictes i prioritats:**

JFlex prioritza la regla que consumeix el major nombre de caràcters. Això resol de manera automàtica que seqüències com ‘+=’, ‘++’ o ‘==’ siguin tractades com a operadors compostos i no com a operadors simples consecutius.

Davant de coincidències d'igual longitud, preval la primera regla declarada. Per aquesta raó, les 22 paraules reservades es defineixen estrictament abans que la macro general d'identificadors, així evitam també que ‘while’ o ‘for’ siguin identificades com a noms de variable.

**Autòmats amb estats exclusius:**

El reconeixement de cadenes (‘str’) i caràcters (‘char’) s'aïlla de la resta de la gramàtica mitjançant estats lèxics exclusius activats amb ‘yybegin()’. Això impedeix que el text contingut dins d'un literal pugui activar accidentalment regles de paraules reservades o operadors.

Dins d'aquests estats, un ‘StringBuilder’ acumula el valor traduint a temps real les seqüències d'escapament permeses (‘\\n’, ‘\\t’, ‘\\"’, ‘\\'’, ‘\\\\’, ‘\\0’).

S'assegura que les cadenes no continguin salts de línia en brut i que els literals de caràcter tinguin una longitud exacta d'un element.

**Control de desbordament d'enters:**

Es valida que els enters no superin el valor ‘2.147.483.647’ (Integer.MAX\_VALUE). En cas contrari, o si el text desborda la capacitat d'un enter de 64 bits (NumberFormatException), s'anota un error d'enter fora de rang i l'anàlisi continua sense llançar excepcions no controlades.

**Tractament d'errors sense interrupció:**

Els caràcters il·legals són capturats per la regla final ‘\[^\]’, és l’última perquè si el lexer no reconeix cap caràcter abans, diurem que és un error per càracter il·legal

Tots els errors es canalitzen mitjançant la classe ‘GestorErrors’, la qual registra la línia, columna, tipus d'error i descripció sense interrompre el flux, generant el fitxer de sortida ‘.errors.txt’ només si s'han detectat errors d’algun tipus.

# **Anàlisi Sintàctic** {#anàlisi-sintàctic}

L'analitzador sintàctic s'ha implementat mitjançant Java CUP, definint una gramàtica lliure de context determinista LALR(1).

## **Estructura de la gramàtica** {#estructura-de-la-gramàtica}

**Símbols i produccions:**

La gramàtica declara 55 terminals, que són els 54 tókens lèxics provinents de Lexer.flex més el terminal fictici UMINUS per al menys unari. A més de 29 no terminals per a les produccions de la gramàtica. Aquestes produccions, empren la recursivitat per l’esquerra, per tal de poder anar fent les reduccions durant l’anàlisi sintàctic. A continuació descriurem les diferents parts principals de la gramàtica.

* **Programa i subprogrames** (programa, subprograma, procediment, funcio): Un programa és una seqüència d'un o més subprogrames. Podem observar que es separen gramaticalment els procediments (def nom(...) { ... }) de les funcions amb retorn (def tipus nom(...) { ... }), ja que així facilitem la validació semàntica posterior.

* **Sistema de tipus** (tipus, tipus\_base): Per una banda trobem tipus primitius com int, bool, char, str, i per altra banda tenim les definicions recursives per a llistes i matrius (tipus\[\], tipus\[\]\[\], tipus\[\]\[\]\[\]...\[\]).

* **Declaracions** (declaracio\_var, declaracio\_const): Permet variables amb o sense inicialitzar i imposa sintàcticament que tota constant *const* dugui sigui obligatori inicialitzar-la.

* **Sentències i control de flux** (sentencia, condicional, bucle, assignacio, increment\_decrement, crida\_sentencia, retorn): Inclou les estructures if-else, bucles while i el bucle de tipus *for each*, assignacions simples i compostes (=, \+=, \-=), pre/post-increments i decrements, instruccions d'E/S, print o println, operacions de llista i retorns.

* **Unificació de valor per l’esquerra i per la dreta a llistes amb target\_assignacio → expressio**:   
  Per evitar conflictes reduce/reduce LALR(1) en l'operador d'indexació \[, l'accés a variables i posicions de llistes/matrius (ID i target\_assignacio\[expr\]) s'unifica en target\_assignacio, permetent-ne l'ús tant a l'esquerra d'una assignació com dins d'expressions o crides a .len().

* **Literals compostos** (literal\_llista, elements\_llista): Definits recursivament sobre expressio per reconèixer tant llistes buides i unidimensionals com matrius de qualsevol dimensió.

## 

## **Precedències i resolució d'ambigüitats** {#precedències-i-resolució-d'ambigüitats}

S'han definit les directives precedence de CUP de menor a major prioritat.

**En quant a les ambigüitats:**

Vam pensar en fer *precedence nonassoc IF* seguit de *precedence nonassoc ELSE* i l'etiqueta *%prec IF* a la regla sense else, cada else queda associat amb l'if més proper. Però realment no és necessari ja que com delimitem els blocs per {} no ocorrirà mai aquest cas. Volíem deixar simplement constància d’aquesta ambigüitat que va sorgir durant el procés de creació.

**\- Operadors:** 

Aquest és l’ordre de prioritat que hem establert:

OR (esq.) \< AND (esq.) \< EQ, NEQ (no assoc.) \< LT, GT, LE, GE (no assoc.) \< PLUS, MINUS (esq.) \< TIMES, DIV, MOD (esq.) \< NOT, UMINUS (dreta).

nonassoc vol dir que en cas de que dos operadors siguin del mateix nivell s’han de posar entre parentesis obligatòriament.

**Gestió i recuperació d'errors sintàctics**

A la secció parser code, el constructor rep la instància compartida de GestorErrors i se sobrecarreguen syntax\_error i unrecovered\_syntax\_error (fent ús de done\_parsing() en errors irrecuperables per evitar excepcions no controlades).

S'han afegit dues regles de sincronització amb el símbol especial error (subprograma ::= error bloc i sentencia ::= error SEMI) que permeten recuperar-se davant errors de capçalera o d'instruccions i continuar detectant la resta d'errors del fitxer font en una sola passada.

# **Anàlisi Semàntic**

No fem les comprovacions semàntiques mentre parsegem. Hem separat la feina en dues etapes: primer construïm l'arbre sintàctic abstracte (AST) i després el recorrem per fer les comprovacions.

**Construcció de l'AST (paquet compilador.ast)** 

Cada regla de Parser.cup crea un node de la jerarquia NodeAST. En total hi ha 27 classes, repartides entre nodes d'estructura, de sentències i d'expressions. Totes guarden la línia i la columna on apareix la construcció al codi font, i això després ens permet donar missatges d'error precisos.

Un cop tenim l'arbre, la classe ExportadorAST en genera dues representacions: una imatge SVG autocontinguda (\<nom\>.ast.svg), on cada subarbre es col·loca segons la seva amplada i els nodes tenen un color segons el seu tipus; un fitxer de Graphviz (\<nom\>.ast.dot).

**Anàlisi semàntica (AnalitzadorSemantic)**

 La fem en dues passades per una raó pràctica: el llenguatge permet cridar subprogrames que estan definits més avall al fitxer. Per exemple, main() crida helper(), factorial() i afegeixDoble(), que es declaren després. També hi pot haver recursivitat, directa o mútua. Si ho comprovéssim tot en una sola passada durant el parsing, en arribar a aquestes crides encara no sabríem quina signatura tenen les funcions.

**Primera passada:** només mirem les capçaleres dels SubprogramaNode. Registrem cada signatura a la taula de símbols, detectem si hi ha subprogrames repetits i comprovem que existeixi def main() sense paràmetres.

**Segona passada:** entrem al cos de cada subprograma. Aquí gestionem els àmbits i apliquem totes les regles semàntiques. També inferim el tipus de cada ExpressioNode i el desem a tipusInferit, perquè el farem servir a la generació de codi intermedi. Finalment, comprovem que les funcions retornin un valor per tots els camins possibles.

Si abans hi ha hagut errors lèxics o sintàctics, l'anàlisi semàntica no s'executa. L'AST estaria incomplet i només n'obtindríem errors en cascada que no aporten res.

**Sistema de tipus (TipusBase i TipusDada)**

Tots els tipus es representen amb un parell (TipusBase base, int dimensions):

- **Amb dimensions \== 0** tenim els tipus primitius: int (4 bytes), bool (1 byte), char (1 byte) i str, que es guarda per referència (4 bytes).  
- **Amb dimensions \== 1** tenim les llistes dinàmiques (tipus\[\]), també per referència (4 bytes).  
- **Amb dimensions \>= 2** tenim matrius de qualsevol nombre de dimensions (tipus\[\]\[\], tipus\[\]\[\]\[\]...). No cal tractar cada dimensió com un cas especial: ambDimensioExtra() afegeix una dimensió, tipusElement() en treu una, i amb això n'hi ha prou.

A més, el compilador fa servir tres tipus interns:

- **VOID:** el que "retornen" els procediments (def nom(...)).  
- **LLISTA\_BUIDA:** el tipus provisional del literal \[\], fins que el context diu de quin tipus ha de ser.  
- **ERROR:** s'assigna a una subexpressió quan falla, perquè un sol error no en provoqui una cadena d'altres.


## **Taula de Símbols (compilador.semantic)**

La taula de símbols està formada per quatre classes (TaulaSimbols, Ambit, SimbolVariable i SimbolSubprograma). Per dins combina tres estructures:

| Estructura interna | Implementació | Funció |
| :---- | :---- | :---- |
| **Taula de subprogrames** | LinkedHashMap\<String, SimbolSubprograma\> | Guarda cada procediment o funció amb el nom, el tipus de retorn, els paràmetres (tipus i nom, en ordre) i la posició. Les cerques són O(1) i es manté l'ordre de declaració. |
| **Pila d'àmbits actius** | Deque\<Ambit\> (ArrayDeque), on cada Ambit conté un LinkedHashMap\<String, SimbolVariable\> | Controla quines variables són visibles a cada bloc { ... }. Funciona com una pila: entrarAmbit hi afegeix un àmbit i sortirAmbit el treu. |
| **Registre històric de variables** | List\<SimbolVariable\> (ArrayList) | Conserva totes les variables, constants i paràmetres, fins i tot quan el seu bloc ja s'ha tancat. A cadascun li assigna un identificador únic (v0, v1...), la categoria (VAR, CONST, PARAM), el subprograma, el nivell d'àmbit i la mida en bytes. D'aquí surt el fitxer \<nom\>.taules.txt, que fem servir per validar el codi de tres adreces. |

### 

### **Política d'àmbits implementada**

- **Paràmetres al mateix àmbit del cos:** En analitzar un subprograma s'obre un únic àmbit de nivell 0 on s'insereixen els paràmetres formals i les variables locals del cos; declarar una variable amb el mateix nom d'un paràmetre és rebutjat com a redeclaració.

- **Prohibició d'ombrat (shadowing):** Abans d'inserir una nova variable (comprovarNovaDeclaracio), es comprova primer l'àmbit actual (buscarEnAmbitActual) i tot seguit tota la pila cap a fora (buscarVariable). Si el nom ja és visible en qualsevol bloc exterior actiu, es registra un error semàntic.

- **Reutilització en blocs germans:** En tancar un bloc (sortirAmbit), les seves variables surten de la pila activa, permetent declarar el mateix identificador en blocs posteriors o germans (cadascun amb el seu propi ID únic al registre històric).

## **Regles Semàntiques**

| Node AST | Què es comprova | Resultat |
| :---- | :---- | :---- |
| ProgramaNode | (Primera passada) Que no hi hagi dos subprogrames amb el mateix nom i que existeixi main, sense paràmetres i sense valor de retorn. | Totes les signatures queden registrades a TaulaSimbols. |
| SubprogramaNode | Que els paràmetres no tinguin noms repetits. Si és una funció, garanteixRetorn ha de ser cert. | Obre l'àmbit del subprograma i el tanca en acabar. |
| DeclaracioNode | Que el nom no existeixi ni a l'àmbit actual ni als exteriors. Si hi ha un inicialitzador e, s'avalua amb node.tipus com a tipus esperat i ha de complir esCompatible(node.tipus, e.tipus). | Afegeix la variable (VAR) o la constant (CONST) a la taula. |
| AssignacioNode | Que la variable existeixi i no sigui CONST. Amb \=, el valor s'avalua amb el tipus del destí com a context i hi ha de ser compatible. Amb \+= i \-=, tots dos costats han de ser INT. | Valida l'assignació. |
| IncrementDecrementNode | Que la variable existeixi, no sigui CONST i sigui INT. | Valida \++ i \--. |
| CondicionalNode | Que la condició sigui BOOL. La branca if i la else tenen cadascuna el seu àmbit. | garanteixRetorn només és cert si hi ha else i totes dues branques retornen. |
| WhileNode | Que la condició sigui BOOL. El cos té el seu propi àmbit. | garanteixRetorn \= false, perquè el bucle pot no executar-se mai. |
| ForInNode | Que l'iterable sigui una llista (dimensions \>= 1\) i que la variable de control tingui el tipus dels seus elements. La variable es declara dins l'àmbit del bucle, també sense shadowing. | garanteixRetorn \= false. |
| CridaSentenciaNode / CridaFuncioNode | Que el subprograma existeixi, que rebi tants arguments com paràmetres té i que cada argument sigui compatible amb el seu paràmetre (que es fa servir com a context). Si la crida forma part d'una expressió, el subprograma no pot ser VOID. | CridaFuncioNode pren el tipus de retorn del subprograma. |
| AppendNode | Que l'objecte existeixi, no sigui CONST i sigui una llista. L'element s'avalua amb el tipus dels elements de la llista com a context i hi ha de ser compatible. | CridaFuncioNode pren el tipus de retorn del subprograma. |
| LenNode | Que l'objecte sigui una llista. | INT. |
| PrintNode | Cada argument s'avalua sense context (per tant, \[\] no s'hi admet) i cap pot ser VOID. | Valida la sortida. |
| RetornNode | En un procediment no es pot retornar cap valor. En una funció és obligatori, i el valor ha de ser compatible amb el tipus de retorn (que es fa servir com a context). | garanteixRetorn \= true. |
| AccesVariableNode | Que la variable existeixi. Cada índex ha de ser INT, i el tipus ha de tenir com a mínim una dimensió per poder indexar-lo. Cada \[i\] en treu una. | (base, dims \- nombre d'índexs). |
| LiteralLlistaNode | Si és \[\], només és vàlid quan el context espera una llista. Si té elements, se'ls passa com a context el tipus d'element esperat i tots han de ser del mateix tipus. | El tipus esperat (per a \[\]) o el tipus dels elements amb una dimensió més. |
| OperacioBinariaNode | \+ \- \* / %: INT × INT → INT. \< \> \<= \>=: INT × INT → BOOL. \== \!=: T × T → BOOL. && \|\|: BOOL × BOOL → BOOL. | INT o BOOL. |
| OperacioUnariaNode | \!: BOOL → BOOL. \- unari: INT → INT. | BOOL o INT. |
| LiteralNode / LecturaNode | Literals primitius (INT, BOOL, CHAR, STR) i lectures (readInt → INT, readBool → BOOL, readChar → CHAR, readStr → STR). | El tipus corresponent. |

## 

## **Gestió d'Errors Semàntics i Validació**

Els errors es registren amb GestorErrors.afegirErrorSemantic(linia, columna, missatge) i el recorregut de l'AST continua. Així, en lloc d'aturar-nos al primer error, en una sola execució recollim tots els errors semàntics al fitxer \<nom\>.errors.txt.

Per provar l'analitzador hem preparat dos fitxers:

- **proves/ValidComplet.txt:** un programa complet amb funcions recursives, crides entre subprogrames, llistes buides que prenen el tipus del context, matrius 2D i 3D (int\[\]\[\]\[\]), bucles while i for-in i variables reutilitzades en blocs germans. No dona cap error i genera correctament .tokens.txt, .ast.svg, .ast.dot i .taules.txt.

- **proves/ErrorsSemantics.txt:** un programa sintàcticament correcte però amb 12 errors semàntics diferents:

  - modificar una constant;

  - tipus incompatible en una declaració;

  - condició d'if que no és booleana;

  - shadowing d'una variable d'un àmbit exterior;

  - literal \[\] sense context;

  - llista amb elements de tipus diferents;

  - append incompatible;

  - for-in incompatible;

  - procediment void dins una expressió;

  - redeclaració d'un paràmetre;

  - funció que no retorna per tots els camins;

  - return expr; dins un procediment.

  - L'analitzador els detecta tots i no genera errors en cascada.

# 

# **Generació de Codi Intermig** {#generació-de-codi-intermig}

#  {#heading}

# 

# **Optimitzacions**

# **Generació de Codi Assemblador** {#generació-de-codi-assemblador}

# 

