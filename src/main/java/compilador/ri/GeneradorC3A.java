package compilador.ri;

import java.util.ArrayList;
import java.util.List;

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
import compilador.ast.PrintNode;
import compilador.ast.ProgramaNode;
import compilador.ast.RetornNode;
import compilador.ast.SentenciaNode;
import compilador.ast.SubprogramaNode;
import compilador.ast.TipusDada;
import compilador.ast.WhileNode;
import compilador.semantic.SimbolSubprograma;
import compilador.semantic.SimbolVariable;
import compilador.semantic.TaulaSimbols;

/*
 Generador de Codi Intermedi de Tres Adreces (C3@) per recorregut explícit de l'AST.
 Part 1: estructura principal, registre de TP/TV, expressions, literals, llistes N-D,
 indexació encadenada, operadors aritmètics/relacionals/lògics, curtcircuit, .len(),
 lectures i crides a funcions.
*/
public class GeneradorC3A {
    // Parell auxiliar (contenidor, índex final) per a escriptures indexades N-D
    private record DestiIndexat(String contenidor, String indexFinal) {}
    private final ProgramaC3A programa;
    private String subprogramaActual;

    public GeneradorC3A() {
        this.programa = new ProgramaC3A();
        this.subprogramaActual = null;
    }

    // Punt d'entrada principal: tradueix tot el programa AST a C3@ i calcula memòria
    public ProgramaC3A generar(ProgramaNode arrel, TaulaSimbols taulaSimbols) {
        // 1. Registram tots els subprogrames d'usuari a TP
        for (SimbolSubprograma sub : taulaSimbols.getSubprogrames()) {
            programa.nouProc(sub);
        }

        // 2. Registram totes les variables, constants i paràmetres d'usuari a TV
        for (SimbolVariable var : taulaSimbols.getHistoricVariables()) {
            programa.registrarVariableUsuari(var);
        }

        // 3. Generam el codi C3@ de cada subprograma
        for (SubprogramaNode sub : arrel.getSubprogrames()) {
            generarSubprograma(sub);
        }

        // 4. Calculam la disposició inicial de memòria a la pila (desp i ocupVL)
        programa.calcularDisposicioMemoria();

        return programa;
    }

    // --- Subprogrames i sentències (es completaran al Pas 6.4) ---

    private void generarSubprograma(SubprogramaNode sub) {
        this.subprogramaActual = sub.getNom();
        EntradaTP proc = programa.getProcediment(sub.getNom());
        programa.genera(OperacioC3A.SKIP, null, null, proc.getEtiquetaInici());
        programa.genera(OperacioC3A.PMB, sub.getNom(), null, null);

        if (sub.getCos() != null) {
            generarBloc(sub.getCos());
        }

        // Retorn implícit per a procediments (void) si no acaben ja en un rtn
        if (sub.esProcediment() && !ultimaInstruccioEsRetorn()) {
            programa.genera(OperacioC3A.RTN, sub.getNom(), null, null);
        }
        this.subprogramaActual = null;
    }

    private boolean ultimaInstruccioEsRetorn() {
        List<InstruccioC3A> insts = programa.getInstruccions();
        if (insts.isEmpty()) {
            return false;
        }
        return insts.get(insts.size() - 1).getOp() == OperacioC3A.RTN;
    }

    private void generarBloc(BlocNode bloc) {
        if (bloc == null) {
            return;
        }
        for (SentenciaNode s : bloc.getSentencies()) {
            generarSentencia(s);
        }
    }

    private void generarSentencia(SentenciaNode s) {
        switch (s) {
            case DeclaracioNode decl -> generarDeclaracio(decl);
            case AssignacioNode assign -> generarAssignacio(assign);
            case IncrementDecrementNode incDec -> generarIncrementDecrement(incDec);
            case CondicionalNode cond -> generarCondicional(cond);
            case WhileNode bucleWhile -> generarWhile(bucleWhile);
            case ForInNode bucleFor -> generarForIn(bucleFor);
            case CridaSentenciaNode crida -> generarCridaSentencia(crida);
            case AppendNode append -> generarAppend(append);
            case PrintNode print -> generarPrint(print);
            case RetornNode retorn -> generarRetorn(retorn);
            default -> throw new IllegalStateException(
                    "Node de sentència no suportat a C3@: " + s.getClass().getSimpleName());
        }
    }

