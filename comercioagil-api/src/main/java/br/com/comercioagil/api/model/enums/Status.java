package br.com.comercioagil.api.model.enums;

public enum Status {
    ATIVO("ativo"),
    INATIVO("inativo");

    private String descricao;

    Status(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
