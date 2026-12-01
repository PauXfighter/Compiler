package compilador.ast;

import java.util.Collections;
import java.util.List;

/*
 Node per a les funcions predefinides de lectura per entrada estàndard:
 readInt(), readBool(), readChar() i readStr().
*/
public class LecturaNode extends ExpressioNode {
    private final String nomFuncio;
    private final TipusDada tipusLectura;

    public LecturaNode(String nomFuncio, TipusDada tipusLectura, int linia, int columna) {
        super(linia, columna);
        this.nomFuncio = nomFuncio;
        this.tipusLectura = tipusLectura;
        setTipusInferit(tipusLectura);
    }

    public String getNomFuncio() {
        return nomFuncio;
    }

    public TipusDada getTipusLectura() {
        return tipusLectura;
    }

    @Override
    public String getEtiqueta() {
        return nomFuncio + "()";
    }

    @Override
    public List<NodeAST> getFills() {
        return Collections.emptyList();
    }
}