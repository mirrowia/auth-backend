package ar.mirrow.auth.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "release_change")
@Getter
@NoArgsConstructor
public class ReleaseChangeEntity {

    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version", nullable = false)
    private ReleaseVersionEntity version;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "texto", nullable = false, length = 1000)
    private String texto;
}
