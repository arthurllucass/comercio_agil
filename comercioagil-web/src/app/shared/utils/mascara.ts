export type TipoMascara = 'cpf' | 'cnpj' | 'cep' | 'telefone';

const PADROES: Record<TipoMascara, string[]> = {
  cpf: ['000.000.000-00'],
  cnpj: ['AA.AAA.AAA/AAAA-00'],
  cep: ['00000-000'],
  telefone: ['(00) 0000-0000', '(00) 00000-0000'],
};

const ACEITA: Record<string, RegExp> = {
  '0': /\d/,
  A: /[0-9A-Z]/,
};

export function limpar(valor: string, tipo: TipoMascara): string {
  const caracteres = tipo === 'cnpj' ? /[0-9A-Z]/ : /\d/;
  const limite = Math.max(...PADROES[tipo].map((padrao) => padrao.replace(/[^0A]/g, '').length));
  return [...valor.toUpperCase()].filter((caractere) => caracteres.test(caractere)).join('').slice(0, limite);
}

export function formatar(valor: string | null | undefined, tipo: TipoMascara): string {
  if (!valor) {
    return '';
  }
  const bruto = limpar(valor, tipo);
  const padroes = PADROES[tipo];
  const padrao = padroes.find((p) => p.replace(/[^0A]/g, '').length >= bruto.length) ?? padroes[padroes.length - 1];

  let resultado = '';
  let posicao = 0;
  for (const simbolo of padrao) {
    if (posicao >= bruto.length) {
      break;
    }
    const regra = ACEITA[simbolo];
    if (regra) {
      if (!regra.test(bruto[posicao])) {
        break;
      }
      resultado += bruto[posicao];
      posicao++;
    } else {
      resultado += simbolo;
    }
  }
  return resultado;
}
