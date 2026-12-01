package compilador.ast;

import java.util.ArrayList;
import java.util.List;

// Node per a estructures condicionals

public class CondicionalNode extends SentenciaNode {
    private final ExpressioNode condicio;
    private final BlocNode blocIf;
    private final BlocNode blocElse;

    public CondicionalNode(ExpressioNode condicio, BlocNode blocIf, BlocNode blocElse, int linia, int columna) {
        super(linia, columna);
        this.condicio = condicio;
        this.blocIf = blocIf;
        this.blocElse = blocElse;
    }

    public ExpressioNode getCondicio() {
        return condicio;
    }

    public BlocNode getBlocIf() {
        return blocIf;
    }

    public BlocNode getBlocElse() {
        return blocElse;
    }

    public boolean teElse() {
        return blocElse != null;
    }

    @Override
    public String getEtiqueta() {
        return teElse() ? "IF-ELSE" : "IF";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (condicio != null) fills.add(condicio);
        if (blocIf != null) fills.add(blocIf);
        if (blocElse != null) fills.add(blocElse);
        return fills;
    }
}