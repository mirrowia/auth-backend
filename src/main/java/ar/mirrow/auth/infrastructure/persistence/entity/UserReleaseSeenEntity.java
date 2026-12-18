package ar.mirrow.auth.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "user_release_seen")
public class UserReleaseSeenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "application_id",
            nullable = false
    )
    private ApplicationEntity application;

    @Column(
            name = "last_seen_version",
            nullable = false,
            length = 20
    )
    private String lastSeenVersion;

    @Column(
            name = "seen_at",
            nullable = false
    )
    private LocalDateTime seenAt;
}
