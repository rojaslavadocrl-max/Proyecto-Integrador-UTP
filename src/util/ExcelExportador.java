/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class ExcelExportador {

    private ExcelExportador() {
    }

    public static void exportar(File destino, String nombreHoja, String titulo, List<String> lineasInfo,
            String[] cabeceras, int[] anchos, List<Object[]> filas, int columnaMoneda) throws IOException {

        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(destino), StandardCharsets.UTF_8)) {
            agregar(zip, "[Content_Types].xml", contentTypes());
            agregar(zip, "_rels/.rels", relsRaiz());
            agregar(zip, "xl/workbook.xml", workbook(nombreHoja));
            agregar(zip, "xl/_rels/workbook.xml.rels", relsLibro());
            agregar(zip, "xl/styles.xml", estilos());
            agregar(zip, "xl/worksheets/sheet1.xml",
                    hoja(titulo, lineasInfo, cabeceras, anchos, filas, columnaMoneda));
        }
    }

    public static String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        String t = texto
                .replaceAll("(?i)<br\\s*/?>", " | ")
                .replaceAll("<[^>]*>", "")
                .replaceAll("[\\x{1F000}-\\x{1FFFF}\\x{2600}-\\x{27BF}\\uFE0F]", "")
                .replaceAll("\\s+", " ")
                .trim();
        while (t.endsWith("|")) {
            t = t.substring(0, t.length() - 1).trim();
        }
        return t;
    }

    private static final String CABECERA_XML = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n";

    private static final int S_TITULO = 1;
    private static final int S_INFO = 2;
    private static final int S_CABECERA = 3;
    private static final int S_TEXTO = 4;
    private static final int S_MONEDA = 5;
    private static final int S_TOTAL_ETIQUETA = 6;
    private static final int S_TOTAL_MONEDA = 7;

    private static String contentTypes() {
        return CABECERA_XML
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>";
    }

    private static String relsRaiz() {
        return CABECERA_XML
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
    }

    private static String workbook(String nombreHoja) {
        String nombre = nombreHoja.replaceAll("[\\\\/?*\\[\\]:]", " ");
        if (nombre.length() > 31) {
            nombre = nombre.substring(0, 31);
        }
        return CABECERA_XML
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"" + esc(nombre) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                + "</workbook>";
    }

    private static String relsLibro() {
        return CABECERA_XML
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>";
    }

    private static String estilos() {
        return CABECERA_XML
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode=\"&quot;S/ &quot;#,##0.00\"/></numFmts>"
                + "<fonts count=\"5\">"
                + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"15\"/><color rgb=\"FF0F172A\"/><name val=\"Calibri\"/></font>"
                + "<font><i/><sz val=\"10\"/><color rgb=\"FF64748B\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "</fonts>"
                + "<fills count=\"4\">"
                + "<fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF1E293B\"/><bgColor indexed=\"64\"/></patternFill></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFF1F5F9\"/><bgColor indexed=\"64\"/></patternFill></fill>"
                + "</fills>"
                + "<borders count=\"2\">"
                + "<border><left/><right/><top/><bottom/><diagonal/></border>"
                + "<border>"
                + "<left style=\"thin\"><color rgb=\"FFCBD5E1\"/></left>"
                + "<right style=\"thin\"><color rgb=\"FFCBD5E1\"/></right>"
                + "<top style=\"thin\"><color rgb=\"FFCBD5E1\"/></top>"
                + "<bottom style=\"thin\"><color rgb=\"FFCBD5E1\"/></bottom>"
                + "<diagonal/></border>"
                + "</borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"8\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"
                + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"
                + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\">"
                + "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\">"
                + "<alignment vertical=\"top\" wrapText=\"1\"/></xf>"
                + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\" applyAlignment=\"1\">"
                + "<alignment vertical=\"top\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"4\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>"
                + "<xf numFmtId=\"164\" fontId=\"4\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>"
                + "</cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "</styleSheet>";
    }

    private static String hoja(String titulo, List<String> lineasInfo, String[] cabeceras, int[] anchos,
            List<Object[]> filas, int columnaMoneda) {

        int nCols = cabeceras.length;
        int filaCabecera = 1 + lineasInfo.size() + 2;
        int primeraFila = filaCabecera + 1;
        int ultimaFila = filaCabecera + filas.size();
        boolean hayDatos = !filas.isEmpty();
        int filaTotal = ultimaFila + 1;
        int ultimaFilaDoc = (hayDatos && columnaMoneda >= 0) ? filaTotal : Math.max(ultimaFila, filaCabecera);
        String ultimaCol = letraColumna(nCols - 1);

        StringBuilder sb = new StringBuilder(CABECERA_XML);
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        sb.append("<sheetPr><pageSetUpPr fitToPage=\"1\"/></sheetPr>");
        sb.append("<dimension ref=\"A1:").append(ultimaCol).append(ultimaFilaDoc).append("\"/>");
        sb.append("<sheetViews><sheetView showGridLines=\"0\" workbookViewId=\"0\">")
                .append("<pane ySplit=\"").append(filaCabecera).append("\" topLeftCell=\"A").append(primeraFila)
                .append("\" activePane=\"bottomLeft\" state=\"frozen\"/>")
                .append("<selection pane=\"bottomLeft\"/></sheetView></sheetViews>");
        sb.append("<sheetFormatPr defaultRowHeight=\"15\"/>");

        sb.append("<cols>");
        for (int i = 0; i < nCols; i++) {
            int ancho = i < anchos.length ? anchos[i] : 20;
            sb.append("<col min=\"").append(i + 1).append("\" max=\"").append(i + 1)
                    .append("\" width=\"").append(ancho).append("\" customWidth=\"1\"/>");
        }
        sb.append("</cols>");

        sb.append("<sheetData>");

        sb.append("<row r=\"1\" ht=\"24\" customHeight=\"1\">").append(celdaTexto("A1", titulo, S_TITULO)).append("</row>");
        for (int i = 0; i < lineasInfo.size(); i++) {
            int r = 2 + i;
            sb.append("<row r=\"").append(r).append("\">").append(celdaTexto("A" + r, lineasInfo.get(i), S_INFO)).append("</row>");
        }

        sb.append("<row r=\"").append(filaCabecera).append("\" ht=\"28\" customHeight=\"1\">");
        for (int c = 0; c < nCols; c++) {
            sb.append(celdaTexto(letraColumna(c) + filaCabecera, cabeceras[c], S_CABECERA));
        }
        sb.append("</row>");

        double suma = 0;
        for (int i = 0; i < filas.size(); i++) {
            int r = primeraFila + i;
            Object[] fila = filas.get(i);
            sb.append("<row r=\"").append(r).append("\">");
            for (int c = 0; c < nCols; c++) {
                Object v = c < fila.length ? fila[c] : null;
                String ref = letraColumna(c) + r;
                if (v instanceof Number) {
                    double d = ((Number) v).doubleValue();
                    if (c == columnaMoneda) {
                        suma += d;
                    }
                    sb.append("<c r=\"").append(ref).append("\" s=\"").append(c == columnaMoneda ? S_MONEDA : S_TEXTO)
                            .append("\"><v>").append(BigDecimal.valueOf(d).toPlainString()).append("</v></c>");
                } else {
                    sb.append(celdaTexto(ref, v == null ? "" : v.toString(), S_TEXTO));
                }
            }
            sb.append("</row>");
        }

        if (hayDatos && columnaMoneda >= 0) {
            sb.append("<row r=\"").append(filaTotal).append("\">");
            for (int c = 0; c < nCols; c++) {
                String ref = letraColumna(c) + filaTotal;
                if (c == columnaMoneda) {
                    String col = letraColumna(c);
                    sb.append("<c r=\"").append(ref).append("\" s=\"").append(S_TOTAL_MONEDA).append("\">")
                            .append("<f>SUM(").append(col).append(primeraFila).append(":").append(col).append(ultimaFila).append(")</f>")
                            .append("<v>").append(BigDecimal.valueOf(suma).toPlainString()).append("</v></c>");
                } else if (c == 0) {
                    sb.append(celdaTexto(ref, "TOTAL", S_TOTAL_ETIQUETA));
                } else {
                    sb.append("<c r=\"").append(ref).append("\" s=\"").append(S_TOTAL_ETIQUETA).append("\"/>");
                }
            }
            sb.append("</row>");
        } else if (!hayDatos) {
            sb.append("<row r=\"").append(primeraFila).append("\">")
                    .append(celdaTexto("A" + primeraFila, "Sin datos para el filtro seleccionado", S_INFO))
                    .append("</row>");
        }
        sb.append("</sheetData>");

        if (hayDatos) {
            sb.append("<autoFilter ref=\"A").append(filaCabecera).append(":").append(ultimaCol).append(ultimaFila).append("\"/>");
        }
        sb.append("<pageMargins left=\"0.5\" right=\"0.5\" top=\"0.75\" bottom=\"0.75\" header=\"0.3\" footer=\"0.3\"/>");
        sb.append("<pageSetup orientation=\"landscape\" fitToWidth=\"1\" fitToHeight=\"0\"/>");
        sb.append("</worksheet>");
        return sb.toString();
    }

    private static String celdaTexto(String ref, String texto, int estilo) {
        return "<c r=\"" + ref + "\" s=\"" + estilo + "\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"
                + esc(texto) + "</t></is></c>";
    }

    /** 0 -> A, 25 -> Z, 26 -> AA ... */
    private static String letraColumna(int indice) {
        StringBuilder sb = new StringBuilder();
        int n = indice;
        while (n >= 0) {
            sb.insert(0, (char) ('A' + n % 26));
            n = n / 26 - 1;
        }
        return sb.toString();
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&apos;"); break;
                default:
                    if (ch == '\t' || ch == '\n' || ch == '\r' || ch >= 0x20 && ch != 0xFFFE && ch != 0xFFFF) {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    private static void agregar(ZipOutputStream zip, String nombre, String contenido) throws IOException {
        zip.putNextEntry(new ZipEntry(nombre));
        zip.write(contenido.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}