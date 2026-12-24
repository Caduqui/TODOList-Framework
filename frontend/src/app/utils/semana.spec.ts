import { emMinutos, semanaDe } from './semana';

describe('semanaDe', () => {
  const semana = { inicio: '2030-05-13T00:00', fim: '2030-05-20T00:00' };

  it.each([
    ['segunda à meia-noite', new Date(2030, 4, 13, 0, 0)],
    ['quarta', new Date(2030, 4, 15, 10, 30)],
    ['domingo às 23:59', new Date(2030, 4, 19, 23, 59)],
  ])('na %s vai da segunda à segunda seguinte', (_, agora) => {
    expect(semanaDe(agora)).toEqual(semana);
  });

  it('atravessa a virada do ano', () => {
    expect(semanaDe(new Date(2031, 0, 1))).toEqual({
      inicio: '2030-12-30T00:00',
      fim: '2031-01-06T00:00',
    });
  });
});

it('emMinutos usa o horário local, sem segundos', () => {
  expect(emMinutos(new Date(2030, 0, 2, 3, 4, 59))).toBe('2030-01-02T03:04');
});
