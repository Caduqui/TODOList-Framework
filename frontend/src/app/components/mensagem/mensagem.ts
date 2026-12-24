import { Component, inject } from '@angular/core';
import { MensagemService } from '../../services/mensagem.service';

/**
 * @author Guilherme Lima Conte
 */
@Component({
  selector: 'app-mensagem',
  templateUrl: './mensagem.html',
  styleUrl: './mensagem.css',
})
export class Mensagem {
  protected readonly mensagens = inject(MensagemService);
}
