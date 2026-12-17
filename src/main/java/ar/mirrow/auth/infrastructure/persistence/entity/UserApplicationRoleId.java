package ar.mirrow.auth.infrastructure.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class UserApplicationRoleId
        implements Serializable {

    private Long user;
    private Long application;
    private Long role;
}