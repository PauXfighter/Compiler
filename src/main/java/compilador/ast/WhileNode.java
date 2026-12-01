package compilador.ast;

import java.util.ArrayList;
import java.util.List;

// Node per al bucle while

public class WhileNode extends SentenciaNode {
    private final ExpressioNode condicio;
    private final BlocNode cos;

    public WhileNode(ExpressioNode condicio, BlocNode cos, int linia, int columna) {
        super(linia, columna);
        this.condicio = condicio;
        this.cos = cos;
    }

    public ExpressioNode getCondicio() {
        return condicio;
    }

    public BlocNode getCos() {
        return cos;
    }

    @Override
    public String getEtiqueta() {
        return "WHILE";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (condicio != null) fills.add(condicio);
        if (cos != null) fills.add(cos);
        return fills;
    }
}