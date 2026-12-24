import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-nao-encontrada',
  imports: [RouterLink],
  template: `
    <h1 tabindex="-1">Página não encontrada</h1>
    <p>O endereço não existe ou mudou.</p>
    <a class="botao" routerLink="/">Ir para o início</a>
  `,
})
export class NaoEncontrada {}
