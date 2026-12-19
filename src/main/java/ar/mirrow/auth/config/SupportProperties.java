package ar.mirrow.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

/**
 * Configuración de los reportes enviados desde el portal.
 *
 * @param reportEmail   destinatario de los reportes (SUPPORT_REPORT_EMAIL)
 * @param mailConfigKey clave para cifrar la contraseña SMTP de mail_config (MAIL_CONFIG_KEY)
 * @param logsToken     token compartido para pedir logs a los backends (SUPPORT_LOGS_TOKEN)
 * @param logSources    URL base (sin /api) del backend de cada aplicación, por código
 */
@ConfigurationProperties(prefix = "app.support")
public record SupportProperties(
        String reportEmail,
        String mailConfigKey,
        String logsToken,
        Map<String, String> logSources
) {

    /**
     * Las variables son obligatorias. El binder de @ConfigurationProperties
     * no falla con un placeholder sin resolver (deja el texto "${VAR}"),
     * así que se valida acá para que la aplicación no arranque sin ellas.
     */
    public SupportProperties {
        require(reportEmail, "SUPPORT_REPORT_EMAIL");
        require(mailConfigKey, "MAIL_CONFIG_KEY");
        require(logsToken, "SUPPORT_LOGS_TOKEN");

        logSources = logSources != null ? Map.copyOf(logSources) : Map.of();

        logSources.forEach((code, url) ->
                require(url, "la URL del backend de " + code + " (app.support.log-sources)")
        );
    }

    private static void require(
            String value,
            String variable
    ) {

        if (value == null || value.isBlank() || value.contains("${")) {
            throw new IllegalStateException(
                    "Falta definir " + variable + " (reportes del portal)"
            );
        }
    }
}
