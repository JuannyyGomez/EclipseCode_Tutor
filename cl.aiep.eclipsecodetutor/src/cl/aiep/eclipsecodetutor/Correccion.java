package cl.aiep.eclipsecodetutor;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Calcula cómo quedaría el código después de corregir un error del catálogo.
 * No depende de Eclipse: recibe el texto del archivo y devuelve el texto corregido (o null si no puede corregir con seguridad).
 */
public final class Correccion {
    private Correccion() {}

    /** Resultado: el código nuevo y un resumen "antes / después" para mostrar al estudiante. */
    public static final class Propuesta {
        public final String nuevoTexto, antes, despues;
        Propuesta(String nuevoTexto, String antes, String despues) { this.nuevoTexto = nuevoTexto; this.antes = antes; this.despues = despues; }
    }

    /** id: E1..E5 del catálogo; linea: línea del error (desde 1); mensaje: texto que muestra Eclipse. */
    public static Propuesta proponer(String id, String fuente, int linea, String mensaje) {
        boolean crlf = fuente.contains("\r\n");
        String src = fuente.replace("\r\n", "\n");
        List<String> l = new ArrayList<>(List.of(src.split("\n", -1)));
        boolean ok;
        switch (id) {
            case "E1": ok = puntoYComa(l, linea); break;
            case "E2": ok = declarar(l, linea, mensaje); break;
            case "E3": ok = cambiarTipo(l, linea, mensaje); break;
            case "E4": ok = agregarReturn(l, linea, mensaje); break;
            case "E5": ok = cerrarLlaves(l); break;
            default: ok = false;
        }
        if (!ok) return null;
        String nuevo = String.join("\n", l);
        if (nuevo.equals(src)) return null;
        return resumen(src, nuevo, crlf);
    }

    private static boolean puntoYComa(List<String> l, int linea) {
        if (linea < 1 || linea > l.size()) return false;
        String s = l.get(linea - 1).replaceAll("\\s+$", "");
        if (s.isEmpty() || s.endsWith(";") || s.endsWith("{") || s.endsWith("}") || s.contains("//")) return false;
        l.set(linea - 1, s + ";");
        return true;
    }

    private static boolean declarar(List<String> l, int linea, String mensaje) {
        Matcher m = Pattern.compile("(?is)^\\s*(\\w+)\\s+(cannot be resolved|no se puede resolver)").matcher(mensaje);
        if (!m.find() || linea < 1 || linea > l.size()) return false;
        String nombre = m.group(1), actual = l.get(linea - 1);
        String sangria = actual.substring(0, actual.length() - actual.stripLeading().length());
        l.add(linea - 1, sangria + "int " + nombre + " = 0;");
        return true;
    }

    private static boolean cambiarTipo(List<String> l, int linea, String mensaje) {
        Matcher m = Pattern.compile("(?is)(type mismatch|discrepancia de tipos).*?(from|de)\\s+(\\w+)\\s+(to|a)\\s+(\\w+)").matcher(mensaje);
        if (!m.find() || linea < 1 || linea > l.size()) return false;
        String desde = m.group(3), hasta = m.group(5), s = l.get(linea - 1);
        Pattern p = Pattern.compile("\\b" + Pattern.quote(hasta) + "\\b(\\s+\\w+\\s*=)");
        Matcher d = p.matcher(s);
        if (!d.find()) return false;
        l.set(linea - 1, s.substring(0, d.start()) + desde + d.group(1) + s.substring(d.end()));
        return true;
    }

    private static boolean agregarReturn(List<String> l, int linea, String mensaje) {
        Matcher m = Pattern.compile("(?is)(result of type|resultado de tipo)\\s+(\\w+)").matcher(mensaje);
        if (!m.find() || linea < 1 || linea > l.size()) return false;
        String tipo = m.group(2), valor;
        switch (tipo) {
            case "int": case "long": case "short": case "byte": valor = "0"; break;
            case "double": case "float": valor = "0.0"; break;
            case "boolean": valor = "false"; break;
            case "char": valor = "' '"; break;
            default: valor = "null";
        }
        int prof = 0; boolean abrio = false;
        for (int i = linea - 1; i < l.size(); i++) {
            String s = l.get(i).replaceAll("\"([^\"\\\\]|\\\\.)*\"", "\"\"");
            for (char c : s.toCharArray()) {
                if (c == '{') { prof++; abrio = true; }
                else if (c == '}') prof--;
            }
            if (abrio && prof == 0) {
                String cierre = l.get(i);
                if (!cierre.trim().equals("}")) return false;
                String sangria = cierre.substring(0, cierre.length() - cierre.stripLeading().length());
                String devolver = valor; /* si hay una variable local de ese tipo, se devuelve la última declarada */
                Pattern decl = Pattern.compile("\\b" + Pattern.quote(tipo) + "\\s+(\\w+)\\s*=");
                for (int j = linea - 1; j < i; j++) { Matcher d = decl.matcher(l.get(j)); while (d.find()) devolver = d.group(1); }
                l.add(i, sangria + "    return " + devolver + ";");
                return true;
            }
        }
        return false;
    }

    private static boolean cerrarLlaves(List<String> l) {
        int abiertas = 0, cerradas = 0;
        for (String s : l) {
            String t = s.replaceAll("\"([^\"\\\\]|\\\\.)*\"", "\"\"").replaceAll("//.*", "");
            for (char c : t.toCharArray()) { if (c == '{') abiertas++; else if (c == '}') cerradas++; }
        }
        if (abiertas <= cerradas) return false;
        while (!l.isEmpty() && l.get(l.size() - 1).trim().isEmpty()) l.remove(l.size() - 1);
        for (int i = 0; i < abiertas - cerradas; i++) l.add("}");
        l.add("");
        return true;
    }

    /** Arma el "antes / después" con las líneas que cambian y una línea de contexto. */
    private static Propuesta resumen(String viejo, String nuevo, boolean crlf) {
        String[] a = viejo.split("\n", -1), b = nuevo.split("\n", -1);
        int ini = 0;
        while (ini < a.length && ini < b.length && a[ini].equals(b[ini])) ini++;
        int fa = a.length - 1, fb = b.length - 1;
        while (fa >= ini && fb >= ini && a[fa].equals(b[fb])) { fa--; fb--; }
        int ctxIni = Math.max(0, ini - 1);
        StringBuilder antes = new StringBuilder(), despues = new StringBuilder();
        for (int i = ctxIni; i < ini; i++) { antes.append(a[i]).append("\n"); despues.append(b[i]).append("\n"); }
        for (int i = ini; i <= fa; i++) antes.append(a[i]).append("\n");
        for (int i = ini; i <= fb; i++) despues.append(b[i]).append("\n");
        if (fa < ini && ini < a.length) antes.append(a[ini]).append("\n");
        if (fb < ini - 0 && ini < b.length && fa < ini) { /* solo se insertaron líneas: ya se muestran arriba */ }
        if (fa < ini && ini < a.length) { /* contexto de la línea siguiente en "después" */
            int pos = fb + 1; if (pos < b.length) despues.append(b[pos]).append("\n"); }
        String n = crlf ? nuevo.replace("\n", "\r\n") : nuevo;
        return new Propuesta(n, antes.toString().stripTrailing(), despues.toString().stripTrailing());
    }
}
