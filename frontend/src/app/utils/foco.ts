/** Todo título de página tem tabindex="-1", para poder receber o foco. */
export function focarTitulo(documento: Document): void {
  documento.querySelector<HTMLElement>('main h1')?.focus();
}
