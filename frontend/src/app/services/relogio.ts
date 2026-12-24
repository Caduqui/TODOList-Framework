import { InjectionToken } from '@angular/core';

/** Hora atual, injetável para os testes a fixarem. */
export const AGORA = new InjectionToken<() => Date>('AGORA', {
  providedIn: 'root',
  factory: () => () => new Date(),
});
