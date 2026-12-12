package cl.aiep.eclipsecodetutor;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.regex.Matcher;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IMarker;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IMarkerResolution;

/** Opción "Explicar este error en español" dentro del Quick Fix. Muestra la explicación con el código del estudiante. */
public class ExplicarErrorResolution implements IMarkerResolution {

    @Override
    public String getLabel() {
        return "Explicar este error en español (Eclipse Code Tutor)";
    }

    @Override
    public void run(IMarker marker) {
        String mensaje = marker.getAttribute(IMarker.MESSAGE, "");
        int linea = marker.getAttribute(IMarker.LINE_NUMBER, -1);
        String textoLinea = leerLinea(marker, linea);

        for (Catalogo.Entrada e : Catalogo.ENTRADAS) {
            Matcher m = e.patron.matcher(mensaje);
            if (m.find()) {
                mostrar(e.nombre, armarTexto(e, m, mensaje, linea, textoLinea));
                return;
            }
        }
        mostrar("Todavía no tengo explicación para este error",
                "Mensaje que muestra Eclipse:\n" + mensaje
                + "\n\nTodavía no sabemos explicar este tipo de error.");
    }

    private String armarTexto(Catalogo.Entrada e, Matcher m, String mensaje, int linea, String textoLinea) {
        StringBuilder sb = new StringBuilder();
        sb.append("¿Qué significa?\n").append(e.rellenar(e.que, m)).append("\n\n");
        if (linea > 0 && !textoLinea.isEmpty()) {
            sb.append("Dónde está el problema (línea ").append(linea).append("):\n    ").append(textoLinea.trim()).append("\n\n");
        }
        sb.append("Cómo arreglarlo, paso a paso:\n");
        int n = 1;
        for (String p : e.pasos) { sb.append("  ").append(n++).append(". ").append(e.rellenar(p, m)).append("\n"); }
        sb.append("\nAsí debería quedar:\n    ").append(e.bueno.replace("\n", "\n    "));
        sb.append("\n\n(Mensaje original que muestra Eclipse, en inglés: ").append(mensaje).append(")");
        return sb.toString();
    }

    private String leerLinea(IMarker marker, int linea) {
        if (linea < 1 || !(marker.getResource() instanceof IFile)) return "";
        IFile f = (IFile) marker.getResource();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(f.getContents(), f.getCharset()))) {
            String s; int i = 1;
            while ((s = r.readLine()) != null) { if (i++ == linea) return s; }
        } catch (Exception ex) { /* si no se puede leer, se explica igual sin mostrar la línea */ }
        return "";
    }

    private void mostrar(String titulo, String texto) {
        MessageDialog.openInformation(Display.getDefault().getActiveShell(), "Eclipse Code Tutor · " + titulo, texto);
    }
}
