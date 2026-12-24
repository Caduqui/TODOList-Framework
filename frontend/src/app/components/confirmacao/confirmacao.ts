import { afterNextRender, Component, ElementRef, input, output, viewChild } from '@angular/core';

/**
 * Abre ao entrar na tela. O <dialog> nativo prende o foco, fecha com Esc e devolve o foco
 * a quem o abriu.
 *
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-confirmacao',
  templateUrl: './confirmacao.html',
  styleUrl: './confirmacao.css',
})
export class Confirmacao {
  readonly titulo = input.required<string>();
  readonly acao = input.required<string>();
  readonly confirmar = output<void>();
  readonly cancelar = output<void>();

  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  constructor() {
    afterNextRender(() => this.dialogo().nativeElement.showModal());
  }

  // Fecha antes de avisar: removido ainda aberto, o diálogo não devolveria o foco.
  protected responder(confirmou: boolean): void {
    this.dialogo().nativeElement.close();
    (confirmou ? this.confirmar : this.cancelar).emit();
  }
}
