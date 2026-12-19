package ar.mirrow.auth.application.service.support;

import ar.mirrow.auth.config.SupportProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.zip.GZIPOutputStream;

/**
 * Obtiene los logs del día de una aplicación, comprimidos en gzip.
 * Los de AUTH se leen del archivo propio; los demás se piden al
 * backend de la aplicación (GET /api/internal/logs/today con
 * el encabezado X-Support-Token).
 */
@Slf4j
@Service
public class SupportLogService {

    static final String TOKEN_HEADER = "X-Support-Token";

    /** Límite del adjunto comprimido, para no superar el tamaño de un correo. */
    private static final long MAX_COMPRESSED_BYTES = 15L * 1024 * 1024;

    private final SupportProperties properties;

    private final String ownApplicationCode;

    private final Path ownLogFile;

    private final RestClient restClient;

    public SupportLogService(
            SupportProperties properties,
            @Value("${app.application-code}") String ownApplicationCode,
            // Misma propiedad y valor por defecto que logback-spring.xml
            @Value("${logging.app.path:./logs}") String logPath
    ) {

        this.properties = properties;
        this.ownApplicationCode = ownApplicationCode;
        this.ownLogFile = Path.of(logPath, "auth.log");

        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(
                        HttpClient.newBuilder()
                                .connectTimeout(Duration.ofSeconds(5))
                                .build()
                );
        requestFactory.setReadTimeout(Duration.ofSeconds(60));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    /**
     * @return los logs comprimidos, o el motivo por el que no se pudieron obtener
     */
    public LogResult fetchToday(
            String applicationCode
    ) {

        String fileName =
                "logs-" + applicationCode + "-" + LocalDate.now() + ".log.gz";

        try {
            byte[] data = ownApplicationCode.equalsIgnoreCase(applicationCode)
                    ? readOwnLogs()
                    : fetchRemoteLogs(applicationCode);

            if (data.length > MAX_COMPRESSED_BYTES) {
                return LogResult.error(
                        "Los logs comprimidos superan los "
                                + (MAX_COMPRESSED_BYTES / 1024 / 1024) + " MB"
                );
            }

            return LogResult.ok(fileName, data);

        } catch (Exception exception) {

            log.warn(
                    "No se pudieron obtener los logs de {}: {}",
                    applicationCode,
                    exception.getMessage()
            );

            return LogResult.error(
                    "No se pudieron obtener los logs: " + exception.getMessage()
            );
        }
    }

    private byte[] readOwnLogs() throws IOException {

        if (!Files.isRegularFile(ownLogFile)) {
            throw new IOException("no existe el archivo " + ownLogFile.toAbsolutePath());
        }

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try (InputStream in = Files.newInputStream(ownLogFile);
             OutputStream gzip = new GZIPOutputStream(buffer)) {
            in.transferTo(gzip);
        }

        return buffer.toByteArray();
    }

    private byte[] fetchRemoteLogs(
            String applicationCode
    ) {

        String baseUrl = properties.logSources().get(applicationCode);

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException(
                    "no hay un backend configurado para " + applicationCode
                            + " (app.support.log-sources)"
            );
        }

        byte[] body = restClient.get()
                .uri(baseUrl.replaceAll("/+$", "") + "/api/internal/logs/today")
                .header(TOKEN_HEADER, properties.logsToken())
                .retrieve()
                .body(byte[].class);

        if (body == null || body.length == 0) {
            throw new IllegalStateException("el backend devolvió una respuesta vacía");
        }

        return body;
    }

    public record LogResult(
            String fileName,
            byte[] data,
            String error
    ) {

        static LogResult ok(String fileName, byte[] data) {
            return new LogResult(fileName, data, null);
        }

        static LogResult error(String error) {
            return new LogResult(null, null, truncate(error));
        }

        public boolean success() {
            return error == null;
        }

        private static String truncate(String value) {
            return value != null && value.length() > 1000 ? value.substring(0, 1000) : value;
        }
    }
}
