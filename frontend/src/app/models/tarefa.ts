export const STATUS_TAREFA = ['BACKLOG', 'TODO', 'DOING', 'DONE'] as const;
export const PRIORIDADES = [1, 2, 3, 4, 5] as const;

export type StatusTarefa = (typeof STATUS_TAREFA)[number];

export interface DadosTarefa {
  name: string;
  description: string;
  /** Formato do datetime-local: aaaa-mm-ddThh:mm, sem fuso. */
  date: string;
  priority: number;
  category: string;
  status: StatusTarefa;
}

export interface Tarefa extends DadosTarefa {
  id: number;
}

/** Texto livre porque vem da URL: quem recusa um valor inválido é a API. */
export interface ConsultaTarefas {
  categoria?: string;
  prioridade?: string;
  status?: string;
  ordenarPor?: string;
  direcao?: string;
}
