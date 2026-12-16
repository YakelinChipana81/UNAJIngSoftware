const p2 = (n: number) => String(n).padStart(2, '0');

export function isoLocal(d: Date): string {
  return `${d.getFullYear()}-${p2(d.getMonth() + 1)}-${p2(d.getDate())}`;
}

export function hoyISO(): string {
  return isoLocal(new Date());
}

export function sumarDias(iso: string, dias: number): string {
  const [y, m, d] = iso.split('-').map(Number);
  return isoLocal(new Date(y, m - 1, d + dias));
}

export function nochesEntre(desde: string, hasta: string): number {
  if (!desde || !hasta) {
    return 0;
  }
  const [y1, m1, d1] = desde.split('-').map(Number);
  const [y2, m2, d2] = hasta.split('-').map(Number);
  return Math.round((Date.UTC(y2, m2 - 1, d2) - Date.UTC(y1, m1 - 1, d1)) / 86400000);
}

export function iniciales(nombre: string | undefined | null): string {
  if (!nombre) {
    return '?';
  }
  const partes = nombre.trim().split(/\s+/);
  return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? '')).toUpperCase();
}

/** Color estable para el avatar según el nombre. */
export function colorAvatar(nombre: string | undefined | null): string {
  const colores = ['#0e7490', '#7c3aed', '#db2777', '#ea580c', '#16a34a', '#2563eb', '#ca8a04', '#0d9488'];
  let h = 0;
  for (const c of nombre ?? '') {
    h = (h * 31 + c.charCodeAt(0)) >>> 0;
  }
  return colores[h % colores.length];
}

export function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
}
