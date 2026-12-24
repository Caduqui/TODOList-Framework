import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { DadosTarefa, Tarefa } from '../models/tarefa';
import { CategoriaService } from './categoria.service';
import { TarefaService } from './tarefa.service';

const URL_TAREFAS = `${environment.apiUrl}/tarefas`;
const DADOS: DadosTarefa = {
  name: ' Curso ',
  description: 'Entregar o certificado',
  date: '2030-12-29T18:00',
  priority: 5,
  category: 'Estudos',
  status: 'BACKLOG',
};
const TAREFA: Tarefa = { id: 1, ...DADOS };

describe('Serviços da API', () => {
  let service: TarefaService;
  let api: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TarefaService);
    api = TestBed.inject(HttpTestingController);
  });

  afterEach(() => api.verify());

  it('lista sem parâmetros quando não há filtro', () => {
    let recebidas: Tarefa[] | undefined;
    service.listar().subscribe((tarefas) => (recebidas = tarefas));

    api.expectOne({ method: 'GET', url: URL_TAREFAS }).flush([TAREFA]);

    expect(recebidas).toEqual([TAREFA]);
  });

  it('envia só os filtros preenchidos', () => {
    service
      .listar({ status: 'TODO', ordenarPor: 'date', categoria: 'C&A +1', prioridade: '' })
      .subscribe();

    const { params } = api.expectOne((r) => r.url === URL_TAREFAS).request;

    expect(params.keys().sort()).toEqual(['categoria', 'ordenarPor', 'status']);
    expect(params.toString()).toContain('categoria=C%26A%20%2B1');
  });

  it('busca pelo id', () => {
    service.buscar('1').subscribe();
    api.expectOne({ method: 'GET', url: `${URL_TAREFAS}/1` });
  });

  it('protege a URL de um id com barra', () => {
    service.buscar('1/x').subscribe();
    api.expectOne({ method: 'GET', url: `${URL_TAREFAS}/1%2Fx` });
  });

  it('cria com os dados como foram digitados, sem trim', () => {
    service.criar(DADOS).subscribe();
    expect(api.expectOne({ method: 'POST', url: URL_TAREFAS }).request.body).toEqual(DADOS);
  });

  it('atualiza com PUT', () => {
    service.atualizar('1', DADOS).subscribe();
    expect(api.expectOne({ method: 'PUT', url: `${URL_TAREFAS}/1` }).request.body).toEqual(DADOS);
  });

  it('conclui enviando só o status', () => {
    service.concluir(1).subscribe();
    expect(api.expectOne({ method: 'PATCH', url: `${URL_TAREFAS}/1` }).request.body).toEqual({
      status: 'DONE',
    });
  });

  it('exclui com DELETE', () => {
    service.excluir(1).subscribe();
    api.expectOne({ method: 'DELETE', url: `${URL_TAREFAS}/1` });
  });

  it('lista as categorias', () => {
    TestBed.inject(CategoriaService).listar().subscribe();
    api.expectOne({ method: 'GET', url: `${environment.apiUrl}/categorias` });
  });
});
