package compilador.ast;

import java.util.ArrayList;
import java.util.List;

import compilador.semantic.SimbolVariable;

// Node per al bucle per elements

public class ForInNode extends SentenciaNode {
    private final TipusDada tipusVariable;
    private final String nomVariable;
    private final ExpressioNode iterable;
    private final BlocNode cos;
    private SimbolVariable simbol;

    public ForInNode(TipusDada tipusVariable, String nomVariable, ExpressioNode iterable,
                     BlocNode cos, int linia, int columna) {
        super(linia, columna);
        // Variable que s'utilitzarà per a cada element de la col·lecció
        this.tipusVariable = tipusVariable;
        this.nomVariable = nomVariable;
        // Representa la col·lecció sobre la qual s'itera
        this.iterable = iterable;
        this.cos = cos;
    }

    public TipusDada getTipusVariable() {
        return tipusVariable;
    }

    public String getNomVariable() {
        return nomVariable;
    }

    public ExpressioNode getIterable() {
        return iterable;
    }

    public BlocNode getCos() {
        return cos;
    }

    @Override
    public String getEtiqueta() {
        return "FOR-IN: " + tipusVariable + " " + nomVariable;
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
        if (iterable != null) fills.add(iterable);
        if (cos != null) fills.add(cos);
        return fills;
    }
}