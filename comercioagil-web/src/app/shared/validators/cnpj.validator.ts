import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function cnpjValido(cnpj: string): boolean {
  if (!/^[0-9A-Z]{12}\d{2}$/.test(cnpj) || /^(.)\1{13}$/.test(cnpj)) {
    return false;
  }
  const valores = [...cnpj].map((caractere) => caractere.charCodeAt(0) - 48);
  const verificador = (quantidade: number): number => {
    let soma = 0;
    let peso = 2;
    for (let indice = quantidade - 1; indice >= 0; indice--) {
      soma += valores[indice] * peso;
      peso = peso === 9 ? 2 : peso + 1;
    }
    const resto = soma % 11;
    return resto < 2 ? 0 : 11 - resto;
  };
  return verificador(12) === valores[12] && verificador(13) === valores[13];
}

export const validadorCnpj: ValidatorFn = (controle: AbstractControl): ValidationErrors | null => {
  const valor = controle.value as string | null;
  if (!valor) {
    return null;
  }
  return cnpjValido(valor) ? null : { cnpj: true };
};
