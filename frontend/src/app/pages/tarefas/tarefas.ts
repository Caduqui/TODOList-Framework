import { Component, computed, inject } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, ParamMap, Router, RouterLink } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { EstadoCarga } from '../../components/estado-carga/estado-carga';
import { FiltrosTarefas } from '../../components/filtros-tarefas/filtros-tarefas';
import { ListaTarefas } from '../../components/lista-tarefas/lista-tarefas';
import { Categoria } from '../../models/categoria';
import { ConsultaTarefas } from '../../models/tarefa';
import { CategoriaService } from '../../services/categoria.service';
import { ListagemTarefas } from '../../services/listagem-tarefas';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-tarefas',
  imports: [EstadoCarga, FiltrosTarefas, ListaTarefas, RouterLink],
  providers: [ListagemTarefas],
  templateUrl: './tarefas.html',
})
export class Tarefas {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  protected readonly listagem = inject(ListagemTarefas);

  private readonly consulta$ = this.rota.queryParamMap.pipe(map(lerConsulta));
  protected readonly consulta = toSignal(this.consulta$, { initialValue: {} as ConsultaTarefas });

  protected readonly filtrada = computed(() => {
    const { categoria, prioridade, status } = this.consulta();

    return Boolean(categoria || prioridade || status);
  });

  // Sem as categorias, a lista e os outros filtros continuam úteis.
  protected readonly categorias = toSignal(
    inject(CategoriaService)
      .listar()
      .pipe(catchError(() => of<Categoria[]>([]))),
    { initialValue: [] },
  );

  constructor() {
    this.consulta$
      .pipe(takeUntilDestroyed())
      .subscribe((consulta) => this.listagem.carregar(consulta));
  }

  // A URL guarda as escolhas; a mudança dela é que recarrega a lista.
  protected mudarConsulta(mudanca: ConsultaTarefas): void {
    const queryParams = Object.fromEntries(
      Object.entries(mudanca).map(([campo, valor]) => [campo, valor || null]),
    );

    this.router.navigate([], {
      relativeTo: this.rota,
      queryParams,
      queryParamsHandling: 'merge',
    });
  }

  protected limpar(): void {
    this.router.navigate([], { relativeTo: this.rota, queryParams: {} });
  }
}

function lerConsulta(params: ParamMap): ConsultaTarefas {
  const ler = (campo: keyof ConsultaTarefas) => params.get(campo) ?? undefined;

  return {
    categoria: ler('categoria'),
    prioridade: ler('prioridade'),
    status: ler('status'),
    ordenarPor: ler('ordenarPor'),
    direcao: ler('direcao'),
  };
}
