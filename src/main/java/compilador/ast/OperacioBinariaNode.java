package compilador.ast;

import java.util.ArrayList;
import java.util.List;

// Node per a operacions aritmètiques (+, -, *, /, %), relacionals (==, !=, <, >, <=, >=) i lògiques (&&, ||).
public class OperacioBinariaNode extends ExpressioNode {
    private final String operador;
    private final ExpressioNode esquerra;
    private final ExpressioNode dreta;

    public OperacioBinariaNode(String operador, ExpressioNode esquerra, ExpressioNode dreta, int linia, int columna) {
        super(linia, columna);
        this.operador = operador;
        this.esquerra = esquerra;
        this.dreta = dreta;
    }

    public String getOperador() {
        return operador;
    }

    public ExpressioNode getEsquerra() {
        return esquerra;
    }

    public ExpressioNode getDreta() {
        return dreta;
    }

    @Override
    public String getEtiqueta() {
        return "OP(" + operador + ")";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (esquerra != null) fills.add(esquerra);
        if (dreta != null) fills.add(dreta);
        return fills;
    }
}