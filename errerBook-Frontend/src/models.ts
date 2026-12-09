export interface Book {
  id: number;
  code: string;
  name: string;
  logoUrl: string | null;
  errorCount: number;
}

export interface Category {
  code: string;
  name: string;
  colorHex: string;
  tintHex: string;
}

export const difficulties = {
  BEGINNER: { label: '입문', stars: 1 },
  EASY: { label: '초급', stars: 2 },
  MEDIUM: { label: '중급', stars: 3 },
  HARD: { label: '고급', stars: 4 },
} as const;

export type Difficulty = keyof typeof difficulties;

export interface ErrorEntry {
  errorId: number;
  code: string;
  name: string;
  category: Category;
  difficulty: Difficulty;
  fixedValue: string | null;
  snapshot: string;
  snapshotType: 'RAW' | 'SYMPTOM';
  firstFinder: string;
  cardCount: number;
  rep: {
    likeCount: number;
    viewCount: number;
    causeSummary: string | null;
  } | null;
}

export interface ErrorDetail {
  error: Omit<ErrorEntry, 'rep'>;
  book: Pick<Book, 'id' | 'name' | 'code'>;
  representativeCardId: number | null;
  cards: CardSummary[];
}

export interface CardSummary {
  cardId: number;
  title: string;
  author: { nickname: string };
  likeCount: number;
  causeSummary: string | null;
  solutionSummary: string | null;
  folded: boolean;
}

export interface CardDetail extends Pick<CardSummary, 'title' | 'author' | 'likeCount'> {
  rawType: ErrorEntry['snapshotType'];
  rawText: string | null;
  codeFile: string | null;
  code: string | null;
  cause: string | null;
  solution: string | null;
}

export const bookSorts = { errors: '오류 많은 순', name: '이름순', recent: '최근 등록순' };
export const errorSorts = { popular: '인기순', recent: '최신순', number: '번호순' };

export interface PageQuery<Sort extends string> {
  q: string;
  sort: Sort;
  page: number;
  size: number;
}

export type BooksQuery = PageQuery<keyof typeof bookSorts>;
export type ErrorsQuery = PageQuery<keyof typeof errorSorts> & {
  category: string;
  difficulty: Difficulty | '';
};

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
}

export interface ErrorSearchMeta {
  recognizedFixedValue: string | null;
  fixedMatchCount: number;
  similarCount: number;
}

export type ErrorPage = Page<ErrorEntry> & ErrorSearchMeta;
