package compilador.ast;

/*
 Classe base per a totes les expressions de l'AST.
 Emmagatzema el tipus inferit durant l'anàlisi semàntic per poder-lo reutilitzar
 en comprovacions de tipus i en la generació de codi intermedi.
*/
public abstract class ExpressioNode extends NodeAST {
    private TipusDada tipusInferit;

    public ExpressioNode(int linia, int columna) {
        super(linia, columna);
    }

    public TipusDada getTipusInferit() {
        return tipusInferit;
    }

    public void setTipusInferit(TipusDada tipusInferit) {
        this.tipusInferit = tipusInferit;
    }
}