package compilador.ast;

import java.util.Collections;
import java.util.List;

import compilador.semantic.SimbolVariable;

// Node per a un paràmetre d'un subprograma

public class ParametreNode extends NodeAST {
    private final TipusDada tipus;
    private final String nom;
        private SimbolVariable simbol;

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

    public SimbolVariable getSimbol() {
        return simbol;
    }

    public void setSimbol(SimbolVariable simbol) {
        this.simbol = simbol;
    }

    @Override
    public List<NodeAST> getFills() {
        return Collections.emptyList();
    }
}