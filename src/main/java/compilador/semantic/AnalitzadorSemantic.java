package compilador.semantic;

import java.util.ArrayList;
import java.util.List;

import compilador.GestorErrors;
import compilador.ast.AccesVariableNode;
import compilador.ast.AppendNode;
import compilador.ast.AssignacioNode;
import compilador.ast.BlocNode;
import compilador.ast.CondicionalNode;
import compilador.ast.CridaFuncioNode;
import compilador.ast.CridaSentenciaNode;
import compilador.ast.DeclaracioNode;
import compilador.ast.ExpressioNode;
import compilador.ast.ForInNode;
import compilador.ast.IncrementDecrementNode;
import compilador.ast.LecturaNode;
import compilador.ast.LenNode;
import compilador.ast.LiteralLlistaNode;
import compilador.ast.LiteralNode;
import compilador.ast.OperacioBinariaNode;
import compilador.ast.OperacioUnariaNode;
import compilador.ast.ParametreNode;
import compilador.ast.PrintNode;
import compilador.ast.ProgramaNode;
import compilador.ast.RetornNode;
import compilador.ast.SentenciaNode;
import compilador.ast.SubprogramaNode;
import compilador.ast.TipusDada;
import compilador.ast.WhileNode;

/*
 Analitzador Semàntic en dues passades sobre l'Arbre Sintàctic Abstracte (AST):
 - Passada 1: Registra totes les signatures dels subprogrames (permetent crides avançades
   i recursivitat) i valida l'existència i signatura de def main().
 - Passada 2: Analitza el cos de cada subprograma comprovant àmbits (prohibició d'ombrat,
   paràmetres al mateix àmbit que el cos), tipus d'expressions, constants immutables,
   llistes/matrius d'N dimensions, literal buit [] amb context i retorn en tots els camins.
*/
public class AnalitzadorSemantic {
    private final TaulaSimbols taula;
    private final GestorErrors gestorErrors;
    private SubprogramaNode subprogramaActual;

    public AnalitzadorSemantic(GestorErrors gestorErrors) {
        this.taula = new TaulaSimbols();
        this.gestorErrors = gestorErrors;
    }

    public TaulaSimbols getTaulaSimbols() {
        return taula;
    }

    private void error(int linia, int columna, String missatge) {
        if (gestorErrors != null) {
            gestorErrors.afegirErrorSemantic(linia, columna, missatge);
        }
    }

    public void analitzar(ProgramaNode programa) {
        if (programa == null) {
            return;
        }

        // --- Primera passada, Registram cada subprograma ---
        for (SubprogramaNode sub : programa.getSubprogrames()) {
            registrarSignatura(sub);
        }

        // Validació de def main()
        SimbolSubprograma mainSim = taula.cercarSubprograma("main");
        if (mainSim == null) {
            error(1, 1, "Falta el procediment principal obligatori 'def main()'.");
        } else {
            if (!mainSim.esProcediment()) {
                error(mainSim.getLinia(), mainSim.getColumna(),
                        "El subprograma 'main' ha de ser un procediment sense tipus de retorn.");
            }
            if (mainSim.getNumParametres() > 0) {
                error(mainSim.getLinia(), mainSim.getColumna(),
                        "El procediment 'main' no pot rebre paràmetres.");
            }
        }

        // --- Segona passada anàlisi semàntic del cos de cada subprograma ---
        for (SubprogramaNode sub : programa.getSubprogrames()) {
            analitzarSubprograma(sub);
        }
    }

    private void registrarSignatura(SubprogramaNode sub) {
        List<TipusDada> tipusParams = new ArrayList<>();
        List<String> nomsParams = new ArrayList<>();
        for (ParametreNode p : sub.getParametres()) {
            tipusParams.add(p.getTipus());
            nomsParams.add(p.getNom());
        }

        SimbolSubprograma simbol = new SimbolSubprograma(
                sub.getNom(), sub.getTipusRetorn(), tipusParams, nomsParams,
                sub.getLinia(), sub.getColumna());

        if (!taula.registrarSubprograma(simbol)) {
            SimbolSubprograma existent = taula.cercarSubprograma(sub.getNom());
            error(sub.getLinia(), sub.getColumna(),
                    "El subprograma '" + sub.getNom() + "' ja està definit a la línia " + existent.getLinia() + ".");
        }
    }

