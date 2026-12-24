import { TestBed } from '@angular/core/testing';
import { abrir, tarefa } from '../../testes/apoio';
import { MensagemService } from './mensagem.service';

const NAO_ENCONTRADA = [
  { mensagem: 'x', erros: [] },
  { status: 404, statusText: 'Not Found' },
] as const;

describe.each(['/', '/tarefas?status=BACKLOG'])('Concluir e excluir em %s', (url) => {
  const mensagem = () => TestBed.inject(MensagemService).atual()?.texto;

  async function abrirCom(...tarefas: ReturnType<typeof tarefa>[]) {
    const pagina = await abrir(url);
    pagina.requisicao('GET', '/tarefas').flush(tarefas);
    await pagina.estavel();
    return pagina;
  }

  const dialogo = (pagina: Awaited<ReturnType<typeof abrir>>) =>
    pagina.tela.querySelector('dialog');

  it('conclui, avisa e recarrega com a mesma consulta', async () => {
    const pagina = await abrirCom(tarefa());

    pagina.botao('Concluir').click();
    await pagina.estavel();
    expect((pagina.botao('Concluir') as HTMLButtonElement).disabled).toBe(true);

    const alteracao = pagina.requisicao('PATCH', '/tarefas/1');
    expect(alteracao.request.body).toEqual({ status: 'DONE' });
    alteracao.flush(tarefa({ status: 'DONE' }));
    await pagina.estavel();
    expect(pagina.tela.querySelector('li')!.textContent).toContain('DONE');
    expect(pagina.botao('Concluir')).toBeUndefined();

    const recarga = pagina.requisicao('GET', '/tarefas');
    expect(recarga.request.params.toString()).toBe(
      url === '/' ? 'ordenarPor=date' : 'status=BACKLOG',
    );
    recarga.flush([]);
    await pagina.estavel();
    expect(pagina.nomes()).toEqual([]);
    expect(mensagem()).toBe('Tarefa concluída');
  });

  it('não oferece concluir em uma tarefa concluída', async () => {
    const pagina = await abrirCom(tarefa({ status: 'DONE' }));
    expect(pagina.botao('Concluir')).toBeUndefined();
    expect(pagina.botao('Excluir')).toBeDefined();
  });

  it('pede confirmação com o nome e, se cancelada, não exclui', async () => {
    const pagina = await abrirCom(tarefa());

    pagina.botao('Excluir').click();
    await pagina.estavel();
    expect(dialogo(pagina)!.open).toBe(true);
    expect(dialogo(pagina)!.textContent).toContain('Curso');

    pagina.botao('Cancelar').click();
    await pagina.estavel();
    expect(dialogo(pagina)).toBeNull();
    pagina.semRequisicao('DELETE');
    expect(pagina.nomes()).toEqual(['Curso']);
  });

  it('confirmada, a tarefa sai da tela', async () => {
    const pagina = await abrirCom(tarefa(), tarefa({ id: 2, name: 'Outra' }));

    pagina.botao('Excluir').click();
    await pagina.estavel();
    pagina.botao('Excluir tarefa').click();
    pagina
      .requisicao('DELETE', '/tarefas/1')
      .flush(null, { status: 204, statusText: 'No Content' });
    await pagina.estavel();

    expect(dialogo(pagina)).toBeNull();
    expect(pagina.nomes()).toEqual(['Outra']);
    expect(mensagem()).toBe('Tarefa excluída');
    pagina.requisicao('GET', '/tarefas');
  });

  it('se a tarefa não existe mais, avisa e atualiza a lista', async () => {
    const pagina = await abrirCom(tarefa());

    pagina.botao('Concluir').click();
    pagina.requisicao('PATCH', '/tarefas/1').flush(...NAO_ENCONTRADA);
    pagina.requisicao('GET', '/tarefas').flush([]);
    await pagina.estavel();

    expect(mensagem()).toBe('Tarefa não encontrada');
    expect(pagina.nomes()).toEqual([]);
  });

  it('sem conexão, avisa, mantém a tarefa e libera o botão', async () => {
    const pagina = await abrirCom(tarefa());

    pagina.botao('Concluir').click();
    pagina.requisicao('PATCH', '/tarefas/1').error(new ProgressEvent('error'));
    await pagina.estavel();

    expect(mensagem()).toBe('Não foi possível conectar à API');
    expect(pagina.nomes()).toEqual(['Curso']);
    expect((pagina.botao('Concluir') as HTMLButtonElement).disabled).toBe(false);
    pagina.semRequisicao('GET');
  });
});
