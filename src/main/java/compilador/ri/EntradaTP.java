package compilador.ri;

import compilador.ast.TipusDada;

/*
 Entrada de la Taula de Procediments (TP) del codi intermedi.
 Conté tant els subprogrames definits per l'usuari
 com les rutines externes de runtime d'E/S i gestió de llistes, de profunditat = 0.
*/
public class EntradaTP {
    private final String nom;
    private final String etiquetaInici;
    private final int profunditat;
    private final TipusDada tipusRetorn;
    private final int numParametres;
    private final boolean esExtern; 
    private int ocupacioVariablesLocals;
    private int ocupacioParametres;

    public EntradaTP(String nom, String etiquetaInici, int profunditat,
                    TipusDada tipusRetorn, int numParametres, boolean esExtern) {
        this.nom = nom;
        this.etiquetaInici = etiquetaInici;
        this.profunditat = profunditat;
        this.tipusRetorn = tipusRetorn;
        this.numParametres = numParametres;
        this.esExtern = esExtern;
        this.ocupacioVariablesLocals = 0;
        this.ocupacioParametres = 0;
    }

    public String getNom() {
        return nom;
    }

    public String getEtiquetaInici() {
        return etiquetaInici;
    }

    public int getProfunditat() {
        return profunditat;
    }

    public TipusDada getTipusRetorn() {
        return tipusRetorn;
    }

    public int getNumParametres() {
        return numParametres;
    }

    public boolean esExtern() {
        return esExtern;
    }

    public boolean esFuncio() {
        return tipusRetorn != null && !tipusRetorn.esVoid();
    }

    public int getOcupacioVariablesLocals() {
        return ocupacioVariablesLocals;
    }

    public void setOcupacioVariablesLocals(int ocupacioVariablesLocals) {
        this.ocupacioVariablesLocals = ocupacioVariablesLocals;
    }

    public int getOcupacioParametres() {
        return ocupacioParametres;
    }

    public void setOcupacioParametres(int ocupacioParametres) {
        this.ocupacioParametres = ocupacioParametres;
    }

    @Override
    public String toString() {
        String tipusSub = esExtern ? "EXTERN" : (esFuncio() ? "FUNC" : "PROC");
        return String.format("%-6s | %-16s | etiq=%-18s | prof=%d | retorn=%-10s | params=%d | ocupVL=%dB | ocupPar=%dB",
                tipusSub, nom, etiquetaInici, profunditat, tipusRetorn, numParametres,
                ocupacioVariablesLocals, ocupacioParametres);
    }
}
