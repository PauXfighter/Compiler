package compilador.ri;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import compilador.ast.TipusDada;
import compilador.semantic.SimbolSubprograma;
import compilador.semantic.SimbolVariable;

/*
 Contenidor central del codi intermedi i de les seves taules internes:
 - Llista d'instruccions
 - Taula de Procediments
 - Taula de Variables i Temporals

 Proporciona les primitives clàssiques de generació (nouProc, novaVar, novaEtiqueta, genera)
 i el càlcul de la disposició de memòria a la pila (desplaçaments i ocupVL),
 reutilitzable tant abans com després de la fase d'optimització.
*/
public class ProgramaC3A {
    // Alineació dels slots a la pila (4 bytes per a paraules de 32 bits)
    private static final int ALINEACIO_PILA = 4;
    // Desplaçament inicial del primer paràmetre respecte BP (BP antic + adreça de retorn)
    private static final int DESP_INICIAL_PARAMS = 8;

    private List<InstruccioC3A> instruccions = new ArrayList<>();
    private final Map<String, EntradaTV> taulaVariables = new LinkedHashMap<>();
    private final Map<String, EntradaTP> taulaProcediments = new LinkedHashMap<>();

    private int comptadorTemporals = 0;
    private int comptadorEtiquetes = 0;

    public ProgramaC3A() {
        registrarProcedimentsExterns();
    }

    // --- Registre de procediments externs (runtime d'E/S i llistes dinàmiques) ---

    private void registrarProcedimentsExterns() {
        // Sortida estàndard
        registrarExtern("print_int", TipusDada.VOID, 1);
        registrarExtern("print_bool", TipusDada.VOID, 1);
        registrarExtern("print_char", TipusDada.VOID, 1);
        registrarExtern("print_str", TipusDada.VOID, 1);
        registrarExtern("print_list", TipusDada.VOID, 1);
        registrarExtern("print_ln", TipusDada.VOID, 0);

        // Entrada estàndard
        registrarExtern("read_int", TipusDada.INT, 0);
        registrarExtern("read_bool", TipusDada.BOOL, 0);
        registrarExtern("read_char", TipusDada.CHAR, 0);
        registrarExtern("read_str", TipusDada.STR, 0);

        // Gestió de llistes dinàmiques al heap
        registrarExtern("list_new", TipusDada.INT.ambDimensioExtra(), 1);
        registrarExtern("list_append", TipusDada.VOID, 2);
        registrarExtern("list_len", TipusDada.INT, 1);
    }

    private void registrarExtern(String nom, TipusDada tipusRetorn, int numParams) {
        EntradaTP entrada = new EntradaTP(nom, "rt_" + nom, 0, tipusRetorn, numParams, true);
        taulaProcediments.put(nom, entrada);
    }

    // --- Primitives de gestió de TP, TV, etiquetes i instruccions ---

    // Registra un subprograma d'usuari a la Taula de Procediments
    public EntradaTP nouProc(SimbolSubprograma sim) {
        String etiqueta = "p_" + sim.getNom();
        // El nostre llenguatge no té subprogrames niats, té una profunditat fixa = 1
        EntradaTP entrada = new EntradaTP(
                sim.getNom(), etiqueta, 1, sim.getTipusRetorn(), sim.getNumParametres(), false);
        taulaProcediments.put(sim.getNom(), entrada);
        return entrada;
    }

    // Registra una variable d'usuari (v0, v1, ...) procedent de la Taula de Símbols a TV
    public String registrarVariableUsuari(SimbolVariable sim) {
        String id = "v" + sim.getId();
        if (!taulaVariables.containsKey(id)) {
            EntradaTV entrada = new EntradaTV(
                    id, sim.getNom(), sim.getSubprograma(), sim.getTipus(),
                    sim.esParametre(), sim.esConstant(), false);
            taulaVariables.put(id, entrada);
        }
        return id;
    }

    // Crea una nova variable temporal a TV 
    public String novaVar(String subprograma, TipusDada tipus) {
        String id = "t" + (comptadorTemporals++);
        EntradaTV entrada = new EntradaTV(
                id, "<temporal>", subprograma, tipus, false, false, true);
        taulaVariables.put(id, entrada);
        return id;
    }

    // Genera una nova etiqueta única (e0, e1, ...) (equivalent a novaetiqueta())
    public String novaEtiqueta() {
        return "e" + (comptadorEtiquetes++);
    }

    // Afegeix una instrucció al programa
    public void genera(OperacioC3A op, String arg1, String arg2, String desti) {
        instruccions.add(new InstruccioC3A(op, arg1, arg2, desti));
    }

