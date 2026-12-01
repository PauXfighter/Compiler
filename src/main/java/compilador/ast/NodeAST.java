package compilador.ast;

import java.util.List;

/*
 Classe base abstracta per a tots els nodes de l'Arbre Sintàctic Abstracte (AST).
 Emmagatzema la posició al codi font (línia i columna) per reportar errors semàntics
 precisos i un identificador únic per generar la imatge de l'arbre sintàctic.
*/
public abstract class NodeAST {
    private static int comptadorIds = 0;

    private final int id;
    private final int linia;
    private final int columna;

    public NodeAST(int linia, int columna) {
        this.id = comptadorIds++;
        this.linia = linia;
        this.columna = columna;
    }

    public int getId() {
        return id;
    }

    public int getLinia() {
        return linia;
    }

    public int getColumna() {
        return columna;
    }

    // Reinicia el comptador d'identificadors entre compilacions diferents
    public static void reiniciarComptador() {
        comptadorIds = 0;
    }

    // Text descriptiu del node per visualitzar-lo a l'arbre sintàctic
    public abstract String getEtiqueta();

    // Llista ordenada de nodes fills per recórrer o dibuixar l'arbre de manera genèrica
    public abstract List<NodeAST> getFills();
}