    // --- Declaracions (amb inicialitzador o valor per defecte segons el tipus) ---

    private void generarDeclaracio(DeclaracioNode node) {
        String varId = idVariable(node.getSimbol());
        if (node.teInicialitzador()) {
            String val = generarExpressio(node.getInicialitzador());
            programa.genera(OperacioC3A.COPY, val, null, varId);
            return;
        }

        TipusDada tipus = node.getTipus();
        if (tipus.esLlista()) {
            int midaElem = calcularMidaElement(tipus);
            programa.genera(OperacioC3A.PARAM_S, String.valueOf(midaElem), null, null);
            programa.genera(OperacioC3A.CALL, "list_new", null, varId);
        } else {
            String defecte = switch (tipus.getBase()) {
                case INT, BOOL -> "0";
                case CHAR -> "'\\0'";
                case STR -> "\"\"";
                default -> "0";
            };
            programa.genera(OperacioC3A.COPY, defecte, null, varId);
        }
    }

    // --- Assignacions (=, +=, -=) i increment/decrement (++, --) ---

    // Resol les primeres N-1 dimensions amb IND_VAL i retorna (contenidor, índex final)
    private DestiIndexat resolverDestiIndexat(AccesVariableNode node) {
        String actual = idVariable(node.getSimbol());
        TipusDada tipusActual = node.getSimbol().getTipus();
        List<ExpressioNode> indexos = node.getIndexos();

        for (int i = 0; i < indexos.size() - 1; i++) {
            String idx = generarExpressio(indexos.get(i));
            tipusActual = tipusActual.tipusElement();
            String temp = programa.novaVar(subprogramaActual, tipusActual);
            programa.genera(OperacioC3A.IND_VAL, actual, idx, temp);
            actual = temp;
        }

        String idxFinal = generarExpressio(indexos.get(indexos.size() - 1));
        return new DestiIndexat(actual, idxFinal);
    }

    private void generarAssignacio(AssignacioNode node) {
        AccesVariableNode desti = node.getDesti();
        String op = node.getOperador();

        if (!desti.teIndexos()) {
            String varId = idVariable(desti.getSimbol());
            String val = generarExpressio(node.getValor());
            if ("=".equals(op)) {
                programa.genera(OperacioC3A.COPY, val, null, varId);
            } else {
                OperacioC3A opArit = "+=".equals(op) ? OperacioC3A.ADD : OperacioC3A.SUB;
                String temp = programa.novaVar(subprogramaActual, TipusDada.INT);
                programa.genera(opArit, varId, val, temp);
                programa.genera(OperacioC3A.COPY, temp, null, varId);
            }
            return;
        }

        // Accés indexat N-D (ex: list[2] = 10; o matrix[1][1] += 5;)
        DestiIndexat d = resolverDestiIndexat(desti);
        String val = generarExpressio(node.getValor());
        if ("=".equals(op)) {
            programa.genera(OperacioC3A.IND_ASS, d.indexFinal(), val, d.contenidor());
        } else {
            OperacioC3A opArit = "+=".equals(op) ? OperacioC3A.ADD : OperacioC3A.SUB;
            String valorActual = programa.novaVar(subprogramaActual, TipusDada.INT);
            programa.genera(OperacioC3A.IND_VAL, d.contenidor(), d.indexFinal(), valorActual);
            String nouValor = programa.novaVar(subprogramaActual, TipusDada.INT);
            programa.genera(opArit, valorActual, val, nouValor);
            programa.genera(OperacioC3A.IND_ASS, d.indexFinal(), nouValor, d.contenidor());
        }
    }

    private void generarIncrementDecrement(IncrementDecrementNode node) {
        AccesVariableNode desti = node.getDesti();
        OperacioC3A opArit = "++".equals(node.getOperador()) ? OperacioC3A.ADD : OperacioC3A.SUB;

        if (!desti.teIndexos()) {
            String varId = idVariable(desti.getSimbol());
            String temp = programa.novaVar(subprogramaActual, TipusDada.INT);
            programa.genera(opArit, varId, "1", temp);
            programa.genera(OperacioC3A.COPY, temp, null, varId);
            return;
        }

        DestiIndexat d = resolverDestiIndexat(desti);
        String valorActual = programa.novaVar(subprogramaActual, TipusDada.INT);
        programa.genera(OperacioC3A.IND_VAL, d.contenidor(), d.indexFinal(), valorActual);
        String nouValor = programa.novaVar(subprogramaActual, TipusDada.INT);
        programa.genera(opArit, valorActual, "1", nouValor);
        programa.genera(OperacioC3A.IND_ASS, d.indexFinal(), nouValor, d.contenidor());
    }

