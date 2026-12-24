import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ConsultaTarefas, DadosTarefa, Tarefa } from '../models/tarefa';

/**
 * @author Guilherme Lima Conte
 */
@Injectable({ providedIn: 'root' })
export class TarefaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/tarefas`;

  listar(consulta: ConsultaTarefas = {}): Observable<Tarefa[]> {
    const preenchidos = Object.entries(consulta).filter(([, valor]) => valor);
    const params = new HttpParams({ fromObject: Object.fromEntries(preenchidos) });

    return this.http.get<Tarefa[]>(this.url, { params });
  }

  buscar(id: string): Observable<Tarefa> {
    return this.http.get<Tarefa>(this.endereco(id));
  }

  criar(dados: DadosTarefa): Observable<Tarefa> {
    return this.http.post<Tarefa>(this.url, dados);
  }

  atualizar(id: string, dados: DadosTarefa): Observable<Tarefa> {
    return this.http.put<Tarefa>(this.endereco(id), dados);
  }

  concluir(id: number): Observable<Tarefa> {
    return this.http.patch<Tarefa>(this.endereco(id), { status: 'DONE' });
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(this.endereco(id));
  }

  private endereco(id: string | number): string {
    return `${this.url}/${encodeURIComponent(id)}`;
  }
}
