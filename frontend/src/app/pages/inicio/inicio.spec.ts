import { TestBed } from '@angular/core/testing';
import { abrir, tarefa } from '../../../testes/apoio';
import { MensagemService } from '../../services/mensagem.service';

describe('Início', () => {
  it('mostra só as tarefas da semana e avisa que carregou', async () => {
    const pagina = await abrir('/');
    const listagem = pagina.requisicao('GET', '/tarefas');
    expect(listagem.request.params.toString()).toBe('ordenarPor=date');
    expect(pagina.texto()).toContain('Carregando tarefas');

    listagem.flush([
      tarefa({ id: 1, name: 'Domingo passado', date: '2030-05-12T23:59' }),
      tarefa({ id: 2, name: 'Segunda', date: '2030-05-13T00:00', status: 'DONE' }),
      tarefa({ id: 3, name: 'Hoje' }),
      tarefa({ id: 4, name: 'Fim do domingo', date: '2030-05-19T23:59' }),
      tarefa({ id: 5, name: 'Segunda seguinte', date: '2030-05-20T00:00' }),
      tarefa({ id: 6, name: 'Daqui a 30 dias', date: '2030-06-14T18:00' }),
    ]);
    await pagina.estavel();

    expect(pagina.nomes()).toEqual(['Segunda', 'Hoje', 'Fim do domingo']);
    expect(pagina.texto()).not.toContain('Carregando');
    expect(TestBed.inject(MensagemService).atual()?.texto).toBe('Tarefas carregadas');
  });

  it('mostra todos os dados da tarefa', async () => {
    const pagina = await abrir('/');
    pagina.requisicao('GET', '/tarefas').flush([tarefa()]);
    await pagina.estavel();

    for (const dado of [
      'Curso',
      'Entregar o certificado',
      'quarta-feira, 15/05/2030, 18:00',
      'Prioridade 5',
      'Estudos',
      'BACKLOG',
    ]) {
      expect(pagina.texto()).toContain(dado);
    }
  });

  it('indica a tarefa vencida só se não foi concluída', async () => {
    const pagina = await abrir('/');
    pagina
      .requisicao('GET', '/tarefas')
      .flush([
        tarefa({ id: 1, date: '2030-05-15T10:29' }),
        tarefa({ id: 2, date: '2030-05-15T10:29', status: 'DONE' }),
        tarefa({ id: 3, date: '2030-05-15T10:30' }),
      ]);
    await pagina.estavel();

    const vencidas = [...pagina.tela.querySelectorAll('li')].map((item) =>
      item.textContent!.includes('Vencida'),
    );
    expect(vencidas).toEqual([true, false, false]);
  });

  it('sem tarefas na semana, convida a criar', async () => {
    const pagina = await abrir('/');
    pagina.requisicao('GET', '/tarefas').flush([tarefa({ date: '2030-06-14T18:00' })]);
    await pagina.estavel();

    expect(pagina.texto()).toContain('Nenhuma tarefa para esta semana');
    expect(pagina.botao('Criar tarefa').getAttribute('href')).toBe('/tarefas/nova');
  });

  it('com a API fora do ar, permite tentar de novo', async () => {
    const pagina = await abrir('/');
    pagina.requisicao('GET', '/tarefas').error(new ProgressEvent('error'));
    await pagina.estavel();
    expect(pagina.texto()).toContain('Não foi possível conectar à API');

    pagina.botao('Tentar de novo').click();
    pagina.requisicao('GET', '/tarefas').flush([tarefa()]);
    await pagina.estavel();

    expect(pagina.nomes()).toEqual(['Curso']);
    expect(pagina.texto()).not.toContain('Não foi possível');
  });
});