    // --- Estructures de control de flux (if/else, while, for-in) ---

    private void generarCondicional(CondicionalNode node) {
        String etiqCert = programa.novaEtiqueta();
        String etiqFi = programa.novaEtiqueta();

        if (!node.teElse()) {
            generarCondicio(node.getCondicio(), etiqCert, etiqFi);
            programa.genera(OperacioC3A.SKIP, null, null, etiqCert);
            generarBloc(node.getBlocIf());
            programa.genera(OperacioC3A.SKIP, null, null, etiqFi);
        } else {
            String etiqFals = programa.novaEtiqueta();
            generarCondicio(node.getCondicio(), etiqCert, etiqFals);
            programa.genera(OperacioC3A.SKIP, null, null, etiqCert);
            generarBloc(node.getBlocIf());
            programa.genera(OperacioC3A.GOTO, null, null, etiqFi);
            programa.genera(OperacioC3A.SKIP, null, null, etiqFals);
            generarBloc(node.getBlocElse());
            programa.genera(OperacioC3A.SKIP, null, null, etiqFi);
        }
    }

    private void generarWhile(WhileNode node) {
        String etiqInici = programa.novaEtiqueta();
        String etiqCos = programa.novaEtiqueta();
        String etiqFi = programa.novaEtiqueta();

        programa.genera(OperacioC3A.SKIP, null, null, etiqInici);
        generarCondicio(node.getCondicio(), etiqCos, etiqFi);
        programa.genera(OperacioC3A.SKIP, null, null, etiqCos);
        generarBloc(node.getCos());
        programa.genera(OperacioC3A.GOTO, null, null, etiqInici);
        programa.genera(OperacioC3A.SKIP, null, null, etiqFi);
    }

    private void generarForIn(ForInNode node) {
        // Traduïm 'for T elem in llista' a un bucle indexat 0 .. len-1
        String llista = generarExpressio(node.getIterable());
        String varElem = idVariable(node.getSimbol());

        String tempLen = programa.novaVar(subprogramaActual, TipusDada.INT);
        programa.genera(OperacioC3A.PARAM_S, llista, null, null);
        programa.genera(OperacioC3A.CALL, "list_len", null, tempLen);

        String tempIdx = programa.novaVar(subprogramaActual, TipusDada.INT);
        programa.genera(OperacioC3A.COPY, "0", null, tempIdx);

        String etiqInici = programa.novaEtiqueta();
        String etiqCos = programa.novaEtiqueta();
        String etiqFi = programa.novaEtiqueta();

        programa.genera(OperacioC3A.SKIP, null, null, etiqInici);
        programa.genera(OperacioC3A.IF_LT, tempIdx, tempLen, etiqCos);
        programa.genera(OperacioC3A.GOTO, null, null, etiqFi);

        programa.genera(OperacioC3A.SKIP, null, null, etiqCos);
        programa.genera(OperacioC3A.IND_VAL, llista, tempIdx, varElem);
        generarBloc(node.getCos());

        String tempSeguent = programa.novaVar(subprogramaActual, TipusDada.INT);
        programa.genera(OperacioC3A.ADD, tempIdx, "1", tempSeguent);
        programa.genera(OperacioC3A.COPY, tempSeguent, null, tempIdx);
        programa.genera(OperacioC3A.GOTO, null, null, etiqInici);

        programa.genera(OperacioC3A.SKIP, null, null, etiqFi);
    }

    // --- Crides sentència, append, print/println i return ---

    private void generarCridaSentencia(CridaSentenciaNode node) {
        List<String> valorsArgs = new ArrayList<>();
        for (ExpressioNode arg : node.getArguments()) {
            valorsArgs.add(generarExpressio(arg));
        }
        for (String val : valorsArgs) {
            programa.genera(OperacioC3A.PARAM_S, val, null, null);
        }

        EntradaTP proc = programa.getProcediment(node.getNom());
        if (proc != null && proc.esFuncio()) {
            String descartat = programa.novaVar(subprogramaActual, proc.getTipusRetorn());
            programa.genera(OperacioC3A.CALL, node.getNom(), null, descartat);
        } else {
            programa.genera(OperacioC3A.CALL, node.getNom(), null, null);
        }
    }

