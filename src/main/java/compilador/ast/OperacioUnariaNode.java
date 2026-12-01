package compilador.ast;

import java.util.ArrayList;
import java.util.List;

// Node per a la negació lògica (!) i menys unari (-).

public class OperacioUnariaNode extends ExpressioNode {
    private final String operador;
    private final ExpressioNode operand;

    public OperacioUnariaNode(String operador, ExpressioNode operand, int linia, int columna) {
        super(linia, columna);
        this.operador = operador;
        this.operand = operand;
    }

    public String getOperador() {
        return operador;
    }

    public ExpressioNode getOperand() {
        return operand;
    }

    @Override
    public String getEtiqueta() {
        return "UNARI(" + operador + ")";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (operand != null) fills.add(operand);
        return fills;
    }
}