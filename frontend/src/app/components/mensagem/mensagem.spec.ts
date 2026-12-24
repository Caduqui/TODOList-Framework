import { TestBed } from '@angular/core/testing';
import { MensagemService } from '../../services/mensagem.service';
import { Mensagem } from './mensagem';

describe('Mensagem', () => {
  beforeEach(() => vi.useFakeTimers());
  afterEach(() => vi.useRealTimers());

  function criar() {
    const fixture = TestBed.createComponent(Mensagem);
    const mensagens = TestBed.inject(MensagemService);
    const texto = () => {
      fixture.detectChanges();
      return fixture.nativeElement.querySelector('[role="status"] p')?.textContent.trim();
    };
    return { mensagens, texto, tela: fixture.nativeElement as HTMLElement };
  }

  it('mantém a área anunciada na página, mesmo vazia', () => {
    const { texto, tela } = criar();
    expect(texto()).toBeUndefined();
    expect(tela.querySelector('[role="status"]')).not.toBeNull();
  });

  it('o resultado de uma ação não é trocado pelo aviso de carregamento', () => {
    const { mensagens, texto } = criar();
    mensagens.sucesso('Tarefa inserida');
    mensagens.informar('Tarefas carregadas');
    expect(texto()).toBe('Tarefa inserida');
  });

  it('uma ação substitui a mensagem anterior e o prazo recomeça', () => {
    const { mensagens, texto } = criar();
    mensagens.informar('Tarefas carregadas');
    vi.advanceTimersByTime(2000);
    mensagens.erro('Falhou');
    vi.advanceTimersByTime(4000);
    expect(texto()).toBe('Falhou');
  });

  it('o aviso de carregamento some antes do resultado de uma ação', () => {
    const { mensagens, texto } = criar();
    mensagens.informar('Tarefas carregadas');
    vi.advanceTimersByTime(3000);
    expect(texto()).toBeUndefined();

    mensagens.sucesso('Tarefa inserida');
    vi.advanceTimersByTime(3000);
    expect(texto()).toBe('Tarefa inserida');
  });

  it('some depois do prazo', () => {
    const { mensagens, texto } = criar();
    mensagens.sucesso('Tarefa inserida');
    vi.advanceTimersByTime(6000);
    expect(texto()).toBeUndefined();
  });

  it('pode ser fechada', () => {
    const { mensagens, texto, tela } = criar();
    mensagens.erro('Falhou');
    texto();
    tela.querySelector('button')!.click();
    expect(texto()).toBeUndefined();
  });
});