    private void generarAppend(AppendNode node) {
        String llista = generarAccesLectura(node.getObjecte());
        String valor = generarExpressio(node.getElement());
        programa.genera(OperacioC3A.PARAM_S, llista, null, null);
        programa.genera(OperacioC3A.PARAM_S, valor, null, null);
        programa.genera(OperacioC3A.CALL, "list_append", null, null);
    }

    private void generarPrint(PrintNode node) {
        for (ExpressioNode arg : node.getArguments()) {
            String valor = generarExpressio(arg);
            String rutina = rutinaPrintPerTipus(arg.getTipusInferit());
            programa.genera(OperacioC3A.PARAM_S, valor, null, null);
            programa.genera(OperacioC3A.CALL, rutina, null, null);
        }
        if (node.esAmbSaltLinia()) {
            programa.genera(OperacioC3A.CALL, "print_ln", null, null);
        }
    }

    private String rutinaPrintPerTipus(TipusDada tipus) {
        if (tipus == null) {
            return "print_int";
        }
        if (tipus.esLlista()) {
            return "print_list";
        }
        return switch (tipus.getBase()) {
            case INT -> "print_int";
            case BOOL -> "print_bool";
            case CHAR -> "print_char";
            case STR -> "print_str";
            default -> "print_int";
        };
    }

    private void generarRetorn(RetornNode node) {
        if (node.teValor()) {
            String valor = generarExpressio(node.getValor());
            programa.genera(OperacioC3A.RTN, subprogramaActual, valor, null);
        } else {
            programa.genera(OperacioC3A.RTN, subprogramaActual, null, null);
        }
    }

    // =========================================================================
    // GENERACIÓ D'EXPRESSIONS (retorna l'operand: variable, temporal o literal)
    // =========================================================================
    // Esto es muy similar al semantico brother
    protected String generarExpressio(ExpressioNode expr) {
        return switch (expr) {
            case LiteralNode lit -> generarLiteral(lit);
            case LiteralLlistaNode llista -> generarLiteralLlista(llista);
            case AccesVariableNode acces -> generarAccesLectura(acces);
            case OperacioUnariaNode un -> generarOperacioUnaria(un);
            case OperacioBinariaNode bin -> generarOperacioBinaria(bin);
            case CridaFuncioNode crida -> generarCridaFuncio(crida);
            case LenNode len -> generarLen(len);
            case LecturaNode lect -> generarLectura(lect);
            default -> throw new IllegalStateException(
                    "Node d'expressió no suportat a C3@: " + expr.getClass().getSimpleName());
        };
    }

    // --- Literals primitius ---

    private String generarLiteral(LiteralNode lit) {
        TipusDada tipus = lit.getTipusLiteral();
        Object valor = lit.getValor();

        if (tipus.equals(TipusDada.INT)) {
            return String.valueOf(valor);
        }
        if (tipus.equals(TipusDada.BOOL)) {
            return Boolean.TRUE.equals(valor) ? "-1" : "0";
        }
        if (tipus.equals(TipusDada.CHAR)) {
            return formatarCaracter((Character) valor);
        }
        if (tipus.equals(TipusDada.STR)) {
            return formatarCadena((String) valor);
        }
        return String.valueOf(valor);
    }

    private String formatarCaracter(char c) {
        return "'" + escaparText(String.valueOf(c), '\'') + "'";
    }

    private String formatarCadena(String s) {
        return "\"" + escaparText(s, '"') + "\"";
    }
    
