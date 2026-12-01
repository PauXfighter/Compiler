package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Node per a literals de llista o matriu d'N dimensions

public class LiteralLlistaNode extends ExpressioNode {
    private final List<ExpressioNode> elements;
    
    public LiteralLlistaNode(List<ExpressioNode> elements, int linia, int columna) {
        super(linia, columna);
        this.elements = (elements != null) ? elements : new ArrayList<>();
    }

    public List<ExpressioNode> getElements() {
        return Collections.unmodifiableList(elements);
    }

    public boolean esBuida() {
        return elements.isEmpty();
    }

    @Override
    public String getEtiqueta() {
        return esBuida() ? "LLISTA []" : "LLISTA (" + elements.size() + " elems)";
    }

    @Override
    public List<NodeAST> getFills() {
        return new ArrayList<>(elements);
    }
}