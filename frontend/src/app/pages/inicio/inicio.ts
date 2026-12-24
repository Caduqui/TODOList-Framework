import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EstadoCarga } from '../../components/estado-carga/estado-carga';
import { ListaTarefas } from '../../components/lista-tarefas/lista-tarefas';
import { ListagemTarefas } from '../../services/listagem-tarefas';
import { AGORA } from '../../services/relogio';
import { semanaDe } from '../../utils/semana';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-inicio',
  imports: [EstadoCarga, ListaTarefas, RouterLink],
  providers: [ListagemTarefas],
  templateUrl: './inicio.html',
})
export class Inicio {
  private readonly agora = inject(AGORA);
  protected readonly listagem = inject(ListagemTarefas);

  protected readonly tarefas = computed(() => {
    const { inicio, fim } = semanaDe(this.agora());

    return this.listagem.tarefas()?.filter(({ date }) => date >= inicio && date < fim);
  });

  constructor() {
    this.listagem.carregar({ ordenarPor: 'date' });
  }
}
