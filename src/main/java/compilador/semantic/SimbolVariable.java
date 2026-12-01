package compilador.semantic;

import compilador.ast.TipusDada;

// Entrada de la Taula de Símbols per a una variable local, constant o paràmetre formal.

public class SimbolVariable {
    private final int id;
    private final String nom;
    private final TipusDada tipus;
    private final boolean esConstant;
    private final boolean esParametre;
    // Nom del subprograma on es declara la variable (o "<global>" si és global)
    private final String subprograma;
    // Nivell d'àmbit on es declara la variable (0 = global, 1 = primer bloc, 2 = segon bloc, ...)
    private final int nivellAmbit;
    private final int linia;
    private final int columna;

    public SimbolVariable(int id, String nom, TipusDada tipus, boolean esConstant,
                          boolean esParametre, String subprograma, int nivellAmbit,
                          int linia, int columna) {
        this.id = id;
        this.nom = nom;
        this.tipus = tipus;
        this.esConstant = esConstant;
        this.esParametre = esParametre;
        this.subprograma = subprograma;
        this.nivellAmbit = nivellAmbit;
        this.linia = linia;
        this.columna = columna;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public TipusDada getTipus() {
        return tipus;
    }

    public boolean esConstant() {
        return esConstant;
    }

    public boolean esParametre() {
        return esParametre;
    }

    public String getSubprograma() {
        return subprograma;
    }

    public int getNivellAmbit() {
        return nivellAmbit;
    }

    public int getLinia() {
        return linia;
    }

    public int getColumna() {
        return columna;
    }

    // Mida en bytes a memòria (les llistes/matrius s'emmagatzemen per referència)
    public int getMidaBytes() {
        if (tipus.esLlista()) {
            return 4;
        }
        return tipus.getBase().getMidaBytes();
    }

    public String getCategoria() {
        if (esParametre) return "PARAM";
        if (esConstant) return "CONST";
        return "VAR";
    }

    @Override
    public String toString() {
        // Format: v{id} | {nom} | {tipus} | {categoria} | sub={subprograma} | nivell={nivellAmbit} | mida={midaBytes}B | L{linia}:C{columna}
        return String.format("v%d | %-12s | %-10s | %-6s | sub=%-14s | nivell=%d | mida=%dB | L%d:C%d",
                id, nom, tipus, getCategoria(), subprograma, nivellAmbit, getMidaBytes(), linia, columna);
    }
}