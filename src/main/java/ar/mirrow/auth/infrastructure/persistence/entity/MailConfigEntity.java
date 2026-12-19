package ar.mirrow.auth.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Configuración SMTP de una sola fila (id = 1).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "mail_config")
public class MailConfigEntity {

    public static final short SINGLE_ROW_ID = 1;

    @Id
    private Short id;

    @Column(name = "host", nullable = false)
    private String host;

    @Column(name = "port", nullable = false)
    private int port;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "password", nullable = false, length = 2000)
    private String password;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
