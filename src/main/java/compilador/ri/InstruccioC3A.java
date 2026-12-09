package compilador.ri;

// Representa una instrucció de Codi de Tres Adreces (operacio, arg1, arg2, desti).

public class InstruccioC3A {
    private final OperacioC3A op;
    private final String arg1;
    private final String arg2;
    private final String desti;

    public InstruccioC3A(OperacioC3A op, String arg1, String arg2, String desti) {
        this.op = op;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.desti = desti;
    }

    public OperacioC3A getOp() {
        return op;
    }

    public String getArg1() {
        return arg1;
    }

    public String getArg2() {
        return arg2;
    }

    public String getDesti() {
        return desti;
    }

    // Per representar la instrucció en forma (op, arg1, arg2, desti)
    public String toQuadrupla() {
        return String.format("(%-7s, %-12s, %-12s, %-12s)",
                op,
                arg1 != null ? arg1 : "-",
                arg2 != null ? arg2 : "-",
                desti != null ? desti : "-");
    }

    // Representació llegible en notació estàndard
    @Override
    public String toString() {
        return switch (op) {
            case SKIP -> desti + ": skip";
            case COPY -> "    " + desti + " = " + arg1;
            case ADD -> "    " + desti + " = " + arg1 + " + " + arg2;
            case SUB -> "    " + desti + " = " + arg1 + " - " + arg2;
            case PROD -> "    " + desti + " = " + arg1 + " * " + arg2;
            case DIV -> "    " + desti + " = " + arg1 + " / " + arg2;
            case MOD -> "    " + desti + " = " + arg1 + " % " + arg2;
            case NEG -> "    " + desti + " = -" + arg1;
            case AND -> "    " + desti + " = " + arg1 + " and " + arg2;
            case OR -> "    " + desti + " = " + arg1 + " or " + arg2;
            case NOT -> "    " + desti + " = not " + arg1;
            case IND_VAL -> "    " + desti + " = " + arg1 + "[" + arg2 + "]";
            case IND_ASS -> "    " + desti + "[" + arg1 + "] = " + arg2;
            case GOTO -> "    goto " + desti;
            case IF_LT -> "    if " + arg1 + " < " + arg2 + " goto " + desti;
            case IF_LE -> "    if " + arg1 + " <= " + arg2 + " goto " + desti;
            case IF_EQ -> "    if " + arg1 + " == " + arg2 + " goto " + desti;
            case IF_NE -> "    if " + arg1 + " != " + arg2 + " goto " + desti;
            case IF_GE -> "    if " + arg1 + " >= " + arg2 + " goto " + desti;
            case IF_GT -> "    if " + arg1 + " > " + arg2 + " goto " + desti;
            case PMB -> "    pmb " + arg1;
            case PARAM_S -> "    param_s " + arg1;
            case CALL -> (desti != null)
                    ? "    " + desti + " = call " + arg1
                    : "    call " + arg1;
            case RTN -> (arg2 != null)
                    ? "    rtn " + arg1 + ", " + arg2
                    : "    rtn " + arg1;
        };
    }
}