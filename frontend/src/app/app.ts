import { afterNextRender, Component, DOCUMENT, inject, Injector } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { BarraLateral } from './components/barra-lateral/barra-lateral';
import { Mensagem } from './components/mensagem/mensagem';
import { focarTitulo } from './utils/foco';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, BarraLateral, Mensagem],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly documento = inject(DOCUMENT);
  private readonly injector = inject(Injector);
  private primeiraPagina = true;

  // Sem isto, quem usa teclado ou leitor de tela não percebe a troca de página.
  protected aoTrocarDePagina(): void {
    if (this.primeiraPagina) {
      this.primeiraPagina = false;
      return;
    }

    afterNextRender(() => focarTitulo(this.documento), { injector: this.injector });
  }
}
