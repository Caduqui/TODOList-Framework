import { NgTemplateOutlet } from '@angular/common';
import {
  afterNextRender,
  Component,
  computed,
  DestroyRef,
  ElementRef,
  inject,
  Injector,
  input,
  OnInit,
  signal,
} from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { EstadoCarga } from '../../components/estado-carga/estado-carga';
import { Categoria } from '../../models/categoria';
import { DadosTarefa, STATUS_TAREFA, StatusTarefa } from '../../models/tarefa';
import { CategoriaService } from '../../services/categoria.service';
import { MensagemService } from '../../services/mensagem.service';
import { AGORA } from '../../services/relogio';
import { TarefaService } from '../../services/tarefa.service';
import { lerErro } from '../../utils/erro-api';
import {
  comMensagem,
  dataNaoAnterior,
  prioridadeValida,
  textoObrigatorio,
} from '../../utils/validadores';

const naoNulo = { nonNullable: true } as const;

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-formulario-tarefa',
  imports: [EstadoCarga, NgTemplateOutlet, ReactiveFormsModule, RouterLink],
  templateUrl: './formulario-tarefa.html',
  styleUrl: './formulario-tarefa.css',
})
export class FormularioTarefa implements OnInit {
  private readonly service = inject(TarefaService);
  private readonly mensagens = inject(MensagemService);
  private readonly router = inject(Router);
  private readonly injector = inject(Injector);
  private readonly destruicao = inject(DestroyRef);
  private readonly elemento = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly agora = inject(AGORA);
  private dataGravada: string | null = null;

  /** Vem da rota; ausente na criação. */
  readonly id = input<string>();

  protected readonly titulo = computed(() => (this.id() ? 'Editar tarefa' : 'Nova tarefa'));
  protected readonly carregando = signal(false);
  protected readonly erroCarga = signal<string | undefined>(undefined);
  protected readonly salvando = signal(false);
  protected readonly status = STATUS_TAREFA;

  // São só sugestões: sem elas, a categoria ainda pode ser digitada.
  protected readonly categorias = toSignal(
    inject(CategoriaService)
      .listar()
      .pipe(catchError(() => of<Categoria[]>([]))),
    { initialValue: [] },
  );

  protected readonly form = new FormGroup({
    name: new FormControl('', { ...naoNulo, validators: textoObrigatorio('Informe o nome') }),
    description: new FormControl('', {
      ...naoNulo,
      validators: textoObrigatorio('Informe a descrição'),
    }),
    date: new FormControl('', {
      ...naoNulo,
      validators: dataNaoAnterior(this.agora, () => this.dataGravada),
    }),
    priority: new FormControl<number | null>(null, prioridadeValida),
    category: new FormControl('', {
      ...naoNulo,
      validators: textoObrigatorio('Informe a categoria'),
    }),
    status: new FormControl<StatusTarefa>('BACKLOG', naoNulo),
  });

  ngOnInit(): void {
    this.carregar();
  }

  protected carregar(): void {
    const id = this.id();

    if (!id) {
      return;
    }

    this.carregando.set(true);
    this.erroCarga.set(undefined);
    this.service
      .buscar(id)
      .pipe(takeUntilDestroyed(this.destruicao))
      .subscribe({
        next: ({ name, description, date, priority, category, status }) => {
          this.dataGravada = date;
          this.form.setValue({ name, description, date, priority, category, status });
          this.carregando.set(false);
        },
        error: (falha) => {
          const erro = lerErro(falha);
          this.carregando.set(false);

          if (erro.status === 404) {
            this.voltarSemTarefa(erro.mensagem);
          } else {
            this.erroCarga.set(erro.mensagem);
          }
        },
      });
  }

  protected erroDe(campo: keyof DadosTarefa): string | null {
    const controle = this.form.controls[campo];

    return controle.dirty || controle.touched ? (controle.errors?.['mensagem'] ?? null) : null;
  }

  protected salvar(): void {
    if (this.salvando()) {
      return;
    }

    // Revalida tudo: o minuto atual avançou, e um erro 422 anterior não deve impedir o reenvio.
    Object.values(this.form.controls).forEach((controle) => controle.updateValueAndValidity());
    this.form.markAllAsTouched();

    if (this.form.invalid) {
      this.focarPrimeiroErro();
      return;
    }

    const id = this.id();
    const dados = this.form.getRawValue() as DadosTarefa;
    const envio = id ? this.service.atualizar(id, dados) : this.service.criar(dados);

    this.salvando.set(true);
    envio.subscribe({
      next: () => {
        this.mensagens.sucesso(id ? 'Tarefa atualizada' : 'Tarefa inserida');
        this.irParaLista();
      },
      error: (falha) => this.tratarRecusa(falha),
    });
  }

  private tratarRecusa(falha: unknown): void {
    const erro = lerErro(falha);
    this.salvando.set(false);

    if (erro.status === 404) {
      this.voltarSemTarefa(erro.mensagem);
      return;
    }

    if (erro.status === 422) {
      Object.entries(erro.campos).forEach(([campo, mensagem]) =>
        this.form.get(campo)?.setErrors(comMensagem(mensagem)),
      );
      this.focarPrimeiroErro();
    }

    this.mensagens.erro(erro.mensagem);
  }

  private voltarSemTarefa(mensagem: string): void {
    this.mensagens.erro(mensagem);
    this.irParaLista();
  }

  // O envio não é cancelado ao sair da página, mas a resposta não deve trazer a pessoa de volta.
  private irParaLista(): void {
    if (!this.destruicao.destroyed) {
      this.router.navigateByUrl('/tarefas');
    }
  }

  private focarPrimeiroErro(): void {
    if (this.destruicao.destroyed) {
      return;
    }

    afterNextRender(
      () =>
        this.elemento.nativeElement.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus(),
      { injector: this.injector },
    );
  }
}
