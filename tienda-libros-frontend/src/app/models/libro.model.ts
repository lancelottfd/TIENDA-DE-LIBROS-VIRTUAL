/** Libro tal como lo expone la API (/api/libros). */
export interface Libro {
  id?: number;
  titulo: string;
  autor: string;
  isbn?: string | null;
  precio: number;
  stock: number;
  /** LIBRO, REVISTA, COMIC, MANGA, NOVELA_GRAFICA, PERIODICO u OTRO */
  tipo?: string | null;
  categoriaId?: number | null;
}

/** Respuesta de POST /api/libros/{id}/salida */
export interface MovimientoInventario {
  id: number;
  libro: Libro;
  cantidad: number;
  tipo: string; // "SALIDA"
  fecha: string;
}

/** Una línea de la orden de reposición (POST /api/libros/reposicion) */
export interface ItemReposicion {
  libroId: number;
  cantidad: number;
}

/** Tipos de publicación que vende la tienda (el valor es lo que guarda el backend). */
export const TIPOS_PUBLICACION = [
  { valor: 'LIBRO', etiqueta: 'Libro', icono: '📖' },
  { valor: 'REVISTA', etiqueta: 'Revista', icono: '📰' },
  { valor: 'COMIC', etiqueta: 'Cómic', icono: '💥' },
  { valor: 'MANGA', etiqueta: 'Manga', icono: '🎌' },
  { valor: 'NOVELA_GRAFICA', etiqueta: 'Novela gráfica', icono: '🎨' },
  { valor: 'PERIODICO', etiqueta: 'Periódico', icono: '🗞️' },
  { valor: 'OTRO', etiqueta: 'Otro', icono: '📦' },
] as const;

/** Texto con ícono para mostrar un tipo (los registros sin tipo cuentan como Libro). */
export function etiquetaTipo(valor?: string | null): string {
  const tipo = TIPOS_PUBLICACION.find((t) => t.valor === (valor ?? 'LIBRO')) ?? TIPOS_PUBLICACION[0];
  return `${tipo.icono} ${tipo.etiqueta}`;
}
