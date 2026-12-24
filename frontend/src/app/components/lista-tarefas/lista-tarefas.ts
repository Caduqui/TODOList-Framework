import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { Component, contentChild, inject, input, TemplateRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Tarefa } from '../../models/tarefa';
import { AGORA } from '../../services/relogio';
import { emMinutos } from '../../utils/semana';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-lista-tarefas',
  imports: [DatePipe, NgTemplateOutlet, RouterLink],
  templateUrl: './lista-tarefas.html',
  styleUrl: './lista-tarefas.css',
})
export class ListaTarefas {
  private readonly agora = inject(AGORA);

  readonly tarefas = input.required<Tarefa[]>();
  readonly atualizando = input(false);

  /** O que mostrar sem tarefas: cada página passa o seu <ng-template #vazia>. */
  protected readonly vazia = contentChild.required<TemplateRef<unknown>>('vazia');

  protected vencida(tarefa: Tarefa): boolean {
    return tarefa.status !== 'DONE' && tarefa.date < emMinutos(this.agora());
  }
}
