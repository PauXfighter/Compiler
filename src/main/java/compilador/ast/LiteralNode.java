package compilador.ast;

import java.util.Collections;
import java.util.List;


// Node per a literals primitius: INT_LIT, BOOL, CHAR_LIT i STR_LIT.

public class LiteralNode extends ExpressioNode {
    private final Object valor;
    private final TipusDada tipusLiteral;

    public LiteralNode(Object valor, TipusDada tipusLiteral, int linia, int columna) {
        super(linia, columna);
        this.valor = valor;
        this.tipusLiteral = tipusLiteral;
        setTipusInferit(tipusLiteral);
    }

    public Object getValor() {
        return valor;
    }

    public TipusDada getTipusLiteral() {
        return tipusLiteral;
    }

    @Override
    public String getEtiqueta() {
        if (tipusLiteral.equals(TipusDada.STR)) {
            return "STR(\"" + valor + "\")";
        }
        if (tipusLiteral.equals(TipusDada.CHAR)) {
            return "CHAR('" + valor + "')";
        }
        // Per a INT i BOOL, només mostrem el valor
        return tipusLiteral.toString().toUpperCase() + "(" + valor + ")";
    }

    @Override
    // Els literals no tenen fills, així que retornem una llista buida
    public List<NodeAST> getFills() {
        return Collections.emptyList();
    }
}