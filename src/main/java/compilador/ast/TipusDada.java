package compilador.ast;

import java.util.Objects;

/*
 Representa un tipus complet del llenguatge
 un tipus base combinat amb el nombre de dimensions (0 = primitiu, 1 = llista, 2 o més = matriu/llista multidimensional).
*/
public class TipusDada {
    // Definim les constants d'ús freqüent per a tipus sense dimensions
    public static final TipusDada INT = new TipusDada(TipusBase.INT, 0);
    public static final TipusDada BOOL = new TipusDada(TipusBase.BOOL, 0);
    public static final TipusDada CHAR = new TipusDada(TipusBase.CHAR, 0);
    public static final TipusDada STR = new TipusDada(TipusBase.STR, 0);
    public static final TipusDada VOID = new TipusDada(TipusBase.VOID, 0);
    public static final TipusDada LLISTA_BUIDA = new TipusDada(TipusBase.LLISTA_BUIDA, 0);
    public static final TipusDada ERROR = new TipusDada(TipusBase.ERROR, 0);
    
    private final TipusBase base;
    private final int dimensions;

    public TipusDada(TipusBase base, int dimensions) {
        this.base = base;
        this.dimensions = dimensions;
    }

    public TipusBase getBase() {
        return base;
    }

    public int getDimensions() {
        return dimensions;
    }

    public boolean esPrimitiu() {
        return dimensions == 0
                && base != TipusBase.VOID
                && base != TipusBase.LLISTA_BUIDA
                && base != TipusBase.ERROR;
    }

    public boolean esLlista() {
        return dimensions >= 1;
    }

    public boolean esMatriu() {
        return dimensions >= 2;
    }

    public boolean esVoid() {
        return base == TipusBase.VOID && dimensions == 0;
    }

    public boolean esLlistaBuida() {
        return base == TipusBase.LLISTA_BUIDA && dimensions == 0;
    }

    public boolean esError() {
        return base == TipusBase.ERROR;
    }

    // Retorna un nou tipus amb una dimensió addicional (ex: int -> int[], int[] ->
    // int[][])
    public TipusDada ambDimensioExtra() {
        return new TipusDada(this.base, this.dimensions + 1);
    }

    // Retorna el tipus d'un element en indexar aquesta llista o matriu
    public TipusDada tipusElement() {
        if (dimensions <= 0) {
            return ERROR;
        }
        return new TipusDada(this.base, this.dimensions - 1);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof TipusDada))
            return false;
        TipusDada altre = (TipusDada) o;
        return dimensions == altre.dimensions && base == altre.base;
    }

    @Override
    public int hashCode() {
        return Objects.hash(base, dimensions);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(base.toString());
        for (int i = 0; i < dimensions; i++) {
            sb.append("[]");
        }
        return sb.toString();
    }
}