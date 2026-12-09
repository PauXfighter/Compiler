package compilador.ri;

import compilador.ast.TipusDada;

/*
 Entrada de la Taula de Variables i Temporals del codi intermedi.
 Emmagatzema tant les variables declarades per l'usuari (v0, v1, ...)
 com les variables temporals generades pel compilador (t0, t1, ...),
 juntament amb la seva ocupació i el desplaçament dins el registre d'activació.
*/
public class EntradaTV {
    private final String id;
    private final String nomOriginal;
    private final String subprograma;
    private final TipusDada tipus;
    private final boolean esParametre;
    private final boolean esConstant;
    private final boolean esTemporal;
    private final int ocupacio;
    private int desplacament;

    public EntradaTV(String id, String nomOriginal, String subprograma, TipusDada tipus,
                    boolean esParametre, boolean esConstant, boolean esTemporal) {
        this.id = id;
        this.nomOriginal = nomOriginal;
        this.subprograma = subprograma;
        this.tipus = tipus;
        this.esParametre = esParametre;
        this.esConstant = esConstant;
        this.esTemporal = esTemporal;
        this.ocupacio = calcularOcupacio(tipus);
        this.desplacament = 0;
    }

    private static int calcularOcupacio(TipusDada tipus) {
        if (tipus == null) {
            return 4;
        }
        // Les llistes i matrius s'emmagatzemen com a referències de 4 bytes
        if (tipus.esLlista()) {
            return 4;
        }
        return tipus.getBase().getMidaBytes();
    }

    public String getId() {
        return id;
    }

    public String getNomOriginal() {
        return nomOriginal;
    }

    public String getSubprograma() {
        return subprograma;
    }

    public TipusDada getTipus() {
        return tipus;
    }

    public boolean esParametre() {
        return esParametre;
    }

    public boolean esConstant() {
        return esConstant;
    }

    public boolean esTemporal() {
        return esTemporal;
    }

    public int getOcupacio() {
        return ocupacio;
    }

    public int getDesplacament() {
        return desplacament;
    }

    public void setDesplacament(int desplacament) {
        this.desplacament = desplacament;
    }

    public String getCategoria() {
        if (esTemporal) return "TEMP";
        if (esParametre) return "PARAM";
        if (esConstant) return "CONST";
        return "VAR";
    }

    @Override
    public String toString() {
        String despStr = (desplacament >= 0 ? "+" : "") + desplacament;
        return String.format("%-5s | %-12s | %-10s | %-6s | proc=%-14s | ocup=%dB | desp=%-4s",
                id, nomOriginal, tipus, getCategoria(), subprograma, ocupacio, despStr);
    }
}
