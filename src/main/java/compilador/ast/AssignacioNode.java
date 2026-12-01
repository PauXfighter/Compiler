package compilador.ast;

import java.util.ArrayList;
import java.util.List;

// Node per a assignacions per a qualsevol tipus de variable

public class AssignacioNode extends SentenciaNode {
    private final AccesVariableNode desti;
    private final String operador;
    private final ExpressioNode valor;

    public AssignacioNode(AccesVariableNode desti, String operador, ExpressioNode valor, int linia, int columna) {
        super(linia, columna);
        this.desti = desti;
        this.operador = operador;
        this.valor = valor;
    }

    public AccesVariableNode getDesti() {
        return desti;
    }

    public String getOperador() {
        return operador;
    }

    public ExpressioNode getValor() {
        return valor;
    }

    @Override
    public String getEtiqueta() {
        return "ASSIGN(" + operador + ")";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (desti != null) fills.add(desti);
        if (valor != null) fills.add(valor);
        return fills;
    }
}