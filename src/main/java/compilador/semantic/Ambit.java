package compilador.semantic;

import java.util.LinkedHashMap;
import java.util.Map;

// Representa un àmbit (bloc delimitat per { ... } o cos d'un subprograma).

public class Ambit {
    private final int nivell;
    private final String etiqueta;
    private final Map<String, SimbolVariable> variables;

    public Ambit(int nivell, String etiqueta) {
        this.nivell = nivell;
        this.etiqueta = etiqueta;
        this.variables = new LinkedHashMap<>();
    }

    public int getNivell() {
        return nivell;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean conte(String nom) {
        return variables.containsKey(nom);
    }

    public SimbolVariable obtenir(String nom) {
        return variables.get(nom);
    }

    public void inserir(SimbolVariable var) {
        variables.put(var.getNom(), var);
    }
}