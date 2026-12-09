package compilador.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import compilador.semantic.SimbolVariable;

/*
 Node que representa tant una variable simple (x) com un accés indexat
 d'1 fins a N dimensions (llista[i], matriu[i][j], cub[i][j][k]).
*/
public class AccesVariableNode extends ExpressioNode {
    private final String nom;
    private final List<ExpressioNode> indexos;
    private SimbolVariable simbol;

    public AccesVariableNode(String nom, int linia, int columna) {
        super(linia, columna);
        this.nom = nom;
        this.indexos = new ArrayList<>();
    }

    public void afegirIndex(ExpressioNode index) {
        this.indexos.add(index);
    }

    public String getNom() {
        return nom;
    }

    public List<ExpressioNode> getIndexos() {
        return Collections.unmodifiableList(indexos);
    }

    public boolean teIndexos() {
        return !indexos.isEmpty();
    }

    @Override
    public String getEtiqueta() {
        if (indexos.isEmpty()) {
            return "VAR: " + nom;
        }
        // Si té indexos, mostrem el nom de la variable i el nombre d'indexos
        StringBuilder sb = new StringBuilder("ACCES: ").append(nom);
        for (ExpressioNode indexo : indexos) {
            sb.append("[]");
        }
        return sb.toString();
    }

    public SimbolVariable getSimbol() {
        return simbol;
    }

    public void setSimbol(SimbolVariable simbol) {
        this.simbol = simbol;
    }

    @Override
    public List<NodeAST> getFills() {
        return new ArrayList<>(indexos);
    }
}