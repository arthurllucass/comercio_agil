package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.empresa.response.EmpresaResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.integration.OpenCnpjClient;
import br.com.comercioagil.api.integration.OpenCnpjResponse;
import br.com.comercioagil.api.integration.OpenCnpjTelefoneResponse;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class EmpresaService {

    private static final Pattern FORMATO_CNPJ = Pattern.compile("[0-9A-Z]{12}\\d{2}");

    private final OpenCnpjClient openCnpjClient;

    public EmpresaService(OpenCnpjClient openCnpjClient) {
        this.openCnpjClient = openCnpjClient;
    }

    public EmpresaResponseDTO findByCnpj(String cnpj) {
        String cnpjSemPontuacao = cnpj.replaceAll("[.\\-/\\s]", "").toUpperCase();

        if (!FORMATO_CNPJ.matcher(cnpjSemPontuacao).matches() || !digitosVerificadoresValidos(cnpjSemPontuacao)) {
            throw new BusinessException("CNPJ inválido. Informe um CNPJ válido com 14 caracteres");
        }

        OpenCnpjResponse resposta = openCnpjClient
                .findByCnpj(cnpjSemPontuacao)
                .orElseThrow(() -> new ResourceNotFoundException("CNPJ não encontrado"));

        return new EmpresaResponseDTO(
                cnpjSemPontuacao,
                valorOuNulo(resposta.razaoSocial()),
                valorOuNulo(resposta.email()),
                telefone(resposta.telefones()),
                valorOuNulo(resposta.cep()),
                logradouro(resposta.tipoLogradouro(), resposta.logradouro()),
                valorOuNulo(resposta.numero()),
                valorOuNulo(resposta.complemento()),
                valorOuNulo(resposta.bairro()),
                valorOuNulo(resposta.municipio()),
                valorOuNulo(resposta.uf()));
    }

    private boolean digitosVerificadoresValidos(String cnpj) {
        return calcularDigito(cnpj, 12) == cnpj.charAt(12) - '0' && calcularDigito(cnpj, 13) == cnpj.charAt(13) - '0';
    }

    private int calcularDigito(String cnpj, int quantidadeCaracteres) {
        int soma = 0;
        int peso = 2;

        for (int i = quantidadeCaracteres - 1; i >= 0; i--) {
            soma += (cnpj.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }

        int resto = soma % 11;

        return resto < 2 ? 0 : 11 - resto;
    }

    private String telefone(List<OpenCnpjTelefoneResponse> telefones) {
        if (telefones == null) {
            return null;
        }

        return telefones.stream()
                .filter(telefone -> !Boolean.TRUE.equals(telefone.fax()))
                .map(telefone -> valorOuNulo(apenasDigitos(telefone.ddd()) + apenasDigitos(telefone.numero())))
                .filter(telefone -> telefone != null)
                .findFirst()
                .orElse(null);
    }

    private String apenasDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    private String logradouro(String tipoLogradouro, String logradouro) {
        String nome = valorOuNulo(logradouro);

        if (nome == null) {
            return null;
        }

        String tipo = valorOuNulo(tipoLogradouro);

        return tipo == null ? nome : tipo + " " + nome;
    }

    private String valorOuNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().replaceAll("\\s+", " ");
    }
}
