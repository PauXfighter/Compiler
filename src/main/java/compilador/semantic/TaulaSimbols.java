package compilador.semantic;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import compilador.ast.TipusDada;

/*
 Taula de Símbols del compilador.
 Gestiona:
 - La taula global de subprogrames.
 - Una pila d'àmbits per controlar visibilitat i prohibir l'ombrat.
 - Un registre històric complet de totes les variables declarades per exportar les taules
    i donar suport a la generació de codi intermedi.
*/
public class TaulaSimbols {
    private final Map<String, SimbolSubprograma> subprogrames = new LinkedHashMap<>();
    private final Deque<Ambit> pilaAmbits = new ArrayDeque<>();
    private final List<SimbolVariable> historicVariables = new ArrayList<>();

    private String subprogramaActual = "<global>";
    private int comptadorVariables = 0;

    // --- Gestió de subprogrames ---

    public boolean registrarSubprograma(SimbolSubprograma sub) {
        // Retorna false si ja existia un subprograma amb el mateix nom
        if (subprogrames.containsKey(sub.getNom())) {
            return false;
        }
        // Inserim el subprograma a la taula global
        subprogrames.put(sub.getNom(), sub);
        return true;
    }

    public SimbolSubprograma cercarSubprograma(String nom) {
        return subprogrames.get(nom);
    }

    public Collection<SimbolSubprograma> getSubprogrames() {
        // Retorna una col·lecció no modificable dels subprogrames registrats
        return Collections.unmodifiableCollection(subprogrames.values());
    }
    
    public void setSubprogramaActual(String nom) {
        this.subprogramaActual = (nom != null) ? nom : "<global>";
    }

    public String getSubprogramaActual() {
        return subprogramaActual;
    }

    // --- Gestió d'àmbits (pila de blocs) ---

    public void entrarAmbit(String etiqueta) {
        // Crea un nou àmbit amb un nivell incrementat respecte l'àmbit actual
        int nouNivell = pilaAmbits.size();
        pilaAmbits.push(new Ambit(nouNivell, etiqueta));
    }

    public void sortirAmbit() {
        if (!pilaAmbits.isEmpty()) {
            pilaAmbits.pop();
        }
    }

    public int getNivellActual() {
        // Retorna el nivell de l'àmbit actual (al cim de la pila), o -1 si no hi ha cap àmbit
        return pilaAmbits.isEmpty() ? -1 : pilaAmbits.peek().getNivell();
    }

    // --- Gestió de variables, constants i paràmetres ---

    // Cerca només a l'àmbit més intern (el cim de la pila)
    public SimbolVariable cercarEnAmbitActual(String nom) {
        if (pilaAmbits.isEmpty()) {
            return null;
        }
        return pilaAmbits.peek().obtenir(nom);
    }

    // Cerca des de l'àmbit actual cap a fora per comprovar visibilitat i evitar ombrat
    public SimbolVariable cercarVariable (String nom) {
        for (Ambit ambit : pilaAmbits) {
            SimbolVariable v = ambit.obtenir(nom);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    // Insereix una nova variable a l'àmbit actual i la registra a l'històric global
    public SimbolVariable inserirVariable(String nom, TipusDada tipus, boolean esConstant,
                                          boolean esParametre, int linia, int columna) {
        if (pilaAmbits.isEmpty()) {
            entrarAmbit("global");
        }
        Ambit actual = pilaAmbits.peek();
        SimbolVariable sim = new SimbolVariable(
                comptadorVariables++, nom, tipus, esConstant, esParametre,
                subprogramaActual, actual.getNivell(), linia, columna);
        actual.inserir(sim);
        historicVariables.add(sim);
        return sim;
    }

    public List<SimbolVariable> getHistoricVariables() {
        return Collections.unmodifiableList(historicVariables);
    }

    // --- Exportació de les taules de procediments i variables ---

    public void exportarTaules(String rutaFitxer) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(rutaFitxer), StandardCharsets.UTF_8))) {

            writer.write("=== TAULA DE SUBPROGRAMES (PROCEDIMENTS I FUNCIONS) ===");
            writer.newLine();
            // Exportem els subprogrames en l'ordre d'inserció
            for (SimbolSubprograma sub : subprogrames.values()) {
                writer.write(sub.toString());
                writer.newLine();
            }

            writer.newLine();
            writer.write("=== TAULA DE VARIABLES, CONSTANTS I PARÀMETRES ===");
            writer.newLine();
            for (SimbolVariable var : historicVariables) {
                writer.write(var.toString());
                writer.newLine();
            }
        }
    }
}