    private void analitzarSubprograma(SubprogramaNode sub) {
        this.subprogramaActual = sub;
        taula.setSubprogramaActual(sub.getNom());
        taula.entrarAmbit("subprograma:" + sub.getNom());

        // Revisam els paràmetres per detectar duplicats dins del mateix subprograma
        for (ParametreNode p : sub.getParametres()) {
            SimbolVariable existent = taula.cercarEnAmbitActual(p.getNom());
            if (existent != null) {
                error(p.getLinia(), p.getColumna(),
                        "Paràmetre duplicat '" + p.getNom() + "' al subprograma '" + sub.getNom() + "'.");
            } else {
                SimbolVariable sim = taula.inserirVariable(
                        p.getNom(), p.getTipus(), false, true, p.getLinia(), p.getColumna());
                p.setSimbol(sim);
            }
        }

        // Analitzam les sentències del cos dins del mateix àmbit dels paràmetres
        boolean garanteixRetorn = false;
        if (sub.getCos() != null) {
            garanteixRetorn = analitzarLlistaSentencies(sub.getCos().getSentencies());
        }

        //  Si es una funció que no garanteix retorn, llavors error
        if (sub.esFuncio() && !garanteixRetorn) {
            error(sub.getLinia(), sub.getColumna(),
                    "La funció '" + sub.getNom() + "' no garanteix una sentència 'return' en tots els camins d'execució.");
        }

        taula.sortirAmbit();
        this.subprogramaActual = null;
    }

    // Analitza un bloc intern creant un nou àmbit i retorna si garanteix un 'return'
    private boolean analitzarBloc(BlocNode bloc, String etiqueta) {
        if (bloc == null) {
            return false;
        }
        taula.entrarAmbit(etiqueta);
        boolean garanteixRetorn = analitzarLlistaSentencies(bloc.getSentencies());
        taula.sortirAmbit();
        return garanteixRetorn;
    }

    private boolean analitzarLlistaSentencies(List<SentenciaNode> sentencies) {
        boolean garanteixRetorn = false;
        for (SentenciaNode s : sentencies) {
            if (analitzarSentencia(s)) {
                garanteixRetorn = true;
            }
        }
        return garanteixRetorn;
    }

    // Retorna true si aquesta sentència garanteix l'execució d'un 'return'
    private boolean analitzarSentencia(SentenciaNode s) {
        return switch (s) {
            case DeclaracioNode declaracioNode -> {
                analitzarDeclaracio(declaracioNode);
                yield false;
            }
            case AssignacioNode assignacioNode -> {
                analitzarAssignacio(assignacioNode);
                yield false;
            }
            case IncrementDecrementNode incrementDecrementNode -> {
                analitzarIncrementDecrement(incrementDecrementNode);
                yield false;
            }
            case CondicionalNode condicionalNode -> analitzarCondicional(condicionalNode);
            case WhileNode whileNode -> {
                analitzarWhile(whileNode);
                yield false;
            }
            case ForInNode forInNode -> {
                analitzarForIn(forInNode);
                yield false;
            }
            case CridaSentenciaNode cridaSentenciaNode -> {
                analitzarCridaSentencia(cridaSentenciaNode);
                yield false;
            }
            case AppendNode appendNode -> {
                analitzarAppend(appendNode);
                yield false;
            }
            case PrintNode printNode -> {
                analitzarPrint(printNode);
                yield false;
            }
            case RetornNode retornNode -> {
                analitzarRetorn(retornNode);
                yield true;
            }
            default -> false;
        };
    }

    // --- Comprovació de declaracions i ombrat ---

