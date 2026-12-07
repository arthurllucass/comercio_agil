import { AbstractControl, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';

export const validadorObrigatorio: ValidatorFn = (controle: AbstractControl): ValidationErrors | null =>
  typeof controle.value === 'string' && controle.value.trim() === ''
    ? { required: true }
    : Validators.required(controle);
