import { Routes } from '@angular/router';
import { FormularioTarefa } from './pages/formulario-tarefa/formulario-tarefa';
import { Inicio } from './pages/inicio/inicio';
import { NaoEncontrada } from './pages/nao-encontrada/nao-encontrada';
import { Tarefas } from './pages/tarefas/tarefas';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: Inicio, title: 'Início | TODO-List' },
  { path: 'tarefas', component: Tarefas, title: 'Tarefas | TODO-List' },
  { path: 'tarefas/nova', component: FormularioTarefa, title: 'Nova tarefa | TODO-List' },
  { path: 'tarefas/:id/editar', component: FormularioTarefa, title: 'Editar tarefa | TODO-List' },
  { path: '**', component: NaoEncontrada, title: 'Página não encontrada | TODO-List' },
];
