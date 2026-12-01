package compilador.ast;

import java.util.ArrayList;
import java.util.List;

//Node per operacions d'increment i decrement

public class IncrementDecrementNode extends SentenciaNode {
    private final AccesVariableNode desti;
    private final String operador;
    private final boolean esPrefix;

    public IncrementDecrementNode(AccesVariableNode desti, String operador, boolean esPrefix, int linia, int columna) {
        super(linia, columna);
        this.desti = desti;
        this.operador = operador;
        this.esPrefix = esPrefix;
    }

    public AccesVariableNode getDesti() {
        return desti;
    }

    public String getOperador() {
        return operador;
    }

    public boolean esPrefix() {
        return esPrefix;
    }

    @Override
    public String getEtiqueta() {
        String mode = esPrefix ? "PREFIX" : "POSTFIX";
        return mode + "(" + operador + ")";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (desti != null) fills.add(desti);
        return fills;
    }
}