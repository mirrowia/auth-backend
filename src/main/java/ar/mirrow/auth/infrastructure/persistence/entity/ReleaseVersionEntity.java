package ar.mirrow.auth.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "release_version")
@Getter
@NoArgsConstructor
public class ReleaseVersionEntity {

    @Id
    @Column(name = "version", nullable = false, length = 20)
    private String version;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @OneToMany(mappedBy = "version", fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    private List<ReleaseChangeEntity> cambios = new ArrayList<>();
}