    private boolean comprovarNovaDeclaracio(String nom, int linia, int columna) {
        SimbolVariable mateixAmbit = taula.cercarEnAmbitActual(nom);
        if (mateixAmbit != null) {
            String detall = mateixAmbit.esParametre() ? "com a paràmetre" : "en aquest mateix àmbit";
            error(linia, columna,
                    "L'identificador '" + nom + "' ja està declarat " + detall + " (línia " + mateixAmbit.getLinia() + ".");
            return false;
        }
        SimbolVariable exterior = taula.cercarVariable(nom);
        if (exterior != null) {
            error(linia, columna,
                    "No es permet fer ombrat de la variable '" + nom + "' declarada a un bloc exterior (línia "
                            + exterior.getLinia() + ".");
            return false;
        }
        return true;
    }

    private void analitzarDeclaracio(DeclaracioNode node) {
        // Avaluam primer l'inicialitzador amb el tipus declarat com a context (per a [])
        if (node.teInicialitzador()) {
            TipusDada tipusInit = analitzarExpressio(node.getInicialitzador(), node.getTipus());
            if (!tipusInit.esError() && !esCompatible(node.getTipus(), tipusInit)) {
                error(node.getLinia(), node.getColumna(),
                        "Incompatibilitat de tipus a la declaració de '" + node.getNom()
                                + "': s'esperava '" + node.getTipus() + "', però s'ha trobat '" + tipusInit + "'.");
            }
        }
        // Si la declaració és vàlida, l'afegim a la taula de símbols i guardam el símbol al node per a ús posterior
        if (comprovarNovaDeclaracio(node.getNom(), node.getLinia(), node.getColumna())) {
            SimbolVariable sim = taula.inserirVariable(node.getNom(), node.getTipus(), node.esConstant(), false,
                    node.getLinia(), node.getColumna());
            node.setSimbol(sim);
        }
    }

    // --- Assignacions i modificadors ---

    private void analitzarAssignacio(AssignacioNode node) {
        AccesVariableNode desti = node.getDesti();
        SimbolVariable sim = taula.cercarVariable(desti.getNom());
        TipusDada tipusDesti = analitzarAccesVariable(desti);

        if (sim != null && sim.esConstant()) {
            error(node.getLinia(), node.getColumna(),
                    "No es pot modificar la constant '" + sim.getNom() + "'.");
        }

        TipusDada tipusValor = analitzarExpressio(node.getValor(), tipusDesti.esError() ? null : tipusDesti);

        if (tipusDesti.esError() || tipusValor.esError()) {
            return;
        }

        if ("=".equals(node.getOperador())) {
            if (!esCompatible(tipusDesti, tipusValor)) {
                error(node.getLinia(), node.getColumna(),
                        "Incompatibilitat de tipus a l'assignació: no es pot assignar '" + tipusValor
                                + "' a '" + tipusDesti + "'.");
            }
        } else {
            // += i -= operen exclusivament sobre enters
            if (!tipusDesti.equals(TipusDada.INT) || !tipusValor.equals(TipusDada.INT)) {
                error(node.getLinia(), node.getColumna(),
                        "L'operador '" + node.getOperador() + "' requereix operands de tipus 'int'. Trobats: '"
                                + tipusDesti + "' i '" + tipusValor + "'.");
            }
        }
    }

    private void analitzarIncrementDecrement(IncrementDecrementNode node) {
        AccesVariableNode desti = node.getDesti();
        SimbolVariable sim = taula.cercarVariable(desti.getNom());
        TipusDada tipusDesti = analitzarAccesVariable(desti);

        if (sim != null && sim.esConstant()) {
            error(node.getLinia(), node.getColumna(),
                    "No es pot aplicar '" + node.getOperador() + "' a la constant '" + sim.getNom() + "'.");
        }

        if (!tipusDesti.esError() && !tipusDesti.equals(TipusDada.INT)) {
            error(node.getLinia(), node.getColumna(),
                    "L'operador '" + node.getOperador() + "' requereix un operand de tipus 'int'. Trobat: '"
                            + tipusDesti + "'.");
        }
    }