    // --- Càlcul de disposició de memòria (desplaçaments i ocupVL) ---

    /*
     Calcula els desplaçaments respecte BP de totes les variables i temporals de TV
     i actualitza ocupVL i ocupPar de cada procediment d'usuari a TP.
     - Paràmetres: desplaçaments positius (+8, +12, ...)
     - Variables locals i temporals: desplaçaments negatius (-4, -8, ...)
     Es pot invocar tant al final de la generació de C3@ com després de l'optimització.
    */
    public void calcularDisposicioMemoria() {
        Map<String, Integer> despLocalsPerProc = new HashMap<>();
        Map<String, Integer> despParamsPerProc = new HashMap<>();

        for (EntradaTP proc : taulaProcediments.values()) {
            if (!proc.esExtern()) {
                proc.setOcupacioVariablesLocals(0);
                proc.setOcupacioParametres(0);
                despLocalsPerProc.put(proc.getNom(), 0);
                despParamsPerProc.put(proc.getNom(), DESP_INICIAL_PARAMS);
            }
        }

        for (EntradaTV var : taulaVariables.values()) {
            String procNom = var.getSubprograma();
            EntradaTP proc = taulaProcediments.get(procNom);
            if (proc == null || proc.esExtern()) {
                continue;
            }

            int midaSlot = alinearPila(var.getOcupacio());
            if (var.esParametre()) {
                int desp = despParamsPerProc.getOrDefault(procNom, DESP_INICIAL_PARAMS);
                var.setDesplacament(desp);
                despParamsPerProc.put(procNom, desp + midaSlot);
                proc.setOcupacioParametres(proc.getOcupacioParametres() + midaSlot);
            } else {
                int acumulat = despLocalsPerProc.getOrDefault(procNom, 0) + midaSlot;
                var.setDesplacament(-acumulat);
                despLocalsPerProc.put(procNom, acumulat);
                proc.setOcupacioVariablesLocals(acumulat);
            }
        }
    }

    private int alinearPila(int bytes) {
        if (bytes <= 0) {
            return ALINEACIO_PILA;
        }
        // Retorna el múltiple d'ALINEACIO_PILA més proper superior a bytes
        return ((bytes + ALINEACIO_PILA - 1) / ALINEACIO_PILA) * ALINEACIO_PILA;
    }

    // --- Consultes i modificacions (útils per a l'optimitzador i el back-end) ---

    public List<InstruccioC3A> getInstruccions() {
        return Collections.unmodifiableList(instruccions);
    }

    public void setInstruccions(List<InstruccioC3A> novesInstruccions) {
        this.instruccions = new ArrayList<>(novesInstruccions);
    }

    public Collection<EntradaTV> getVariables() {
        return Collections.unmodifiableCollection(taulaVariables.values());
    }

    public EntradaTV getVariable(String id) {
        return taulaVariables.get(id);
    }

    public void eliminarVariable(String id) {
        taulaVariables.remove(id);
    }

    public Collection<EntradaTP> getProcediments() {
        return Collections.unmodifiableCollection(taulaProcediments.values());
    }

    public EntradaTP getProcediment(String nom) {
        return taulaProcediments.get(nom);
    }

    // --- Exportació a fitxers ---

    public void exportarC3A(String rutaFitxer) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(rutaFitxer), StandardCharsets.UTF_8))) {
            writer.write("=== CODI INTERMEDI DE TRES ADRECES (C3@) ===");
            writer.newLine();
            writer.newLine();
            for (InstruccioC3A inst : instruccions) {
                writer.write(inst.toString());
                writer.newLine();
            }
        }
    }

    public void exportarTaules(String rutaFitxer) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(rutaFitxer), StandardCharsets.UTF_8))) {

            writer.write("=== TAULA DE PROCEDIMENTS (TP) - SUBPROGRAMES D'USUARI ===");
            writer.newLine();
            for (EntradaTP proc : taulaProcediments.values()) {
                if (!proc.esExtern()) {
                    writer.write(proc.toString());
                    writer.newLine();
                }
            }

            writer.newLine();
            writer.write("=== TAULA DE PROCEDIMENTS (TP) - RUTINES EXTERNES (RUNTIME) ===");
            writer.newLine();
            for (EntradaTP proc : taulaProcediments.values()) {
                if (proc.esExtern()) {
                    writer.write(proc.toString());
                    writer.newLine();
                }
            }

            writer.newLine();
            writer.write("=== TAULA DE VARIABLES I TEMPORALS (TV) ===");
            writer.newLine();
            for (EntradaTV var : taulaVariables.values()) {
                writer.write(var.toString());
                writer.newLine();
            }
        }
    }
}
