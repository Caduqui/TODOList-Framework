import { HttpErrorResponse } from '@angular/common/http';
import { lerErro } from './erro-api';

describe('lerErro', () => {
  const erro = (status: number, corpo?: unknown) =>
    lerErro(new HttpErrorResponse({ status, error: corpo }));

  it('separa por campo os erros do 422', () => {
    const corpo = {
      mensagem: 'Tarefa inválida',
      erros: [{ campo: 'date', mensagem: 'Data no passado' }],
    };

    expect(erro(422, corpo)).toEqual({
      status: 422,
      mensagem: 'Tarefa inválida',
      campos: { date: 'Data no passado' },
    });
  });

  it('usa a mensagem da API no 400, com o detalhe do parâmetro', () => {
    const corpo = {
      mensagem: 'Consulta inválida',
      erros: [{ campo: 'status', mensagem: 'Status desconhecido' }],
    };

    expect(erro(400, corpo).mensagem).toBe('Consulta inválida: Status desconhecido');
  });

  it('usa um texto próprio no 404', () => {
    expect(erro(404, { mensagem: 'x', erros: [] }).mensagem).toBe('Tarefa não encontrada');
  });

  it('avisa quando não há conexão', () => {
    expect(erro(0, new ProgressEvent('error')).mensagem).toBe('Não foi possível conectar à API');
  });

  it.each([null, '<html>', {}])('usa um texto genérico quando o 500 traz %s', (corpo) => {
    expect(erro(500, corpo)).toEqual({
      status: 500,
      mensagem: 'Ocorreu um erro inesperado. Tente de novo.',
      campos: {},
    });
  });

  it('usa um texto genérico para um erro que não veio da API', () => {
    expect(lerErro(new Error('x')).mensagem).toBe('Ocorreu um erro inesperado. Tente de novo.');
  });
});