    // --- Control de flux ---

    private boolean analitzarCondicional(CondicionalNode node) {
        TipusDada tipusCond = analitzarExpressio(node.getCondicio(), null);
        if (!tipusCond.esError() && !tipusCond.equals(TipusDada.BOOL)) {
            error(node.getCondicio().getLinia(), node.getCondicio().getColumna(),
                    "La condició d'un 'if' ha de ser de tipus 'bool'. Trobat: '" + tipusCond + "'.");
        }

        boolean retornaIf = analitzarBloc(node.getBlocIf(), "if");
        boolean retornaElse = false;
        if (node.teElse()) {
            retornaElse = analitzarBloc(node.getBlocElse(), "else");
        }
        return node.teElse() && retornaIf && retornaElse;
    }

    private void analitzarWhile(WhileNode node) {
        TipusDada tipusCond = analitzarExpressio(node.getCondicio(), null);
        if (!tipusCond.esError() && !tipusCond.equals(TipusDada.BOOL)) {
            error(node.getCondicio().getLinia(), node.getCondicio().getColumna(),
                    "La condició d'un 'while' ha de ser de tipus 'bool'. Trobat: '" + tipusCond + "'.");
        }
        analitzarBloc(node.getCos(), "while");
    }

    private void analitzarForIn(ForInNode node) {
        TipusDada tipusIter = analitzarExpressio(node.getIterable(), null);

        if (!tipusIter.esError()) {
            if (!tipusIter.esLlista()) {
                error(node.getIterable().getLinia(), node.getIterable().getColumna(),
                        "L'expressió d'un bucle 'for-in' ha de ser una llista. Trobat: '" + tipusIter + "'.");
            } else {
                TipusDada tipusElem = tipusIter.tipusElement();
                if (!tipusElem.equals(node.getTipusVariable())) {
                    error(node.getLinia(), node.getColumna(),
                            "La variable de control '" + node.getNomVariable() + "' és de tipus '"
                                    + node.getTipusVariable() + "', però els elements de la llista són de tipus '"
                                    + tipusElem + "'.");
                }
            }
        }

        taula.entrarAmbit("for-in");
        // Si la declaració és vàlida, l'afegim a la taula de símbols i guardam el símbol al node per a ús posterior
        if (comprovarNovaDeclaracio(node.getNomVariable(), node.getLinia(), node.getColumna())) {
            SimbolVariable sim = taula.inserirVariable(node.getNomVariable(), node.getTipusVariable(), false, false,
                    node.getLinia(), node.getColumna());
            node.setSimbol(sim);
        }
        if (node.getCos() != null) {
            analitzarLlistaSentencies(node.getCos().getSentencies());
        }
        taula.sortirAmbit();
    }

    // --- Crides, append, print i return ---

    private SimbolSubprograma validarCrida(String nom, List<ExpressioNode> arguments, int linia, int columna) {
        SimbolSubprograma sub = taula.cercarSubprograma(nom);
        if (sub == null) {
            error(linia, columna, "Subprograma no declarat: '" + nom + "'.");
            // Analitzam igualment els arguments per detectar possibles errors interns
            for (ExpressioNode arg : arguments) {
                analitzarExpressio(arg, null);
            }
            return null;
        }

        List<TipusDada> esperats = sub.getTipusParametres();
        if (arguments.size() != esperats.size()) {
            error(linia, columna,
                    "Nombre incorrecte d'arguments a la crida a '" + nom + "': s'esperaven "
                            + esperats.size() + ", però se n'han passat " + arguments.size() + ".");
        }

        int numAComprovar = Math.min(arguments.size(), esperats.size());
        for (int i = 0; i < numAComprovar; i++) {
            TipusDada esperat = esperats.get(i);
            ExpressioNode arg = arguments.get(i);
            TipusDada real = analitzarExpressio(arg, esperat);
            if (!real.esError() && !esCompatible(esperat, real)) {
                error(arg.getLinia(), arg.getColumna(),
                        "Argument " + (i + 1) + " incompatible a la crida a '" + nom + "': s'esperava '"
                                + esperat + "', trobat '" + real + "'.");
            }
        }
        for (int i = numAComprovar; i < arguments.size(); i++) {
            analitzarExpressio(arguments.get(i), null);
        }

        return sub;
    }

