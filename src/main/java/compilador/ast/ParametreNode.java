package compilador.ast;

import java.util.Collections;
import java.util.List;

// Node per a un paràmetre d'un subprograma

public class ParametreNode extends NodeAST {
    private final TipusDada tipus;
    private final String nom;

    public ParametreNode(TipusDada tipus, String nom, int linia, int columna) {
        super(linia, columna);
        this.tipus = tipus;
        this.nom = nom;
    }

    public TipusDada getTipus() {
        return tipus;
    }

    public String getNom() {
        return nom;
    }

    @Override
    public String getEtiqueta() {
        return "PARAM: " + tipus + " " + nom;
    }

    @Override
    public List<NodeAST> getFills() {
        return Collections.emptyList();
    }
}