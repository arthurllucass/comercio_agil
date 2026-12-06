import { Directive, ResourceRef, input } from '@angular/core';
import { Pagina } from '../../../core/models/api.model';

@Directive({ selector: 'ng-template[appLinha]' })
export class LinhaTabela<T> {
  readonly appLinha = input.required<ResourceRef<Pagina<T> | undefined>>();

  static ngTemplateContextGuard<T>(_diretiva: LinhaTabela<T>, contexto: unknown): contexto is { $implicit: T } {
    return true;
  }
}
