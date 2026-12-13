package cl.aiep.eclipsecodetutor;

import org.eclipse.core.resources.IMarker;
import org.eclipse.ui.IMarkerResolution;
import org.eclipse.ui.IMarkerResolutionGenerator;

/** Eclipse llama a esta clase cuando el estudiante abre el Quick Fix sobre un error de Java. */
public class ExplicadorMarkerResolutionGenerator implements IMarkerResolutionGenerator {
    @Override
    public IMarkerResolution[] getResolutions(IMarker marker) {
        return new IMarkerResolution[] { new ExplicarErrorResolution(), new CorregirErrorResolution() };
    }
}
