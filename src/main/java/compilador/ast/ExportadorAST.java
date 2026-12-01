package compilador.ast;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 Exportador visual de l'Arbre Sintàctic Abstracte (AST).
 Genera:
 - Una imatge vectorial SVG autocontinguda (<nom>.ast.svg) sense dependències externes.
 - Un fitxer Graphviz DOT (<nom>.ast.dot) compatible amb eines externes.
*/
public class ExportadorAST {
    private static final double ALTURA_CAIXA = 32.0;
    private static final double SEPARACIO_X = 18.0;
    private static final double SEPARACIO_Y = 74.0;
    private static final double MARGE = 30.0;

    private static class Posicio {
        double x;
        double y;
        double amplada;

        Posicio(double x, double y, double amplada) {
            this.x = x;
            this.y = y;
            this.amplada = amplada;
        }
    }

    // Exporta l'AST com a imatge vectorial SVG (obrible directament a qualsevol navegador)
    public static void exportarSVG(NodeAST arrel, String rutaFitxer) throws IOException {
        if (arrel == null) {
            return;
        }

        Map<Integer, Double> ampladesSubarbre = new HashMap<>();
        Map<Integer, Posicio> posicions = new HashMap<>();

        double ampladaTotal = calcularAmplades(arrel, ampladesSubarbre);
        int profunditatMaxima = calcularProfunditat(arrel);

        assignarPosicions(arrel, MARGE, MARGE + ALTURA_CAIXA / 2.0, ampladesSubarbre, posicions);

        double svgAmplada = Math.max(400.0, ampladaTotal + 2 * MARGE);
        double svgAltura = Math.max(200.0, profunditatMaxima * SEPARACIO_Y + 2 * MARGE);

        StringBuilder svg = new StringBuilder();
        svg.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        svg.append(String.format(java.util.Locale.US,
                "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%.0f\" height=\"%.0f\" viewBox=\"0 0 %.0f %.0f\">\n",
                svgAmplada, svgAltura, svgAmplada, svgAltura));
        svg.append("  <rect width=\"100%\" height=\"100%\" fill=\"#ffffff\"/>\n");
        svg.append("  <style>\n");
        svg.append("    .node-text { font-family: Consolas, 'Courier New', monospace; font-size: 12px; fill: #0f172a; text-anchor: middle; dominant-baseline: central; }\n");
        svg.append("    .edge { stroke: #94a3b8; stroke-width: 1.5; fill: none; }\n");
        svg.append("  </style>\n");

        // 1. Dibuixam totes les arestes primer (perquè quedin darrere dels nodes)
        dibuixarArestesSVG(arrel, posicions, svg);

        // 2. Dibuixam tots els nodes amb codificació per colors segons categoria
        dibuixarNodesSVG(arrel, posicions, svg);

        svg.append("</svg>\n");

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(rutaFitxer), StandardCharsets.UTF_8))) {
            writer.write(svg.toString());
        }
    }

    // Exporta l'AST en format Graphviz DOT
    public static void exportarDOT(NodeAST arrel, String rutaFitxer) throws IOException {
        if (arrel == null) {
            return;
        }

        StringBuilder dot = new StringBuilder();
        dot.append("digraph AST {\n");
        dot.append("  node [shape=box, style=\"rounded,filled\", fontname=\"Consolas\"];\n");
        construirDOT(arrel, dot);
        dot.append("}\n");

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(rutaFitxer), StandardCharsets.UTF_8))) {
            writer.write(dot.toString());
        }
    }

    private static double ampladaCaixa(NodeAST node) {
        String text = node.getEtiqueta();
        return Math.max(92.0, text.length() * 7.6 + 24.0);
    }

    private static double calcularAmplades(NodeAST node, Map<Integer, Double> amplades) {
        double propia = ampladaCaixa(node);
        List<NodeAST> fills = node.getFills();
        if (fills.isEmpty()) {
            amplades.put(node.getId(), propia);
            return propia;
        }

        double sumaFills = 0.0;
        for (int i = 0; i < fills.size(); i++) {
            if (i > 0) sumaFills += SEPARACIO_X;
            sumaFills += calcularAmplades(fills.get(i), amplades);
        }

        double resultat = Math.max(propia, sumaFills);
        amplades.put(node.getId(), resultat);
        return resultat;
    }

    private static int calcularProfunditat(NodeAST node) {
        int max = 0;
        for (NodeAST fill : node.getFills()) {
            max = Math.max(max, calcularProfunditat(fill));
        }
        return 1 + max;
    }

    private static void assignarPosicions(NodeAST node, double iniciX, double y,
                                          Map<Integer, Double> amplades, Map<Integer, Posicio> posicions) {
        double ampladaSub = amplades.get(node.getId());
        double centreX = iniciX + ampladaSub / 2.0;
        posicions.put(node.getId(), new Posicio(centreX, y, ampladaCaixa(node)));

        List<NodeAST> fills = node.getFills();
        if (fills.isEmpty()) {
            return;
        }

        double sumaFills = 0.0;
        for (int i = 0; i < fills.size(); i++) {
            if (i > 0) sumaFills += SEPARACIO_X;
            sumaFills += amplades.get(fills.get(i).getId());
        }

        double cursorX = centreX - sumaFills / 2.0;
        for (NodeAST fill : fills) {
            double ampFill = amplades.get(fill.getId());
            assignarPosicions(fill, cursorX, y + SEPARACIO_Y, amplades, posicions);
            cursorX += ampFill + SEPARACIO_X;
        }
    }

    private static void dibuixarArestesSVG(NodeAST node, Map<Integer, Posicio> posicions, StringBuilder svg) {
        Posicio pPare = posicions.get(node.getId());
        for (NodeAST fill : node.getFills()) {
            Posicio pFill = posicions.get(fill.getId());
            double x1 = pPare.x;
            double y1 = pPare.y + ALTURA_CAIXA / 2.0;
            double x2 = pFill.x;
            double y2 = pFill.y - ALTURA_CAIXA / 2.0;
            double midY = (y1 + y2) / 2.0;

            svg.append(String.format(java.util.Locale.US,
                    "  <path class=\"edge\" d=\"M %.1f %.1f C %.1f %.1f, %.1f %.1f, %.1f %.1f\"/>\n",
                    x1, y1, x1, midY, x2, midY, x2, y2));

            dibuixarArestesSVG(fill, posicions, svg);
        }
    }

    private static void dibuixarNodesSVG(NodeAST node, Map<Integer, Posicio> posicions, StringBuilder svg) {
        Posicio p = posicions.get(node.getId());
        String fillColor = getColorFons(node);
        String strokeColor = getColorVora(node);

        double rectX = p.x - p.amplada / 2.0;
        double rectY = p.y - ALTURA_CAIXA / 2.0;

        svg.append(String.format(java.util.Locale.US,
                "  <rect x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\" rx=\"6\" ry=\"6\" fill=\"%s\" stroke=\"%s\" stroke-width=\"1.5\"/>\n",
                rectX, rectY, p.amplada, ALTURA_CAIXA, fillColor, strokeColor));
        svg.append(String.format(java.util.Locale.US,
                "  <text x=\"%.1f\" y=\"%.1f\" class=\"node-text\">%s</text>\n",
                p.x, p.y, escaparXML(node.getEtiqueta())));

        for (NodeAST fill : node.getFills()) {
            dibuixarNodesSVG(fill, posicions, svg);
        }
    }

    private static void construirDOT(NodeAST node, StringBuilder dot) {
        String etiqueta = escaparDOT(node.getEtiqueta());
        String fillColor = getColorFons(node);
        dot.append(String.format("  n%d [label=\"%s\", fillcolor=\"%s\"];\n",
                node.getId(), etiqueta, fillColor));

        for (NodeAST fill : node.getFills()) {
            dot.append(String.format("  n%d -> n%d;\n", node.getId(), fill.getId()));
            construirDOT(fill, dot);
        }
    }

    private static String getColorFons(NodeAST node) {
        if (node instanceof ProgramaNode || node instanceof SubprogramaNode || node instanceof ParametreNode) {
            return "#dbeafe"; // Blau suau: estructura i subprogrames
        }
        if (node instanceof BlocNode) {
            return "#f1f5f9"; // Gris clar: blocs d'àmbit
        }
        if (node instanceof SentenciaNode) {
            return "#dcfce7"; // Verd suau: sentències
        }
        return "#fef3c7"; // Ambre suau: expressions
    }

    private static String getColorVora(NodeAST node) {
        if (node instanceof ProgramaNode || node instanceof SubprogramaNode || node instanceof ParametreNode) {
            return "#2563eb";
        }
        if (node instanceof BlocNode) {
            return "#64748b";
        }
        if (node instanceof SentenciaNode) {
            return "#16a34a";
        }
        return "#d97706";
    }

    private static String escaparXML(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t")
                   .replace("\0", "\\0");
    }

    private static String escaparDOT(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t")
                   .replace("\0", "\\0");
    }
}