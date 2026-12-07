import type { Book, BooksQuery, Category, ErrorEntry, ErrorPage, ErrorSearchMeta, ErrorsQuery, Page } from './models';

export interface Catalog {
  books(query: BooksQuery, signal: AbortSignal): Promise<Page<Book>>;
  book(id: number, signal: AbortSignal): Promise<Book | null>;
  categories(signal: AbortSignal): Promise<Category[]>;
  errors(bookId: number, query: ErrorsQuery, signal: AbortSignal): Promise<ErrorPage>;
}

type ApiPage<T> = Page<T> | { content: T[]; page: Omit<Page<T>, 'content'> };

function readPage<T>(response: ApiPage<T>): Page<T> {
  const { totalElements, totalPages } = 'page' in response ? response.page : response;
  return { content: response.content, totalElements, totalPages };
}

const apiBase = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/+$/, '');

function withQuery(path: string, values: Record<string, string | number>) {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(values)) {
    if (value !== '') params.set(key, String(value));
  }
  return `${path}?${params}`;
}

async function request<T>(path: string, signal: AbortSignal): Promise<T>;
async function request<T>(path: string, signal: AbortSignal, allowMissing: true): Promise<T | null>;
async function request<T>(path: string, signal: AbortSignal, allowMissing = false) {
  const response = await fetch(`${apiBase}${path}`, {
    signal,
    headers: { Accept: 'application/json' },
  });

  if (response.status === 404 && allowMissing) return null;
  if (!response.ok) throw new Error(`조회에 실패했어요. (${response.status})`);
  return (await response.json()) as T;
}

const apiCatalog: Catalog = {
  async books(query, signal) {
    return readPage(await request<ApiPage<Book>>(withQuery('/books', { ...query }), signal));
  },
  book: (id, signal) => request<Book>(`/books/${id}`, signal, true),
  categories: (signal) => request<Category[]>('/categories', signal),
  async errors(bookId, query, signal) {
    const result = await request<ApiPage<ErrorEntry> & ErrorSearchMeta>(
      withQuery(`/books/${bookId}/errors`, { ...query }),
      signal,
    );
    return {
      ...readPage(result),
      recognizedFixedValue: result.recognizedFixedValue,
      fixedMatchCount: result.fixedMatchCount,
      similarCount: result.similarCount,
    };
  },
};

export const demoMode = import.meta.env.VITE_DATA_SOURCE !== 'api';
const demoCatalog = demoMode ? import('./demo-catalog').then((module) => module.demoCatalog) : undefined;

export const catalog: Promise<Catalog> = demoCatalog ?? Promise.resolve(apiCatalog);
