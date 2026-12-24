import { Component, input, output } from '@angular/core';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-estado-carga',
  template: `
    @if (erro(); as texto) {
      <div role="alert">
        <p>{{ texto }}</p>
        <button type="button" class="botao" (click)="tentarDeNovo.emit()">Tentar de novo</button>
        <ng-content />
      </div>
    } @else if (carregando()) {
      <p>Carregando {{ oQue() }}…</p>
    }
  `,
  styles: `
    div {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 0.75rem;
    }

    div p {
      width: 100%;
      margin: 0;
      color: var(--cor-erro);
    }
  `,
})
export class EstadoCarga {
  readonly oQue = input.required<string>();
  readonly carregando = input.required<boolean>();
  readonly erro = input<string>();
  readonly tentarDeNovo = output<void>();
}
