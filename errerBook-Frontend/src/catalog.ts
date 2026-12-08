import type { Book, BooksQuery, Category, ErrorEntry, ErrorPage, ErrorSearchMeta, ErrorsQuery, Page } from './models';

export interface Catalog {
  books(query: BooksQuery, signal: AbortSignal): Promise<Page<Book>>;
  book(id: number, signal: AbortSignal): Promise<Book | null>;
  categories(signal: AbortSignal): Promise<Category[]>;
  errors(bookId: number, query: ErrorsQuery, signal: AbortSignal): Promise<ErrorPage>;
}

type PageInfo = Omit<Page<unknown>, 'content'>;
type ApiPage<T> = Page<T> | { content: T[]; page: PageInfo };
type ApiBook = Book | (Omit<Book, 'id'> & { bookId: number });
type ApiError = Omit<ErrorEntry, 'firstFinder'> & { firstFinder: string | { nickname: string } };
type ApiErrorPage = (ApiPage<ApiError> & ErrorSearchMeta)
  | { content: ApiError[]; meta: ErrorSearchMeta & { page: PageInfo } };

function readBook(book: ApiBook): Book {
  if ('id' in book) return book;
  const { bookId, ...fields } = book;
  return { ...fields, id: bookId };
}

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
    const page = readPage(await request<ApiPage<ApiBook>>(withQuery('/books', { ...query }), signal));
    return { ...page, content: page.content.map(readBook) };
  },
  async book(id, signal) {
    const book = await request<ApiBook>(`/books/${id}`, signal, true);
    return book ? readBook(book) : null;
  },
  categories: (signal) => request<Category[]>('/categories', signal),
  async errors(bookId, query, signal) {
    const result = await request<ApiErrorPage>(
      withQuery(`/books/${bookId}/errors`, { ...query }),
      signal,
    );
    const metadata = 'meta' in result ? result.meta : result;
    const page = 'meta' in result ? readPage({ content: result.content, page: result.meta.page }) : readPage(result);
    return {
      ...page,
      content: page.content.map(({ firstFinder, ...entry }) => ({
        ...entry,
        firstFinder: typeof firstFinder === 'string' ? firstFinder : firstFinder.nickname,
      })),
      recognizedFixedValue: metadata.recognizedFixedValue,
      fixedMatchCount: metadata.fixedMatchCount,
      similarCount: metadata.similarCount,
    };
  },
};

export const demoMode = import.meta.env.VITE_DATA_SOURCE !== 'api';
const demoCatalog = demoMode ? import('./demo-catalog').then((module) => module.demoCatalog) : undefined;

export const catalog: Promise<Catalog> = demoCatalog ?? Promise.resolve(apiCatalog);