    private void analitzarCridaSentencia(CridaSentenciaNode node) {
        validarCrida(node.getNom(), node.getArguments(), node.getLinia(), node.getColumna());
    }

    private void analitzarAppend(AppendNode node) {
        AccesVariableNode obj = node.getObjecte();
        SimbolVariable sim = taula.cercarVariable(obj.getNom());
        TipusDada tipusObj = analitzarAccesVariable(obj);

        if (sim != null && sim.esConstant()) {
            error(node.getLinia(), node.getColumna(),
                    "No es pot aplicar 'append' sobre la constant '" + sim.getNom() + "'.");
        }

        TipusDada tipusElemEsperat = (!tipusObj.esError() && tipusObj.esLlista()) ? tipusObj.tipusElement() : null;
        TipusDada tipusElemReal = analitzarExpressio(node.getElement(), tipusElemEsperat);

        if (tipusObj.esError()) {
            return;
        }
        if (!tipusObj.esLlista()) {
            error(node.getLinia(), node.getColumna(),
                    "El mètode 'append' només es pot aplicar sobre llistes. Trobat: '" + tipusObj + "'.");
            return;
        }
        if (!tipusElemReal.esError() && !esCompatible(tipusElemEsperat, tipusElemReal)) {
            error(node.getElement().getLinia(), node.getElement().getColumna(),
                    "Element incompatible a 'append': s'esperava '" + tipusElemEsperat
                            + "', trobat '" + tipusElemReal + "'.");
        }
    }

    private void analitzarPrint(PrintNode node) {
        for (ExpressioNode arg : node.getArguments()) {
            TipusDada t = analitzarExpressio(arg, null);
            if (!t.esError() && t.esVoid()) {
                error(arg.getLinia(), arg.getColumna(),
                        "No es pot imprimir una expressió sense valor");
            }
        }
    }

    private void analitzarRetorn(RetornNode node) {
        if (subprogramaActual == null) {
            return;
        }

        if (subprogramaActual.esProcediment()) {
            if (node.teValor()) {
                analitzarExpressio(node.getValor(), null);
                error(node.getLinia(), node.getColumna(),
                        "El procediment '" + subprogramaActual.getNom() + "' no pot retornar cap valor.");
            }
        } else {
            TipusDada tipusEsperat = subprogramaActual.getTipusRetorn();
            if (!node.teValor()) {
                error(node.getLinia(), node.getColumna(),
                        "La funció '" + subprogramaActual.getNom() + "' ha de retornar un valor de tipus '"
                                + tipusEsperat + "'.");
            } else {
                TipusDada tipusReal = analitzarExpressio(node.getValor(), tipusEsperat);
                if (!tipusReal.esError() && !esCompatible(tipusEsperat, tipusReal)) {
                    error(node.getLinia(), node.getColumna(),
                            "Tipus de retorn incompatible a '" + subprogramaActual.getNom()
                                    + "': s'esperava '" + tipusEsperat + "', trobat '" + tipusReal + "'.");
                }
            }
        }
    }

    // --- Expressions i inferència de tipus ---

    private TipusDada analitzarExpressio(ExpressioNode expr, TipusDada tipusEsperat) {
        if (expr == null) {
            return TipusDada.ERROR;
        }

        TipusDada resultat;
        // Inferim el tipus de l'expressió segons el seu tipus concret
        switch (expr) {
            case LiteralNode literalNode -> resultat = literalNode.getTipusLiteral();
            case LiteralLlistaNode literalLlistaNode -> resultat = analitzarLiteralLlista(literalLlistaNode, tipusEsperat);
            case AccesVariableNode accesVariableNode -> resultat = analitzarAccesVariable(accesVariableNode);
            case LenNode lenNode -> resultat = analitzarLen(lenNode);
            case OperacioBinariaNode operacioBinariaNode -> resultat = analitzarOperacioBinaria(operacioBinariaNode);
            case OperacioUnariaNode operacioUnariaNode -> resultat = analitzarOperacioUnaria(operacioUnariaNode);
            case CridaFuncioNode cridaFuncioNode -> resultat = analitzarCridaFuncio(cridaFuncioNode);
            case LecturaNode lecturaNode -> resultat = lecturaNode.getTipusLectura();
            default -> resultat = TipusDada.ERROR;
        }

        expr.setTipusInferit(resultat);
        return resultat;
    }

