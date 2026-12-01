package compilador.ast;

// Tipus primitius i tipus auxiliars.
public enum TipusBase {
    INT("int", 4),
    BOOL("bool", 1),
    CHAR("char", 1),
    STR("str", 4),         // Referència a cadena de text
    VOID("void", 0),       // Retorn de procediments (def nom(...))
    LLISTA_BUIDA("[]", 0), // Literal [] sense tipus contextual assignat encara
    ERROR("<error>", 0);   // Tipus sentinella per evitar errors semàntics en cascada

    private final String nom;
    private final int midaBytes;

    TipusBase(String nom, int midaBytes) {
        this.nom = nom;
        this.midaBytes = midaBytes;
    }

    public String getNom() {
        return nom;
    }

    public int getMidaBytes() {
        return midaBytes;
    }

    @Override
    public String toString() {
        return nom;
    }
}