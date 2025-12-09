package br.com.softtek.challengersofttek.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RoleEnums {
    RH("RH"),
    GESTOR("Gestor");

    private final String descricao;

    @Override
    public String toString() {
        return descricao;
    }
}
