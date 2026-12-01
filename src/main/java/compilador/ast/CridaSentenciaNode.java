package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 Node per a crides a subprogrames executades com a sentència independent
 (ex: afegeixDoble(llista, 7);).
*/
public class CridaSentenciaNode extends SentenciaNode {
    private final String nom;
    private final List<ExpressioNode> arguments;

    public CridaSentenciaNode(String nom, List<ExpressioNode> arguments, int linia, int columna) {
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
        return "CRIDA_SENT: " + nom + "()";
    }

    @Override
    public List<NodeAST> getFills() {
        return new ArrayList<>(arguments);
    }
}