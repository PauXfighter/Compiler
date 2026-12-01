package compilador.ast;

import java.util.ArrayList;
import java.util.List;

// Node per a la sentència de retorn amb o sense valor
public class RetornNode extends SentenciaNode {
    private final ExpressioNode valor;

    public RetornNode(ExpressioNode valor, int linia, int columna) {
        super(linia, columna);
        this.valor = valor;
    }

    public ExpressioNode getValor() {
        return valor;
    }

    public boolean teValor() {
        return valor != null;
    }

    @Override
    public String getEtiqueta() {
        return teValor() ? "RETURN expr" : "RETURN";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (valor != null) fills.add(valor);
        return fills;
    }
}