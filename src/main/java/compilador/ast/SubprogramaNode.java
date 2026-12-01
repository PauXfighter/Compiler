package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Node per a la definició d'un subprograma, un Procediment o una Funció

public class SubprogramaNode extends NodeAST {
    private final TipusDada tipusRetorn;
    private final String nom;
    private final List<ParametreNode> parametres;
    private final BlocNode cos;

    public SubprogramaNode(TipusDada tipusRetorn, String nom, List<ParametreNode> parametres,
                            BlocNode cos, int linia, int columna) {
        super(linia, columna);
        this.tipusRetorn = (tipusRetorn != null) ? tipusRetorn : TipusDada.VOID;
        this.nom = nom;
        this.parametres = (parametres != null) ? parametres : new ArrayList<>();
        this.cos = cos;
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

    public String getNom() {
        return nom;
    }

    public List<ParametreNode> getParametres() {
        return Collections.unmodifiableList(parametres);
    }

    public BlocNode getCos() {
        return cos;
    }

    @Override
    public String getEtiqueta() {
        if (esProcediment()) {
            return "PROC: " + nom;
        }
        return "FUNC: " + nom + " -> " + tipusRetorn;
    }

    @Override
    public List<NodeAST> getFills() {
        List<NodeAST> fills = new ArrayList<>();
        for (ParametreNode p : parametres) {
            if (p != null) fills.add(p);
        }
        if (cos != null) {
            fills.add(cos);
        }
        return fills;
    }
}