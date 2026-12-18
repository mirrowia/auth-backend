package ar.mirrow.auth.application.service.releasenotes;

import ar.mirrow.auth.application.dto.releasenotes.ReleaseNotesResponse;
import ar.mirrow.auth.domain.model.ReleaseVersion;
import ar.mirrow.auth.domain.repository.ReleaseVersionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class PublishedReleaseNotesService {

    private final ReleaseVersionRepository repository;

    private final String applicationCode;

    public PublishedReleaseNotesService(
            ReleaseVersionRepository repository,
            @Value("${app.application-code}") String applicationCode
    ) {
        this.repository = repository;
        this.applicationCode = applicationCode;
    }

    /** Versiones de la más nueva a la más vieja. */
    public ReleaseNotesResponse obtenerNovedades() {

        List<ReleaseNotesResponse.Version> versiones =
                repository.obtenerVersiones()
                        .stream()
                        .sorted(Comparator.comparing(ReleaseVersion::version, PublishedReleaseNotesService::compararVersiones).reversed())
                        .map(version -> new ReleaseNotesResponse.Version(
                                version.version(),
                                version.fecha().toString(),
                                version.cambios()
                                        .stream()
                                        .map(cambio -> new ReleaseNotesResponse.Cambio(cambio.tipo(), cambio.texto()))
                                        .toList()
                        ))
                        .toList();

        return new ReleaseNotesResponse(applicationCode, versiones);
    }

    /** Compara versiones X.Y.Z numéricamente (1.10.0 es mayor que 1.9.0). */
    static int compararVersiones(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");

        for (int i = 0; i < Math.max(pa.length, pb.length); i++) {
            int diff = Integer.compare(parte(pa, i), parte(pb, i));
            if (diff != 0) {
                return diff;
            }
        }

        return 0;
    }

    private static int parte(String[] partes, int index) {
        if (index >= partes.length) {
            return 0;
        }
        try {
            return Integer.parseInt(partes[index]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
