import { Component } from '@angular/core';
import { IsActiveMatchOptions, RouterLink, RouterLinkActive } from '@angular/router';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-barra-lateral',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './barra-lateral.html',
  styleUrl: './barra-lateral.css',
})
export class BarraLateral {
  protected readonly links = [
    { rota: '/', texto: 'Início' },
    { rota: '/tarefas', texto: 'Tarefas' },
    { rota: '/tarefas/nova', texto: 'Nova tarefa' },
  ];

  // Caminho exato, para /tarefas/nova não destacar Tarefas; os filtros na URL não contam.
  protected readonly comparacao: IsActiveMatchOptions = {
    paths: 'exact',
    queryParams: 'ignored',
    matrixParams: 'ignored',
    fragment: 'ignored',
  };
}
