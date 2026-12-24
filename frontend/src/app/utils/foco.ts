/** Todo título de página tem tabindex="-1", para poder receber o foco. */
export function focarTitulo(documento: Document, opcoes?: FocusOptions): void {
  documento.querySelector<HTMLElement>('main h1')?.focus(opcoes);
}
