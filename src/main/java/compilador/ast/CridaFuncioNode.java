package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Node per a crides a funcions dins d'expressions.

public class CridaFuncioNode extends ExpressioNode {
    private final String nom;
    private final List<ExpressioNode> arguments;

    public CridaFuncioNode(String nom, List<ExpressioNode> arguments, int linia, int columna) {
        super(linia, columna);
        this.nom = nom;
        this.arguments = (arguments != null) ? arguments : new ArrayList<>();
    }

    public String getNom() {
        return nom;
    }

    public List<ExpressioNode> getArguments() {
        return Collections.unmodifiableList(arguments);
    }

    @Override
    public String getEtiqueta() {
        return "CRIDA: " + nom + "()";
    }

    @Override
    public List<NodeAST> getFills() {
        return new ArrayList<>(arguments);
    }
}