package compilador.ast;

import java.util.ArrayList;
import java.util.List;

// Node per al mètode predefinit de longitud d'una llista o matriu

public class LenNode extends ExpressioNode {
    // Objecte al qual s'aplica el mètode len()
    private final AccesVariableNode objecte;

    public LenNode(AccesVariableNode objecte, int linia, int columna) {
        super(linia, columna);
        this.objecte = objecte;
        setTipusInferit(TipusDada.INT);
    }

    public AccesVariableNode getObjecte() {
        return objecte;
    }

    @Override
    public String getEtiqueta() {
        return "LEN (.len())";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (objecte != null) fills.add(objecte);
        return fills;
    }
}