import { Injectable, signal } from '@angular/core';

export interface MensagemAtual {
  texto: string;
  tipo: 'informacao' | 'sucesso' | 'erro';
}

const DURACAO_MS = { informacao: 3000, sucesso: 6000, erro: 6000 };

/**
 * @author Guilherme Lima Conte
 */
@Injectable({ providedIn: 'root' })
export class MensagemService {
  private readonly _atual = signal<MensagemAtual | null>(null);
  private prazo?: ReturnType<typeof setTimeout>;

  readonly atual = this._atual.asReadonly();

  sucesso(texto: string): void {
    this.mostrar({ texto, tipo: 'sucesso' });
  }

  erro(texto: string): void {
    this.mostrar({ texto, tipo: 'erro' });
  }

  /** Não substitui o resultado de uma ação: depois de salvar, a lista recarrega em seguida. */
  informar(texto: string): void {
    const atual = this._atual();

    if (atual === null || atual.tipo === 'informacao') {
      this.mostrar({ texto, tipo: 'informacao' });
    }
  }

  limpar(): void {
    clearTimeout(this.prazo);
    this._atual.set(null);
  }

  private mostrar(mensagem: MensagemAtual): void {
    clearTimeout(this.prazo);
    this._atual.set(mensagem);
    this.prazo = setTimeout(() => this.limpar(), DURACAO_MS[mensagem.tipo]);
  }
}
