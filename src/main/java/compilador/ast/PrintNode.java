package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 Node per a les sentències predefinides d'escriptura per pantalla.
*/
public class PrintNode extends SentenciaNode {
    private final boolean ambSaltLinia;
    private final List<ExpressioNode> arguments;

    public PrintNode(boolean ambSaltLinia, List<ExpressioNode> arguments, int linia, int columna) {
        super(linia, columna);
        this.ambSaltLinia = ambSaltLinia;
        this.arguments = (arguments != null) ? arguments : new ArrayList<>();
    }

    public boolean esAmbSaltLinia() {
        return ambSaltLinia;
    }

    public List<ExpressioNode> getArguments() {
        return Collections.unmodifiableList(arguments);
    }

    @Override
    public String getEtiqueta() {
        return ambSaltLinia ? "PRINTLN" : "PRINT";
    }

    @Override
    public List<NodeAST> getFills() {
        return new ArrayList<>(arguments);
    }
}