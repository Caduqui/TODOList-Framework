import { HttpErrorResponse } from '@angular/common/http';
import { ErroApi } from '../models/erro-api';

interface CorpoErro {
  mensagem?: string;
  erros?: { campo: string; mensagem: string }[];
}

const GENERICA = 'Ocorreu um erro inesperado. Tente de novo.';

export function lerErro(erro: unknown): ErroApi {
  if (!(erro instanceof HttpErrorResponse)) {
    return { status: -1, mensagem: GENERICA, campos: {} };
  }

  if (erro.status === 0) {
    return { status: 0, mensagem: 'Não foi possível conectar à API', campos: {} };
  }

  const corpo = erro.error as CorpoErro | null;
  const erros = corpo?.erros ?? [];
  const campos = Object.fromEntries(erros.map(({ campo, mensagem }) => [campo, mensagem]));

  return { status: erro.status, mensagem: escolherMensagem(erro.status, corpo, erros), campos };
}

function escolherMensagem(
  status: number,
  corpo: CorpoErro | null,
  erros: { mensagem: string }[],
): string {
  if (status === 404) {
    return 'Tarefa não encontrada';
  }

  if (!corpo?.mensagem) {
    return GENERICA;
  }

  // No 400 não há campo de formulário onde mostrar o detalhe.
  return status === 400 && erros.length > 0
    ? `${corpo.mensagem}: ${erros.map(({ mensagem }) => mensagem).join('; ')}`
    : corpo.mensagem;
}
