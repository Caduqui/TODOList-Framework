import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';
import { emMinutos } from './semana';

// Todo erro tem a chave "mensagem", como os que chegam da API no 422.
export const comMensagem = (mensagem: string): ValidationErrors => ({ mensagem });

export function textoObrigatorio(mensagem: string): ValidatorFn {
  return ({ value }: AbstractControl) => (/\S/.test(value) ? null : comMensagem(mensagem));
}

export const prioridadeValida: ValidatorFn = ({ value }) =>
  Number.isInteger(value) && value >= 1 && value <= 5
    ? null
    : comMensagem('A prioridade deve ser um número inteiro de 1 a 5');

/** Uma data que não mudou é aceita mesmo no passado: a tarefa vencida pode ser editada. */
export function dataNaoAnterior(agora: () => Date, dataGravada: () => string | null): ValidatorFn {
  return ({ value }) => {
    if (!value) {
      return comMensagem('Informe a data de término');
    }

    if (!/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(value)) {
      return comMensagem('Data de término inválida');
    }

    return value === dataGravada() || value >= emMinutos(agora())
      ? null
      : comMensagem('A data de término não pode ser anterior ao momento atual');
  };
}
