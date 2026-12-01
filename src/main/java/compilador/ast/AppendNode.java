package compilador.ast;

import java.util.ArrayList;
import java.util.List;

/*
 Node de l'AST per a la sentència d'inserció a una llista o subllista
 llista.append(x); o matriu[i].append(x);.
*/
public class AppendNode extends SentenciaNode {
    private final AccesVariableNode objecte;
    private final ExpressioNode element;

    public AppendNode(AccesVariableNode objecte, ExpressioNode element, int linia, int columna) {
        super(linia, columna);
        // Objecte que representa la llista o subllista a la qual s'afegirà l'element
        this.objecte = objecte;
        // Element que s'afegirà a la llista o subllista
        this.element = element;
    }

    public AccesVariableNode getObjecte() {
        return objecte;
    }

    public ExpressioNode getElement() {
        return element;
    }

    @Override
    public String getEtiqueta() {
        return "APPEND (.append())";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (objecte != null) fills.add(objecte);
        if (element != null) fills.add(element);
        return fills;
    }
}