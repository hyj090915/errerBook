import type { Book, BooksQuery, CardDetail, Category, ErrorDetail, ErrorEntry, ErrorPage, ErrorSearchMeta, ErrorsQuery, Page } from './models';

export interface Catalog {
  books(query: BooksQuery, signal: AbortSignal): Promise<Page<Book>>;
  book(id: number, signal: AbortSignal): Promise<Book | null>;
  categories(signal: AbortSignal): Promise<Category[]>;
  errors(bookId: number, query: ErrorsQuery, signal: AbortSignal): Promise<ErrorPage>;
  error(id: number, signal: AbortSignal): Promise<ErrorDetail | null>;
  card(id: number, signal: AbortSignal): Promise<CardDetail | null>;
}

type PageInfo = Omit<Page<unknown>, 'content'>;
type ApiPage<T> = Page<T> | { content: T[]; page: PageInfo };
type ApiBook = Book | (Omit<Book, 'id'> & { bookId: number });
type ApiError = Omit<ErrorEntry, 'firstFinder'> & { firstFinder: string | { nickname: string } };
type ApiErrorDetail = Omit<ErrorDetail, 'error'> & { error: Omit<ApiError, 'rep'> };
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

function readError<T extends Pick<ApiError, 'firstFinder'>>({ firstFinder, ...entry }: T) {
  return { ...entry, firstFinder: typeof firstFinder === 'string' ? firstFinder : firstFinder.nickname };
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
      content: page.content.map(readError),
      recognizedFixedValue: metadata.recognizedFixedValue,
      fixedMatchCount: metadata.fixedMatchCount,
      similarCount: metadata.similarCount,
    };
  },
  async error(id, signal) {
    const detail = await request<ApiErrorDetail>(`/errors/${id}`, signal, true);
    return detail && { ...detail, error: readError(detail.error) };
  },
  card: (id, signal) => request<CardDetail>(`/cards/${id}`, signal, true),
};

export const demoMode = import.meta.env.VITE_DATA_SOURCE !== 'api';
const demoCatalog = demoMode ? import('./demo-catalog').then((module) => module.demoCatalog) : undefined;

export const catalog: Promise<Catalog> = demoCatalog ?? Promise.resolve(apiCatalog);