    private TipusDada analitzarLiteralLlista(LiteralLlistaNode node, TipusDada tipusEsperat) {
        if (node.esBuida()) {
            if (tipusEsperat != null && tipusEsperat.esLlista()) {
                return tipusEsperat;
            }
            error(node.getLinia(), node.getColumna(),
                    "El literal de llista buida '[]' només és vàlid quan el context determina el seu tipus.");
            return TipusDada.ERROR;
        }

        TipusDada tipusElemEsperat = (tipusEsperat != null && tipusEsperat.esLlista())
                ? tipusEsperat.tipusElement()
                : null;

        TipusDada tipusElemInferit = null;
        boolean hiHaError = false;

        for (ExpressioNode elem : node.getElements()) {
            TipusDada t = analitzarExpressio(elem, tipusElemEsperat);
            if (t.esError()) {
                hiHaError = true;
                continue;
            }
            if (tipusElemInferit == null) {
                tipusElemInferit = t;
            } else if (!esCompatible(tipusElemInferit, t)) {
                error(elem.getLinia(), elem.getColumna(),
                        "Tots els elements d'una llista han de ser del mateix tipus (s'esperava '"
                                + tipusElemInferit + "', trobat '" + t + "'.");
                hiHaError = true;
            }
        }

        if (hiHaError || tipusElemInferit == null) {
            return TipusDada.ERROR;
        }
        return tipusElemInferit.ambDimensioExtra();
    }

    private TipusDada analitzarAccesVariable(AccesVariableNode node) {
        SimbolVariable sim = taula.cercarVariable(node.getNom());
        if (sim == null) {
            error(node.getLinia(), node.getColumna(),
                    "Variable no declarada: '" + node.getNom() + "'.");
            for (ExpressioNode idx : node.getIndexos()) {
                analitzarExpressio(idx, null);
            }
            node.setTipusInferit(TipusDada.ERROR);
            return TipusDada.ERROR;
        }
        // Guardam el símbol al node per a ús posterior
        node.setSimbol(sim);
        TipusDada tipusActual = sim.getTipus();
        for (ExpressioNode idx : node.getIndexos()) {
            TipusDada tipusIdx = analitzarExpressio(idx, null);
            if (!tipusIdx.esError() && !tipusIdx.equals(TipusDada.INT)) {
                error(idx.getLinia(), idx.getColumna(),
                        "L'índex d'una llista ha de ser de tipus 'int'. Trobat: '" + tipusIdx + "'.");
            }
            if (!tipusActual.esError()) {
                if (!tipusActual.esLlista()) {
                    error(idx.getLinia(), idx.getColumna(),
                            "No es pot indexar un valor de tipus '" + tipusActual + "' a '" + node.getNom() + "'.");
                    tipusActual = TipusDada.ERROR;
                } else {
                    tipusActual = tipusActual.tipusElement();
                }
            }
        }

        node.setTipusInferit(tipusActual);
        return tipusActual;
    }

    private TipusDada analitzarLen(LenNode node) {
        TipusDada tipusObj = analitzarAccesVariable(node.getObjecte());
        if (!tipusObj.esError() && !tipusObj.esLlista()) {
            error(node.getLinia(), node.getColumna(),
                    "El mètode 'len()' només es pot aplicar sobre llistes. Trobat: '" + tipusObj + "'.");
            return TipusDada.ERROR;
        }
        return TipusDada.INT;
    }

