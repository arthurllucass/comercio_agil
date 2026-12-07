import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export interface RegraSenha {
  rotulo: string;
  atende: (senha: string) => boolean;
}

export const REGRAS_SENHA: RegraSenha[] = [
  { rotulo: 'Entre 8 e 72 caracteres', atende: (senha) => senha.length >= 8 && senha.length <= 72 },
  { rotulo: 'Uma letra maiúscula', atende: (senha) => /[A-Z]/.test(senha) },
  { rotulo: 'Uma letra minúscula', atende: (senha) => /[a-z]/.test(senha) },
  { rotulo: 'Um número', atende: (senha) => /\d/.test(senha) },
  { rotulo: 'Um caractere especial', atende: (senha) => /[^a-zA-Z0-9]/.test(senha) },
];

export const validadorSenha: ValidatorFn = (controle: AbstractControl): ValidationErrors | null => {
  const valor = (controle.value as string | null) ?? '';
  if (!valor) {
    return null;
  }
  return REGRAS_SENHA.every((regra) => regra.atende(valor)) ? null : { senha: true };
};
