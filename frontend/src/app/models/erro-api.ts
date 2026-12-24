export interface ErroApi {
  /** Código HTTP, ou 0 quando não houve resposta. */
  status: number;
  mensagem: string;
  campos: Record<string, string>;
}
