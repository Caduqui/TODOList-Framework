import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { abrir, tarefa } from '../../../testes/apoio';
import { MensagemService } from '../../services/mensagem.service';

describe('Formulário de tarefa', () => {
  type Pagina = Awaited<ReturnType<typeof abrir>>;

  const VALIDA: Record<string, string> = {
    name: 'Curso',
    description: 'Entregar o certificado',
    date: '2030-05-15T18:00',
    priority: '5',
    category: 'Estudos',
  };

  const campo = (pagina: Pagina, nome: string) =>
    pagina.tela.querySelector<HTMLInputElement>(`#${nome}`)!;
  const erroDe = (pagina: Pagina, nome: string) =>
    pagina.tela.querySelector(`#erro-${nome}`)?.textContent?.trim();
  const mensagem = () => TestBed.inject(MensagemService).atual()?.texto;
  const url = () => TestBed.inject(Router).url;

  async function preencher(pagina: Pagina, valores: Record<string, string>) {
    for (const [nome, valor] of Object.entries(valores)) {
      campo(pagina, nome).value = valor;
      campo(pagina, nome).dispatchEvent(new Event('input'));
    }
    await pagina.estavel();
  }

  async function salvar(pagina: Pagina) {
    pagina.botao('Salvar tarefa').click();
    await pagina.estavel();
  }

  async function abrirNova() {
    const pagina = await abrir('/tarefas/nova');
    pagina.requisicao('GET', '/categorias').flush([{ id: 1, nome: 'Estudos' }]);
    await pagina.estavel();
    return pagina;
  }

  async function abrirEdicao(gravada = tarefa()) {
    const pagina = await abrir('/tarefas/1/editar');
    pagina.requisicao('GET', '/categorias').flush([]);
    pagina.requisicao('GET', '/tarefas/1').flush(gravada);
    await pagina.estavel();
    return pagina;
  }

  it('começa em BACKLOG, sem erros, e sugere as categorias', async () => {
    const pagina = await abrirNova();

    expect(campo(pagina, 'status').value).toBe('BACKLOG');
    expect(pagina.tela.querySelector('[aria-invalid="true"]')).toBeNull();
    expect(pagina.tela.querySelector('datalist option')?.getAttribute('value')).toBe('Estudos');
  });

  it('cria, avisa e volta para a lista', async () => {
    const pagina = await abrirNova();
    await preencher(pagina, { ...VALIDA, name: ' Curso ' });
    await salvar(pagina);

    const criacao = pagina.requisicao('POST', '/tarefas');
    expect(criacao.request.body).toEqual({
      name: ' Curso ',
      description: 'Entregar o certificado',
      date: '2030-05-15T18:00',
      priority: 5,
      category: 'Estudos',
      status: 'BACKLOG',
    });
    criacao.flush(tarefa(), { status: 201, statusText: 'Created' });
    await pagina.estavel();
    pagina.requisicao('GET', '/tarefas').flush([tarefa()]);

    expect(url()).toBe('/tarefas');
    expect(mensagem()).toBe('Tarefa inserida');
  });

  it('valida enquanto a pessoa digita', async () => {
    const pagina = await abrirNova();

    await preencher(pagina, { name: '  ' });
    expect(erroDe(pagina, 'name')).toBe('Informe o nome');
    expect(erroDe(pagina, 'priority')).toBeUndefined();

    await preencher(pagina, { name: 'Curso' });
    expect(erroDe(pagina, 'name')).toBeUndefined();
  });

  it('com campos inválidos mostra todos os erros, foca o primeiro e não envia', async () => {
    const pagina = await abrirNova();
    document.body.appendChild(pagina.harness.fixture.nativeElement);
    await preencher(pagina, { ...VALIDA, name: ' ', priority: '6' });
    await salvar(pagina);

    expect(erroDe(pagina, 'name')).toBe('Informe o nome');
    expect(erroDe(pagina, 'priority')).toContain('1 a 5');
    expect(campo(pagina, 'name').getAttribute('aria-describedby')).toBe('erro-name');
    expect(document.activeElement).toBe(campo(pagina, 'name'));
    pagina.semRequisicao('POST');
  });

  it('mostra o 422 no campo e mantém o que foi digitado', async () => {
    const pagina = await abrirNova();
    await preencher(pagina, VALIDA);
    await salvar(pagina);
    pagina
      .requisicao('POST', '/tarefas')
      .flush(
        { mensagem: 'Tarefa inválida', erros: [{ campo: 'date', mensagem: 'Data recusada' }] },
        { status: 422, statusText: 'Unprocessable Content' },
      );
    await pagina.estavel();

    expect(erroDe(pagina, 'date')).toBe('Data recusada');
    for (const [nome, valor] of Object.entries(VALIDA)) {
      expect(campo(pagina, nome).value).toBe(valor);
    }

    await salvar(pagina);
    pagina.requisicao('POST', '/tarefas');
  });

  it('não envia duas vezes e libera o botão se der erro', async () => {
    const pagina = await abrirNova();
    await preencher(pagina, VALIDA);
    await salvar(pagina);
    const botao = pagina.tela.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    expect(botao.disabled).toBe(true);
    pagina.tela.querySelector('form')!.dispatchEvent(new Event('submit'));

    pagina.requisicao('POST', '/tarefas').error(new ProgressEvent('error'));
    await pagina.estavel();

    expect(botao.disabled).toBe(false);
    expect(mensagem()).toBe('Não foi possível conectar à API');
  });

  it('edita uma tarefa vencida sem mudar a data', async () => {
    const vencida = tarefa({ date: '2030-01-01T08:00', status: 'DOING' });
    const pagina = await abrirEdicao(vencida);
    expect(pagina.tela.querySelector('h1')!.textContent).toBe('Editar tarefa');
    expect(campo(pagina, 'date').value).toBe('2030-01-01T08:00');

    await preencher(pagina, { name: 'Novo nome' });
    await salvar(pagina);

    const { id, ...dados } = vencida;
    const edicao = pagina.requisicao('PUT', `/tarefas/${id}`);
    expect(edicao.request.body).toEqual({ ...dados, name: 'Novo nome' });
    edicao.flush(vencida);
    await pagina.estavel();
    expect(url()).toBe('/tarefas');
    expect(mensagem()).toBe('Tarefa atualizada');
  });

  it('id inexistente avisa e volta para a lista', async () => {
    const pagina = await abrir('/tarefas/999/editar');
    pagina
      .requisicao('GET', '/tarefas/999')
      .flush({ mensagem: 'x', erros: [] }, { status: 404, statusText: 'Not Found' });
    await pagina.estavel();

    expect(url()).toBe('/tarefas');
    expect(mensagem()).toBe('Tarefa não encontrada');
  });

  it('sem conexão na edição, permite tentar de novo', async () => {
    const pagina = await abrir('/tarefas/1/editar');
    pagina.requisicao('GET', '/tarefas/1').error(new ProgressEvent('error'));
    await pagina.estavel();
    expect(pagina.tela.querySelector('form')).toBeNull();

    pagina.botao('Tentar de novo').click();
    pagina.requisicao('GET', '/tarefas/1').flush(tarefa());
    await pagina.estavel();

    expect(campo(pagina, 'name').value).toBe('Curso');
  });

  it('quem saiu do formulário não é levado de volta quando a resposta chega', async () => {
    const pagina = await abrirNova();
    await preencher(pagina, VALIDA);
    await salvar(pagina);
    const criacao = pagina.requisicao('POST', '/tarefas');

    await TestBed.inject(Router).navigateByUrl('/');
    criacao.flush(tarefa(), { status: 201, statusText: 'Created' });
    await pagina.estavel();

    expect(url()).toBe('/');
    expect(mensagem()).toBe('Tarefa inserida');
  });

  it('quem saiu da edição não é levado para a lista por um 404 atrasado', async () => {
    const pagina = await abrir('/tarefas/999/editar');
    const busca = pagina.requisicao('GET', '/tarefas/999');

    await TestBed.inject(Router).navigateByUrl('/');

    expect(busca.cancelled).toBe(true);
  });
});