    private TipusDada analitzarOperacioBinaria(OperacioBinariaNode node) {
        TipusDada esq = analitzarExpressio(node.getEsquerra(), null);
        TipusDada dre = analitzarExpressio(node.getDreta(), null);

        if (esq.esError() || dre.esError()) {
            return TipusDada.ERROR;
        }

        String op = node.getOperador();
        switch (op) {
            case "+", "-", "*", "/", "%" -> {
                if (!esq.equals(TipusDada.INT) || !dre.equals(TipusDada.INT)) {
                    error(node.getLinia(), node.getColumna(),
                            "L'operador aritmètic '" + op + "' requereix operands de tipus 'int'. Trobat: '"
                                    + esq + "' i '" + dre + "'.");
                    return TipusDada.ERROR;
                }
                return TipusDada.INT;
            }
            case "<", ">", "<=", ">=" -> {
                if (!esq.equals(TipusDada.INT) || !dre.equals(TipusDada.INT)) {
                    error(node.getLinia(), node.getColumna(),
                            "L'operador relacional '" + op + "' requereix operands de tipus 'int'. Trobat: '"
                                    + esq + "' i '" + dre + "'.");
                    return TipusDada.ERROR;
                }
                return TipusDada.BOOL;
            }
            case "==", "!=" -> {
                if (!esq.equals(dre)) {
                    error(node.getLinia(), node.getColumna(),
                            "L'operador '" + op + "' requereix operands del mateix tipus. Trobat: '"
                                    + esq + "' i '" + dre + "'.");
                    return TipusDada.ERROR;
                }
                return TipusDada.BOOL;
            }
            case "&&", "||" -> {
                if (!esq.equals(TipusDada.BOOL) || !dre.equals(TipusDada.BOOL)) {
                    error(node.getLinia(), node.getColumna(),
                            "L'operador lògic '" + op + "' requereix operands de tipus 'bool'. Trobat: '"
                                    + esq + "' i '" + dre + "'.");
                    return TipusDada.ERROR;
                }
                return TipusDada.BOOL;
            }
            default -> {
                return TipusDada.ERROR;
            }
        }
    }

    private TipusDada analitzarOperacioUnaria(OperacioUnariaNode node) {
        TipusDada tipusOp = analitzarExpressio(node.getOperand(), null);
        if (tipusOp.esError()) {
            return TipusDada.ERROR;
        }

        if ("!".equals(node.getOperador())) {
            if (!tipusOp.equals(TipusDada.BOOL)) {
                error(node.getLinia(), node.getColumna(),
                        "L'operador lògic '!' requereix un operand de tipus 'bool'. Trobat: '" + tipusOp + "'.");
                return TipusDada.ERROR;
            }
            return TipusDada.BOOL;
        }

        if ("-".equals(node.getOperador())) {
            if (!tipusOp.equals(TipusDada.INT)) {
                error(node.getLinia(), node.getColumna(),
                        "El menys unari '-' requereix un operand de tipus 'int'. Trobat: '" + tipusOp + "'.");
                return TipusDada.ERROR;
            }
            return TipusDada.INT;
        }

        return TipusDada.ERROR;
    }

    private TipusDada analitzarCridaFuncio(CridaFuncioNode node) {
        SimbolSubprograma sub = validarCrida(node.getNom(), node.getArguments(), node.getLinia(), node.getColumna());
        if (sub == null) {
            return TipusDada.ERROR;
        }
        if (sub.esProcediment()) {
            error(node.getLinia(), node.getColumna(),
                    "El procediment '" + sub.getNom() + "' no retorna cap valor i no es pot utilitzar en una expressió.");
            return TipusDada.ERROR;
        }
        return sub.getTipusRetorn();
    }

    // Comprova compatibilitat de tipus (incloent llista buida [] en context de llista)
    private boolean esCompatible(TipusDada esperat, TipusDada real) {
        if (esperat.equals(real)) {
            return true;
        }
        return esperat.esLlista() && real.esLlistaBuida();
    }
}