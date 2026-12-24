import { Location } from '@angular/common';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { abrir, tarefa } from '../../../testes/apoio';

describe('Tarefas', () => {
  type Pagina = Awaited<ReturnType<typeof abrir>>;

  const campo = (pagina: Pagina, rotulo: string) => {
    const label = [...pagina.tela.querySelectorAll('label')].find((item) =>
      item.textContent!.trim().startsWith(rotulo),
    )!;
    return pagina.tela.querySelector<HTMLSelectElement>(`#${label.htmlFor}`)!;
  };

  async function escolher(pagina: Pagina, rotulo: string, valor: string) {
    const select = campo(pagina, rotulo);
    select.value = valor;
    select.dispatchEvent(new Event('change'));
    await pagina.estavel();
  }

  async function abrirCom(url: string, tarefas = [tarefa()]) {
    const pagina = await abrir(url);
    const listagem = pagina.requisicao('GET', '/tarefas');
    pagina.requisicao('GET', '/categorias').flush([
      { id: 1, nome: 'Casa' },
      { id: 2, nome: 'Estudos' },
    ]);
    listagem.flush(tarefas);
    await pagina.estavel();
    return { pagina, params: listagem.request.params.toString() };
  }

  it('sem escolhas usa o padrão da API e mantém a ordem recebida', async () => {
    const { pagina, params } = await abrirCom('/tarefas', [
      tarefa({ id: 2, name: 'B' }),
      tarefa({ id: 1, name: 'A', date: '2031-01-01T00:00' }),
    ]);

    expect(params).toBe('');
    expect(pagina.nomes()).toEqual(['B', 'A']);
    expect(campo(pagina, 'Ordenar por').value).toBe('priority');
    expect(campo(pagina, 'Direção').value).toBe('desc');
  });

  it('filtrar e ordenar muda a requisição e a URL', async () => {
    const { pagina } = await abrirCom('/tarefas');

    await escolher(pagina, 'Status', 'TODO');
    pagina.requisicao('GET', '/tarefas').flush([]);
    await escolher(pagina, 'Ordenar por', 'date');

    const { params } = pagina.requisicao('GET', '/tarefas').request;
    expect(params.toString()).toBe('status=TODO&ordenarPor=date');
    expect(TestBed.inject(Router).url).toBe('/tarefas?status=TODO&ordenarPor=date');
    expect(campo(pagina, 'Direção').value).toBe('asc');
  });

  it('trocar a ordenação volta à direção padrão dela', async () => {
    const { pagina } = await abrirCom('/tarefas?ordenarPor=name&direcao=desc');

    await escolher(pagina, 'Ordenar por', 'date');

    expect(pagina.requisicao('GET', '/tarefas').request.params.toString()).toBe('ordenarPor=date');
  });

  it('abrir com as escolhas na URL as mantém na tela e na requisição', async () => {
    const { pagina, params } = await abrirCom(
      '/tarefas?categoria=estudos&prioridade=3&status=DOING&ordenarPor=name&direcao=desc',
    );

    expect(params).toBe('categoria=estudos&prioridade=3&status=DOING&ordenarPor=name&direcao=desc');
    expect(
      ['Categoria', 'Prioridade', 'Status', 'Ordenar por', 'Direção'].map((rotulo) =>
        campo(pagina, rotulo).selectedOptions[0].textContent!.trim(),
      ),
    ).toEqual(['Estudos', '3', 'DOING', 'Nome', 'Decrescente']);
  });

  it('o botão Voltar desfaz a última escolha', async () => {
    const { pagina } = await abrirCom('/tarefas');
    await escolher(pagina, 'Status', 'TODO');
    pagina.requisicao('GET', '/tarefas').flush([]);

    // Na aplicação, quem liga o roteador ao histórico é a navegação inicial.
    TestBed.inject(Router).setUpLocationChangeListener();
    TestBed.inject(Location).back();
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/tarefas'));
    await pagina.estavel();

    expect(pagina.requisicao('GET', '/tarefas').request.params.toString()).toBe('');
    expect(campo(pagina, 'Status').value).toBe('');
  });

  it('filtro sem resultado permite limpar os filtros', async () => {
    const { pagina } = await abrirCom('/tarefas?status=DONE', []);
    expect(pagina.texto()).toContain('Nenhuma tarefa encontrada');

    pagina.botao('Limpar filtros').click();
    await pagina.estavel();

    expect(pagina.requisicao('GET', '/tarefas').request.params.toString()).toBe('');
  });

  it('sem tarefas e sem filtro, convida a criar em vez de limpar', async () => {
    const { pagina } = await abrirCom('/tarefas?ordenarPor=date', []);

    expect(pagina.botao('Criar tarefa').getAttribute('href')).toBe('/tarefas/nova');
    expect(pagina.botao('Limpar filtros')).toBeUndefined();
  });

  it('parâmetro inválido na URL mostra o erro da API e permite limpar', async () => {
    const pagina = await abrir('/tarefas?status=ABC');
    pagina.requisicao('GET', '/categorias').flush([]);
    pagina.requisicao('GET', '/tarefas').flush(
      {
        mensagem: 'Consulta inválida',
        erros: [{ campo: 'status', mensagem: 'Status inválido' }],
      },
      { status: 400, statusText: 'Bad Request' },
    );
    await pagina.estavel();
    expect(pagina.texto()).toContain('Consulta inválida: Status inválido');

    pagina.botao('Limpar filtros').click();
    await pagina.estavel();
    pagina.requisicao('GET', '/tarefas').flush([tarefa()]);
    await pagina.estavel();

    expect(pagina.nomes()).toEqual(['Curso']);
  });

  it('descarta a resposta de uma consulta que já mudou', async () => {
    const { pagina } = await abrirCom('/tarefas');
    await escolher(pagina, 'Status', 'TODO');
    const antiga = pagina.requisicao('GET', '/tarefas');
    await escolher(pagina, 'Status', 'DONE');

    expect(antiga.cancelled).toBe(true);
  });
});
