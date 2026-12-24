export interface Semana {
  /** Segunda-feira às 00:00. */
  inicio: string;
  /** Segunda-feira seguinte às 00:00, já fora da semana. */
  fim: string;
}

/**
 * Horário local no formato das datas da API. Nesse formato, a ordem alfabética
 * é a cronológica, então as datas são comparadas como texto.
 */
export function emMinutos(data: Date): string {
  const dois = (numero: number) => String(numero).padStart(2, '0');
  const dia = `${data.getFullYear()}-${dois(data.getMonth() + 1)}-${dois(data.getDate())}`;

  return `${dia}T${dois(data.getHours())}:${dois(data.getMinutes())}`;
}

export function semanaDe(agora: Date): Semana {
  const diasDesdeSegunda = (agora.getDay() + 6) % 7;
  const meiaNoite = (dias: number) =>
    emMinutos(new Date(agora.getFullYear(), agora.getMonth(), agora.getDate() + dias));

  return { inicio: meiaNoite(-diasDesdeSegunda), fim: meiaNoite(7 - diasDesdeSegunda) };
}
