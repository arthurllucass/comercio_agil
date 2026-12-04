package br.com.comercioagil.api.dto.cliente.request;

import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;

public record UpdateClienteDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @NotNull(message = "O tipo de pessoa é obrigatório") ClientType tipo,

        @NotBlank(message = "O documento é obrigatório")
        @Pattern(
                regexp = "\\d{11}|[0-9A-Z]{12}\\d{2}",
                message =
                        "O documento deve conter 11 dígitos (CPF) ou 14 caracteres (CNPJ), sem pontuação e com letras maiúsculas")
        String documento,

        @Email(message = "E-mail inválido") @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email,

        @NotBlank(message = "O telefone é obrigatório")
        @Pattern(regexp = "\\d{10,11}", message = "O telefone deve conter 10 ou 11 dígitos, com DDD e sem pontuação")
        String telefone,

        @NotBlank(message = "O CEP é obrigatório")
        @Pattern(regexp = "\\d{8}", message = "O CEP deve conter 8 dígitos, sem pontuação")
        String cep,

        @NotBlank(message = "O logradouro é obrigatório")
        @Size(max = 150, message = "O logradouro deve ter no máximo 150 caracteres")
        String logradouro,

        @NotBlank(message = "O número é obrigatório")
        @Size(max = 20, message = "O número deve ter no máximo 20 caracteres")
        String numero,

        @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres")
        String complemento,

        @NotBlank(message = "O bairro é obrigatório")
        @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres")
        String bairro,

        @NotBlank(message = "A cidade é obrigatória")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "A UF é obrigatória")
        @Pattern(
                regexp = "AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO",
                message = "UF inválida")
        String uf,

        @NotNull(message = "O status é obrigatório") Status status) {

    @CPF(message = "CPF inválido")
    public String getCpf() {
        return tipo == ClientType.PESSOA_FISICA ? documento : null;
    }

    @CNPJ(format = CNPJ.Format.ALPHANUMERIC, message = "CNPJ inválido")
    public String getCnpj() {
        return tipo == ClientType.PESSOA_JURIDICA ? documento : null;
    }
}
