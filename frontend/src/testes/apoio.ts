import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from '../app/app.routes';
import { Tarefa } from '../app/models/tarefa';
import { AGORA } from '../app/services/relogio';
import { environment } from '../environments/environment';

registerLocaleData(localePt);

// O jsdom não implementa a abertura do <dialog>. Foco e Esc só existem no navegador.
HTMLDialogElement.prototype.showModal ??= function () {
  this.open = true;
};
HTMLDialogElement.prototype.close ??= function () {
  this.open = false;
};

/** Quarta-feira: a semana vai de 2030-05-13 a 2030-05-19. */
export const QUARTA = new Date(2030, 4, 15, 10, 30, 45);

export function tarefa(valores: Partial<Tarefa> = {}): Tarefa {
  return {
    id: 1,
    name: 'Curso',
    description: 'Entregar o certificado',
    date: '2030-05-15T18:00',
    priority: 5,
    category: 'Estudos',
    status: 'BACKLOG',
    ...valores,
  };
}

/** Abre uma rota de verdade, com a API simulada e o relógio parado em QUARTA. */
export async function abrir(url: string) {
  TestBed.configureTestingModule({
    providers: [
      provideRouter(routes, withComponentInputBinding()),
      provideHttpClient(),
      provideHttpClientTesting(),
      { provide: AGORA, useValue: () => new Date(QUARTA) },
      { provide: LOCALE_ID, useValue: 'pt' },
    ],
  });
  const harness = await RouterTestingHarness.create(url);
  const api = TestBed.inject(HttpTestingController);
  const tela = harness.fixture.nativeElement as HTMLElement;
  const estavel = () => harness.fixture.whenStable();

  return {
    tela,
    estavel,
    harness,
    /** Espera a única requisição pendente com esse verbo e caminho. */
    requisicao: (metodo: string, caminho: string) =>
      api.expectOne((r) => r.method === metodo && r.url === environment.apiUrl + caminho),
    semRequisicao: (metodo: string, caminho = '/tarefas') =>
      api.expectNone((r) => r.method === metodo && r.url.startsWith(environment.apiUrl + caminho)),
    texto: () => tela.textContent!.replace(/\s+/g, ' '),
    nomes: () => [...tela.querySelectorAll('li h2')].map((nome) => nome.textContent!.trim()),
    botao: (texto: string) =>
      [...tela.querySelectorAll<HTMLElement>('button, a')].find(
        (item) => item.textContent!.replace(/\s+/g, ' ').trim() === texto,
      )!,
  };
}
