import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';

describe('App', () => {
  async function abrir(url: string) {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(App);
    await TestBed.inject(Router).navigateByUrl(url);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  const titulo = (tela: HTMLElement) => tela.querySelector('h1')?.textContent?.trim();
  const linkAtual = (tela: HTMLElement) =>
    [...tela.querySelectorAll('nav [aria-current="page"]')].map((link) => link.textContent?.trim());

  it.each([
    ['/', 'Tarefas da semana', 'Início'],
    ['/tarefas', 'Tarefas', 'Tarefas'],
    ['/tarefas?status=TODO', 'Tarefas', 'Tarefas'],
    ['/tarefas/nova', 'Nova tarefa', 'Nova tarefa'],
  ])('em %s mostra "%s" e destaca só o link %s', async (url, tituloEsperado, link) => {
    const tela = await abrir(url);

    expect(titulo(tela)).toBe(tituloEsperado);
    expect(linkAtual(tela)).toEqual([link]);
  });

  it('em uma rota inexistente mostra a página não encontrada, com link para o início', async () => {
    const tela = await abrir('/nao/existe');

    expect(titulo(tela)).toBe('Página não encontrada');
    expect(tela.querySelector('main a')?.getAttribute('href')).toBe('/');
    expect(linkAtual(tela)).toEqual([]);
  });

  it('leva o foco ao título ao trocar de página, mas não na abertura', async () => {
    const tela = await abrir('/');
    document.body.appendChild(tela);
    expect(document.activeElement).toBe(document.body);

    await TestBed.inject(Router).navigateByUrl('/tarefas/nova');
    await TestBed.inject(Router).navigateByUrl('/tarefas');
    await vi.waitFor(() => expect(document.activeElement?.textContent?.trim()).toBe('Tarefas'));
    tela.remove();
  });
});