    private String escaparText(String text, char delimitador) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\0' -> sb.append("\\0");
                default -> {
                    if (c == delimitador) {
                        sb.append('\\').append(delimitador);
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    // --- Literals de llista i matriu d'N dimensions ---

    private String generarLiteralLlista(LiteralLlistaNode node) {
        TipusDada tipusLlista = node.getTipusInferit();
        int midaElem = calcularMidaElement(tipusLlista);

        // Cream una llista buida al heap indicant la mida en bytes de cada element
        String tempLlista = programa.novaVar(subprogramaActual, tipusLlista);
        programa.genera(OperacioC3A.PARAM_S, String.valueOf(midaElem), null, null);
        programa.genera(OperacioC3A.CALL, "list_new", null, tempLlista);

        // Inserim cada element (recursiu si són subllistes d'una matriu N-D)
        for (ExpressioNode elem : node.getElements()) {
            String valElem = generarExpressio(elem);
            // Passam la llista i l'element com a paràmetres a list_append
            programa.genera(OperacioC3A.PARAM_S, tempLlista, null, null);
            programa.genera(OperacioC3A.PARAM_S, valElem, null, null);
            programa.genera(OperacioC3A.CALL, "list_append", null, null);
        }

        return tempLlista;
    }
    
    protected int calcularMidaElement(TipusDada tipusLlista) {
        if (tipusLlista == null || !tipusLlista.esLlista()) {
            return 4;
        }
        TipusDada tipusElem = tipusLlista.tipusElement();
        return tipusElem.esLlista() ? 4 : tipusElem.getBase().getMidaBytes();
    }

    // --- Accés a variables i indexació N-D (lectura R-value) ---

    protected String generarAccesLectura(AccesVariableNode node) {
        String actual = idVariable(node.getSimbol());
        if (!node.teIndexos()) {
            return actual;
        }

        // Encadenam IND_VAL per a cada dimensió: llista[i], matriu[i][j], cub[i][j][k]...
        TipusDada tipusActual = node.getSimbol().getTipus();
        for (ExpressioNode idxExpr : node.getIndexos()) {
            String idx = generarExpressio(idxExpr);
            tipusActual = tipusActual.tipusElement();
            String temp = programa.novaVar(subprogramaActual, tipusActual);
            programa.genera(OperacioC3A.IND_VAL, actual, idx, temp);
            actual = temp;
        }
        return actual;
    }

    protected String idVariable(SimbolVariable sim) {
        return "v" + sim.getId();
    }

    // --- Operacions unàries (-, !) ---

    private String generarOperacioUnaria(OperacioUnariaNode node) {
        if ("-".equals(node.getOperador())) {
            String val = generarExpressio(node.getOperand());
            String res = programa.novaVar(subprogramaActual, TipusDada.INT);
            programa.genera(OperacioC3A.NEG, val, null, res);
            return res;
        }
        // Negació lògica (!): s'avalua com a valor booleà (0 o -1) via curtcircuit
        return generarValorBoolea(node);
    }

    // --- Operacions binàries (aritmètiques, relacionals i lògiques) ---

    private String generarOperacioBinaria(OperacioBinariaNode node) {
        String op = node.getOperador();
        return switch (op) {
            case "+", "-", "*", "/", "%" -> {
                String esq = generarExpressio(node.getEsquerra());
                String dre = generarExpressio(node.getDreta());
                String res = programa.novaVar(subprogramaActual, TipusDada.INT);
                programa.genera(opAritmetica(op), esq, dre, res);
                yield res;
            }
            // Relacionals i lògiques avaluades com a valor (ex: bool b = a > 5 && y;)
            case "==", "!=", "<", "<=", ">", ">=", "&&", "||" -> generarValorBoolea(node);
            default -> throw new IllegalStateException("Operador binari desconegut: " + op);
        };
    }

    private OperacioC3A opAritmetica(String op) {
        return switch (op) {
            case "+" -> OperacioC3A.ADD;
            case "-" -> OperacioC3A.SUB;
            case "*" -> OperacioC3A.PROD;
            case "/" -> OperacioC3A.DIV;
            case "%" -> OperacioC3A.MOD;
            default -> throw new IllegalStateException("Operador aritmètic desconegut: " + op);
        };
    }

    private OperacioC3A opRelacional(String op) {
        return switch (op) {
            case "<" -> OperacioC3A.IF_LT;
            case "<=" -> OperacioC3A.IF_LE;
            case "==" -> OperacioC3A.IF_EQ;
            case "!=" -> OperacioC3A.IF_NE;
            case ">=" -> OperacioC3A.IF_GE;
            case ">" -> OperacioC3A.IF_GT;
            default -> throw new IllegalStateException("Operador relacional desconegut: " + op);
        };
    }

    // Materialitza una expressió booleana en un temporal amb valor -1 (cert) o 0 (fals)
    private String generarValorBoolea(ExpressioNode expr) {
        String etiqCert = programa.novaEtiqueta();
        String etiqFals = programa.novaEtiqueta();
        String etiqFi = programa.novaEtiqueta();
        String res = programa.novaVar(subprogramaActual, TipusDada.BOOL);

        generarCondicio(expr, etiqCert, etiqFals);

        programa.genera(OperacioC3A.SKIP, null, null, etiqCert);
        programa.genera(OperacioC3A.COPY, "-1", null, res);
        programa.genera(OperacioC3A.GOTO, null, null, etiqFi);

        programa.genera(OperacioC3A.SKIP, null, null, etiqFals);
        programa.genera(OperacioC3A.COPY, "0", null, res);

        programa.genera(OperacioC3A.SKIP, null, null, etiqFi);
        return res;
    }

    // --- Avaluació de condicions en curtcircuit sobre l'AST ---

    protected void generarCondicio(ExpressioNode expr, String etiqCert, String etiqFals) {
        if (expr instanceof LiteralNode lit && lit.getTipusLiteral().equals(TipusDada.BOOL)) {
            String desti = Boolean.TRUE.equals(lit.getValor()) ? etiqCert : etiqFals;
            programa.genera(OperacioC3A.GOTO, null, null, desti);
            return;
        }

        if (expr instanceof OperacioUnariaNode un && "!".equals(un.getOperador())) {
            // Invertim les etiquetes de salt sense generar instruccions extra
            generarCondicio(un.getOperand(), etiqFals, etiqCert);
            return;
        }

        if (expr instanceof OperacioBinariaNode bin) {
            String op = bin.getOperador();
            if ("&&".equals(op)) {
                String etiqSegon = programa.novaEtiqueta();
                generarCondicio(bin.getEsquerra(), etiqSegon, etiqFals);
                programa.genera(OperacioC3A.SKIP, null, null, etiqSegon);
                generarCondicio(bin.getDreta(), etiqCert, etiqFals);
                return;
            }
            if ("||".equals(op)) {
                String etiqSegon = programa.novaEtiqueta();
                generarCondicio(bin.getEsquerra(), etiqCert, etiqSegon);
                programa.genera(OperacioC3A.SKIP, null, null, etiqSegon);
                generarCondicio(bin.getDreta(), etiqCert, etiqFals);
                return;
            }
            if (esOperadorRelacional(op)) {
                String esq = generarExpressio(bin.getEsquerra());
                String dre = generarExpressio(bin.getDreta());
                programa.genera(opRelacional(op), esq, dre, etiqCert);
                programa.genera(OperacioC3A.GOTO, null, null, etiqFals);
                return;
            }
        }

        // Qualsevol altra expressió booleana (variable, crida, accés a llista, readBool...)
        String val = generarExpressio(expr);
        programa.genera(OperacioC3A.IF_NE, val, "0", etiqCert);
        programa.genera(OperacioC3A.GOTO, null, null, etiqFals);
    }

    private boolean esOperadorRelacional(String op) {
        return "==".equals(op) || "!=".equals(op) || "<".equals(op)
                || "<=".equals(op) || ">".equals(op) || ">=".equals(op);
    }

    // --- Crides a funcions, .len() i funcions de lectura ---

    private String generarCridaFuncio(CridaFuncioNode node) {
        // Avaluam primer tots els arguments abans d'emetre param_s (evita mescles en crides niades)
        List<String> valorsArgs = new ArrayList<>();
        for (ExpressioNode arg : node.getArguments()) {
            valorsArgs.add(generarExpressio(arg));
        }
        for (String val : valorsArgs) {
            programa.genera(OperacioC3A.PARAM_S, val, null, null);
        }

        String res = programa.novaVar(subprogramaActual, node.getTipusInferit());
        programa.genera(OperacioC3A.CALL, node.getNom(), null, res);
        return res;
    }

    private String generarLen(LenNode node) {
        String llista = generarAccesLectura(node.getObjecte());
        String res = programa.novaVar(subprogramaActual, TipusDada.INT);
        programa.genera(OperacioC3A.PARAM_S, llista, null, null);
        programa.genera(OperacioC3A.CALL, "list_len", null, res);
        return res;
    }

    private String generarLectura(LecturaNode node) {
        String rutina = switch (node.getNomFuncio()) {
            case "readInt" -> "read_int";
            case "readBool" -> "read_bool";
            case "readChar" -> "read_char";
            case "readStr" -> "read_str";
            default -> throw new IllegalStateException("Funció de lectura desconeguda: " + node.getNomFuncio());
        };
        String res = programa.novaVar(subprogramaActual, node.getTipusLectura());
        programa.genera(OperacioC3A.CALL, rutina, null, res);
        return res;
    }
}