import { FormControl, ValidatorFn } from '@angular/forms';
import { dataNaoAnterior, prioridadeValida, textoObrigatorio } from './validadores';

const erro = (validador: ValidatorFn, valor: unknown) =>
  validador(new FormControl(valor))?.['mensagem'] ?? null;

describe('textoObrigatorio', () => {
  const validador = textoObrigatorio('Informe o nome');

  it.each(['', '   ', '\n\t'])('recusa %j', (valor) => {
    expect(erro(validador, valor)).toBe('Informe o nome');
  });

  it('aceita texto com espaços nas pontas', () => {
    expect(erro(validador, ' a ')).toBeNull();
  });
});

describe('prioridadeValida', () => {
  it.each([null, 0, 6, 2.5, -1])('recusa %j', (valor) => {
    expect(erro(prioridadeValida, valor)).toBe('A prioridade deve ser um número inteiro de 1 a 5');
  });

  it.each([1, 5])('aceita %j', (valor) => {
    expect(erro(prioridadeValida, valor)).toBeNull();
  });
});

describe('dataNaoAnterior', () => {
  const agora = () => new Date(2030, 4, 15, 10, 30, 45);
  const validador = dataNaoAnterior(agora, () => '2030-01-01T08:00');

  it.each([
    ['', 'Informe a data de término'],
    ['12030-05-15T10:30', 'Data de término inválida'],
    ['2030-05-15T10:29', 'A data de término não pode ser anterior ao momento atual'],
  ])('recusa %j', (valor, mensagem) => {
    expect(erro(validador, valor)).toBe(mensagem);
  });

  it('aceita o minuto atual', () => {
    expect(erro(validador, '2030-05-15T10:30')).toBeNull();
  });

  it('aceita uma data passada que já estava gravada', () => {
    expect(erro(validador, '2030-01-01T08:00')).toBeNull();
  });
});
