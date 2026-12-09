package compilador.ast;

import java.util.ArrayList;
import java.util.List;

import compilador.semantic.SimbolVariable;

/*
 Node per a declaracions de variables (amb o sense inicialitzar)
 i de constants.
*/
public class DeclaracioNode extends SentenciaNode {
    private final boolean esConstant;
    private final TipusDada tipus;
    private final String nom;
    private final ExpressioNode inicialitzador;
    private SimbolVariable simbol;

    public DeclaracioNode(boolean esConstant, TipusDada tipus, String nom,
                          ExpressioNode inicialitzador, int linia, int columna) {
        super(linia, columna);
        this.esConstant = esConstant;
        this.tipus = tipus;
        this.nom = nom;
        this.inicialitzador = inicialitzador;
    }

    public boolean esConstant() {
        return esConstant;
    }

    public TipusDada getTipus() {
        return tipus;
    }

    public String getNom() {
        return nom;
    }

    public ExpressioNode getInicialitzador() {
        return inicialitzador;
    }

    public boolean teInicialitzador() {
        return inicialitzador != null;
    }

    @Override
    public String getEtiqueta() {
        String prefix = esConstant ? "CONST: " : "DECL: ";
        return prefix + tipus + " " + nom;
    }

    public SimbolVariable getSimbol() {
        return simbol;
    }

    public void setSimbol(SimbolVariable simbol) {
        this.simbol = simbol;
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        if (inicialitzador != null) {
            fills.add(inicialitzador);
        }
        return fills;
    }
}