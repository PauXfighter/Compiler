package compilador.semantic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import compilador.ast.TipusDada;

// Entrada de la Taula de Símbols per a un subprograma (procediment o funció).

public class SimbolSubprograma {
    private final String nom;
    private final TipusDada tipusRetorn;
    private final List<TipusDada> tipusParametres;
    private final List<String> nomsParametres;
    private final int linia;
    private final int columna;

    public SimbolSubprograma(String nom, TipusDada tipusRetorn,
                             List<TipusDada> tipusParametres, List<String> nomsParametres,
                             int linia, int columna) {
        this.nom = nom;
        this.tipusRetorn = tipusRetorn;
        this.tipusParametres = (tipusParametres != null) ? new ArrayList<>(tipusParametres) : new ArrayList<>();
        this.nomsParametres = (nomsParametres != null) ? new ArrayList<>(nomsParametres) : new ArrayList<>();
        this.linia = linia;
        this.columna = columna;
    }

    public String getNom() {
        return nom;
    }

    public TipusDada getTipusRetorn() {
        return tipusRetorn;
    }

    public boolean esProcediment() {
        return tipusRetorn.esVoid();
    }

    public boolean esFuncio() {
        return !tipusRetorn.esVoid();
    }

    public List<TipusDada> getTipusParametres() {
        return Collections.unmodifiableList(tipusParametres);
    }

    public List<String> getNomsParametres() {
        return Collections.unmodifiableList(nomsParametres);
    }

    public int getNumParametres() {
        return tipusParametres.size();
    }

    public int getLinia() {
        return linia;
    }

    public int getColumna() {
        return columna;
    }

    @Override
    public String toString() {
        String tipusSub = esProcediment() ? "PROC" : "FUNC";
        // Format: PROC | nomSubprograma | retorn=tipusRetorn | params=[tipusParam1, tipusParam2, ...] | Llinia:Ccolumna
        return String.format("%-5s | %-16s | retorn=%-10s | params=%s | L%d:C%d",
                tipusSub, nom, tipusRetorn, tipusParametres, linia, columna);
    }
}