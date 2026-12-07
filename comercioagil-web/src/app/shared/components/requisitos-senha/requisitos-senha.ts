import { Component, computed, input } from '@angular/core';
import { REGRAS_SENHA } from '../../validators/senha.validator';

@Component({
  imports: [],
  selector: 'app-requisitos-senha',
  styleUrl: './requisitos-senha.scss',
  templateUrl: './requisitos-senha.html',
})
export class RequisitosSenha {
  readonly senha = input('');
  readonly confirmacao = input<string | null>(null);

  protected readonly itens = computed(() => {
    const senha = this.senha() ?? '';
    const itens = REGRAS_SENHA.map((regra) => ({ rotulo: regra.rotulo, atendido: regra.atende(senha) }));
    const confirmacao = this.confirmacao();
    if (confirmacao !== null) {
      itens.push({ rotulo: 'Confirmação igual à senha', atendido: senha !== '' && confirmacao === senha });
    }
    return itens;
  });
}
