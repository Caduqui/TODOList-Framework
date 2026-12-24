import { inject, Injectable, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, map, of, Subject, switchMap } from 'rxjs';
import { ErroApi } from '../models/erro-api';
import { ConsultaTarefas, Tarefa } from '../models/tarefa';
import { lerErro } from '../utils/erro-api';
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
  private readonly pedidos = new Subject<ConsultaTarefas>();
  private consulta: ConsultaTarefas = {};

  private readonly _tarefas = signal<Tarefa[] | null>(null);
  private readonly _erro = signal<ErroApi | null>(null);
  private readonly _carregando = signal(false);

  /** null enquanto não houver resposta. */
  readonly tarefas = this._tarefas.asReadonly();
  readonly erro = this._erro.asReadonly();
  readonly carregando = this._carregando.asReadonly();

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
}
