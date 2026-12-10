package compilador.ri;

/*
 Conjunt d'operacions del Codi de Tres Adreces.
 - Còpia i aritmètiques: COPY, ADD, SUB, PROD, DIV, MOD, NEG
 - Lògiques: AND, OR, NOT
 - Accés indexat (llistes i matrius): IND_VAL, IND_ASS
 - Etiquetes i control de flux: SKIP, GOTO, IF_LT, IF_LE, IF_EQ, IF_NE, IF_GE, IF_GT
 - Subprogrames: PMB, CALL, RTN, PARAM_S
*/
public enum OperacioC3A {
    // Còpia i operacions aritmètiques
    COPY,
    ADD,
    SUB,
    PROD,
    DIV,
    MOD,
    NEG,

    // Operacions lògiques, s'ha decidit que 0 = fals, -1 = cert
    AND,
    OR,
    NOT,

    // Operacions indexades sobre llistes i matrius
    IND_VAL, // desti = arg1[arg2]
    IND_ASS, // desti[arg1] = arg2

    // Etiquetes i salts
    SKIP,    // desti: skip
    GOTO,    // goto desti
    IF_LT,   // if arg1 < arg2 goto desti
    IF_LE,   // if arg1 <= arg2 goto desti
    IF_EQ,   // if arg1 == arg2 goto desti
    IF_NE,   // if arg1 != arg2 goto desti
    IF_GE,   // if arg1 >= arg2 goto desti
    IF_GT,   // if arg1 > arg2 goto desti

    // Gestió de subprogrames
    PMB,     // pmb arg1
    CALL,    // call arg1  |  desti = call arg1
    RTN,     // rtn arg1   |  rtn arg1, arg2
    // Passatge de paràmetres a subprogrames
    PARAM_S; // param_s arg1

    public boolean esSaltCondicional() {
        return this == IF_LT || this == IF_LE || this == IF_EQ
                || this == IF_NE || this == IF_GE || this == IF_GT;
    }

    public boolean esSalt() {
        return this == GOTO || esSaltCondicional();
    }
}