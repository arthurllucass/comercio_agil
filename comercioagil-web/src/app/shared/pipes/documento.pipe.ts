import { Pipe, PipeTransform } from '@angular/core';
import { TipoMascara, formatar } from '../utils/mascara';

@Pipe({ name: 'documento' })
export class DocumentoPipe implements PipeTransform {
  transform(valor: string | null | undefined, tipo: TipoMascara): string {
    return formatar(valor, tipo);
  }
}
