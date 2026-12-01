package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Node arrel de l'AST. Conté la llista completa de subprogrames definits al fitxer font.
public class ProgramaNode extends NodeAST {
    private final List<SubprogramaNode> subprogrames;

    public ProgramaNode(List<SubprogramaNode> subprogrames, int linia, int columna) {
        super(linia, columna);
        this.subprogrames = (subprogrames != null) ? subprogrames : new ArrayList<>();
    }

    public List<SubprogramaNode> getSubprogrames() {
        return Collections.unmodifiableList(subprogrames);
    }

    @Override
    public String getEtiqueta() {
        return "PROGRAMA";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        for (SubprogramaNode sub : subprogrames) {
            if (sub != null) fills.add(sub);
        }
        return fills;
    }
}