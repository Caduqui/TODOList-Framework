import { DestroyRef, DOCUMENT, inject, Injectable, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, map, Observable, of, Subject, switchMap } from 'rxjs';
import { ErroApi } from '../models/erro-api';
import { ConsultaTarefas, Tarefa } from '../models/tarefa';
import { lerErro } from '../utils/erro-api';
import { focarTitulo } from '../utils/foco';
import { MensagemService } from './mensagem.service';
import { TarefaService } from './tarefa.service';

/**
 * Estado de uma lista de tarefas na tela. Cada página fornece a sua.
 *
 * @author Guilherme Lima Conte
 */
@Injectable()
export class ListagemTarefas {
  private readonly service = inject(TarefaService);
  private readonly mensagens = inject(MensagemService);
  private readonly documento = inject(DOCUMENT);
  private readonly destruicao = inject(DestroyRef);
  private readonly pedidos = new Subject<ConsultaTarefas>();
  private consulta: ConsultaTarefas = {};

  private readonly _tarefas = signal<Tarefa[] | null>(null);
  private readonly _erro = signal<ErroApi | null>(null);
  private readonly _carregando = signal(false);
  private readonly _ocupada = signal<number | null>(null);

  /** null enquanto não houver resposta. */
  readonly tarefas = this._tarefas.asReadonly();
  readonly erro = this._erro.asReadonly();
  readonly carregando = this._carregando.asReadonly();
  /** Id da tarefa com uma ação em andamento. */
  readonly ocupada = this._ocupada.asReadonly();

  constructor() {
    this.pedidos
      .pipe(
        // Se a consulta mudar antes da resposta, a anterior é descartada.
        switchMap((consulta) =>
          this.service.listar(consulta).pipe(
            map((tarefas) => ({ tarefas, erro: null })),
            catchError((erro) => of({ tarefas: null, erro: lerErro(erro) })),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe(({ tarefas, erro }) => {
        this._carregando.set(false);
        this._tarefas.set(tarefas);
        this._erro.set(erro);

        if (tarefas) {
          this.mensagens.informar('Tarefas carregadas');
        }
      });
  }

  carregar(consulta: ConsultaTarefas): void {
    this.consulta = consulta;
    this.recarregar();
  }

  recarregar(): void {
    this._carregando.set(true);
    this._erro.set(null);
    this.pedidos.next(this.consulta);
  }

  concluir({ id }: Tarefa): void {
    this.executar(id, this.service.concluir(id), (concluida) => {
      this.trocar((tarefas) => tarefas.map((item) => (item.id === id ? concluida : item)));
      this.mensagens.sucesso('Tarefa concluída');
    });
  }

  excluir({ id }: Tarefa): void {
    this.executar(id, this.service.excluir(id), () => {
      this.trocar((tarefas) => tarefas.filter((item) => item.id !== id));
      this.mensagens.sucesso('Tarefa excluída');
    });
  }

  private executar<T>(id: number, acao: Observable<T>, aoConseguir: (resposta: T) => void): void {
    this._ocupada.set(id);
    acao.subscribe({
      next: (resposta) => {
        aoConseguir(resposta);
        this.terminar();
      },
      error: (falha) => {
        const erro = lerErro(falha);
        this.mensagens.erro(erro.mensagem);

        if (erro.status === 404) {
          this.terminar();
        } else {
          this._ocupada.set(null);
        }
      },
    });
  }

  private terminar(): void {
    this._ocupada.set(null);

    // A ação não é cancelada ao sair da página, mas não há mais lista para atualizar.
    if (!this.destruicao.destroyed) {
      // O botão usado some da tela, e o foco se perderia com ele.
      focarTitulo(this.documento, { preventScroll: true });
      this.recarregar();
    }
  }

  private trocar(mudanca: (tarefas: Tarefa[]) => Tarefa[]): void {
    this._tarefas.update((tarefas) => tarefas && mudanca(tarefas));
  }
}
