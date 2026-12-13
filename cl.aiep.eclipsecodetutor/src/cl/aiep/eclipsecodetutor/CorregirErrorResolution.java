package cl.aiep.eclipsecodetutor;

import java.util.regex.Matcher;

import org.eclipse.core.resources.IMarker;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.text.IDocument;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IMarkerResolution;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.ide.IDE;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.texteditor.ITextEditor;

/** Opción "Corregir con vista previa": muestra cómo quedaría el código y solo lo cambia si el estudiante acepta. */
public class CorregirErrorResolution implements IMarkerResolution {

    @Override
    public String getLabel() {
        return "Corregir con vista previa (Eclipse Code Tutor)";
    }

    @Override
    public void run(IMarker marker) {
        String mensaje = marker.getAttribute(IMarker.MESSAGE, "");
        int linea = marker.getAttribute(IMarker.LINE_NUMBER, -1);
        var shell = Display.getDefault().getActiveShell();

        String id = null;
        for (Catalogo.Entrada e : Catalogo.ENTRADAS) {
            Matcher m = e.patron.matcher(mensaje);
            if (m.find()) { id = e.id; break; }
        }
        /* Abre (o trae al frente) el archivo donde está el error; así se corrige el archivo correcto aunque el estudiante haya elegido el error desde la pestaña Problems. */
        IEditorPart editor = null;
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
            editor = IDE.openEditor(page, marker);
        } catch (Exception ex) { /* si no se puede abrir, se avisa más abajo */ }
        if (id == null || !(editor instanceof ITextEditor)) {
            MessageDialog.openInformation(shell, "Eclipse Code Tutor", "Todavía no puedo corregir este error solo. Usa la opción «Explicar este error en español» y sigue los pasos.");
            return;
        }
        ITextEditor te = (ITextEditor) editor;
        IDocument doc = te.getDocumentProvider().getDocument(te.getEditorInput());
        Correccion.Propuesta p = Correccion.proponer(id, doc.get(), linea, mensaje);
        if (p == null) {
            MessageDialog.openInformation(shell, "Eclipse Code Tutor", "No estoy seguro de cómo corregir esto sin cambiar lo que quisiste hacer. Sigue los pasos de la explicación para corregirlo tú.");
            return;
        }
        String texto = "Así se ve ahora:\n\n" + p.antes + "\n\nAsí quedaría:\n\n" + p.despues + "\n\n¿Quieres aplicar este cambio?\n(Podrás deshacerlo con Ctrl+Z.)";
        if (!MessageDialog.openQuestion(shell, "Eclipse Code Tutor · Vista previa de la corrección", texto)) return;

        String viejo = doc.get(), nuevo = p.nuevoTexto;
        int ini = 0;
        while (ini < viejo.length() && ini < nuevo.length() && viejo.charAt(ini) == nuevo.charAt(ini)) ini++;
        int fv = viejo.length(), fn = nuevo.length();
        while (fv > ini && fn > ini && viejo.charAt(fv - 1) == nuevo.charAt(fn - 1)) { fv--; fn--; }
        try {
            doc.replace(ini, fv - ini, nuevo.substring(ini, fn));
        } catch (Exception ex) {
            MessageDialog.openError(shell, "Eclipse Code Tutor", "No pude aplicar el cambio: " + ex.getMessage());
        }
    }
}
