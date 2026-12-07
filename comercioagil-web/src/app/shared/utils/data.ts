export function dataIso(data: Date): string {
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  const dia = String(data.getDate()).padStart(2, '0');
  return `${data.getFullYear()}-${mes}-${dia}`;
}

export function dataDeIso(iso: string): Date {
  const [ano, mes, dia] = iso.split('-').map(Number);
  return new Date(ano, mes - 1, dia);
}

export function diasEntre(inicio: string, fim: string): number {
  return Math.round((dataDeIso(fim).getTime() - dataDeIso(inicio).getTime()) / 86_400_000) + 1;
}
