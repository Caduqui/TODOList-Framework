import { Component, computed, input, output } from '@angular/core';
import { Categoria } from '../../models/categoria';
import { ConsultaTarefas, PRIORIDADES, STATUS_TAREFA } from '../../models/tarefa';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-filtros-tarefas',
  templateUrl: './filtros-tarefas.html',
  styleUrl: './filtros-tarefas.css',
})
export class FiltrosTarefas {
  readonly consulta = input.required<ConsultaTarefas>();
  readonly categorias = input.required<Categoria[]>();
  readonly mudar = output<ConsultaTarefas>();

  protected readonly status = STATUS_TAREFA;
  protected readonly prioridades = PRIORIDADES;
  protected readonly ordenacoes = [
    { valor: 'priority', texto: 'Prioridade' },
    { valor: 'date', texto: 'Data' },
    { valor: 'name', texto: 'Nome' },
  ];

  protected readonly ordenarPor = computed(() => this.consulta().ordenarPor || 'priority');

  // Sem direção escolhida, mostra a que a API usa para cada ordenação.
  protected readonly direcao = computed(
    () => this.consulta().direcao || (this.ordenarPor() === 'priority' ? 'desc' : 'asc'),
  );

  protected mesmaCategoria(nome: string): boolean {
    return nome.toLowerCase() === this.consulta().categoria?.toLowerCase();
  }

  protected escolher(campo: keyof ConsultaTarefas, evento: Event): void {
    const valor = (evento.target as HTMLSelectElement).value;

    this.mudar.emit({ [campo]: valor });
  }

  protected escolherOrdenacao(evento: Event): void {
    const valor = (evento.target as HTMLSelectElement).value;

    this.mudar.emit({ ordenarPor: valor === 'priority' ? '' : valor, direcao: '' });
  }
}
