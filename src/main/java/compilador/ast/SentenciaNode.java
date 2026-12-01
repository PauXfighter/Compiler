package compilador.ast;

/*
 Classe base abstracta per a totes les sentències del llenguatge
*/
public abstract class SentenciaNode extends NodeAST {
    public SentenciaNode(int linia, int columna) {
        super(linia, columna);
    }
}