package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 Node que representa un bloc de codi
 Cada bloc defineix un nou àmbit a l'anàlisi semàntic.
*/
public class BlocNode extends NodeAST {
    private final List<SentenciaNode> sentencies;

    public BlocNode(List<SentenciaNode> sentencies, int linia, int columna) {
        super(linia, columna);
        this.sentencies = (sentencies != null) ? sentencies : new ArrayList<>();
    }

    public List<SentenciaNode> getSentencies() {
        return Collections.unmodifiableList(sentencies);
    }

    @Override
    public String getEtiqueta() {
        return "BLOC (" + sentencies.size() + " sent.)";
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        for (SentenciaNode s : sentencies) {
            if (s != null) fills.add(s);
        }
        return fills;
    }
}