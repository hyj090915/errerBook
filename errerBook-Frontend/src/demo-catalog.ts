import type { Catalog } from './catalog';
import type { Book, Category, Difficulty, ErrorEntry, Page } from './models';

const categories: Category[] = [
  { code: 'SYNTAX', name: '문법', colorHex: '#C9423F', tintHex: '#FBECEB' },
  { code: 'TYPE', name: '타입', colorHex: '#7254C9', tintHex: '#F0ECFA' },
  { code: 'RUNTIME', name: '런타임', colorHex: '#D8701A', tintHex: '#FCF0E5' },
  { code: 'CONFIG', name: '설정과 환경', colorHex: '#16857A', tintHex: '#E6F4F2' },
  { code: 'DEPENDENCY', name: '의존성과 버전', colorHex: '#8A5A33', tintHex: '#F5EEE8' },
  { code: 'NETWORK', name: '네트워크와 HTTP', colorHex: '#2B64C6', tintHex: '#E9F0FB' },
  { code: 'DB', name: 'DB', colorHex: '#2F8A3E', tintHex: '#E9F5EB' },
  { code: 'LOGIC', name: '로직', colorHex: '#B33A7F', tintHex: '#F9EBF3' },
  { code: 'STYLE', name: '스타일과 린트', colorHex: '#56657A', tintHex: '#EEF0F3' },
  { code: 'UNCLASSIFIED', name: '미분류', colorHex: '#80868D', tintHex: '#F1F2F3' },
];

type Sample = [
  title: string, category: string, difficulty: Difficulty, fixedValue: string | null,
  snapshot: string, cause: string | null, likes: number, views: number,
];

const spring: Sample[] = [
  ['지연 로딩 프록시 초기화 실패', 'RUNTIME', 'MEDIUM', 'LazyInitializationException', 'LazyInitializationException: could not initialize proxy [User#<ID>] - no Session', '트랜잭션이 끝난 후 지연 로딩 필드에 접근했어요.', 48, 312],
  ['빈 순환 참조', 'CONFIG', 'MEDIUM', 'BeanCurrentlyInCreationException', 'BeanCurrentlyInCreationException: Requested bean is currently in creation', '두 빈이 서로를 생성자로 주입하고 있어요.', 21, 180],
  ['CORS 정책으로 요청 차단', 'NETWORK', 'EASY', 'CORS', "CORS policy: No 'Access-Control-Allow-Origin' header is present", '요청 출처가 서버의 CORS 허용 목록에 없어요.', 37, 401],
  ['포트 8080이 이미 사용 중', 'CONFIG', 'BEGINNER', 'Port 8080 was already in use', 'Web server failed to start. Port 8080 was already in use.', '실행 중인 다른 프로세스가 같은 포트를 사용하고 있어요.', 15, 220],
  ['JSON 직렬화 무한 순환', 'RUNTIME', 'MEDIUM', 'StackOverflowError', 'StackOverflowError at com.fasterxml.jackson.databind.ser', '양방향 연관관계가 있는 엔티티를 그대로 응답으로 반환했어요.', 12, 95],
  ['엔티티 기본 생성자 없음', 'SYNTAX', 'EASY', 'InstantiationException', 'InstantiationException: No default constructor for entity: <NAME>', '엔티티에 인자 없는 생성자가 빠져 있어요.', 6, 40],
  ['JWT 서명 검증 실패', 'CONFIG', 'HARD', 'SignatureException', 'SignatureException: JWT signature does not match locally computed signature', '토큰 발급과 검증에 서로 다른 서명 키를 사용했어요.', 4, 33],
  ['저장했는데 행이 두 번 들어감', 'LOGIC', 'MEDIUM', null, '저장 버튼을 누른 뒤 같은 내용의 행이 두 개 생겨요.', null, 0, 0],
];

const volumes: Array<[string, string, Sample[]]> = [
  ['SPR', 'Spring', spring],
  ['RCT', 'React', [
    ['렌더링이 반복되다 멈춤', 'RUNTIME', 'EASY', 'Too many re-renders', 'Too many re-renders. React limits the number of renders.', '렌더링 중에 상태를 바꾸는 코드가 반복 실행돼요.', 12, 87],
    ['리스트 항목 키 누락', 'SYNTAX', 'BEGINNER', 'unique "key" prop', 'Each child in a list should have a unique "key" prop.', '배열로 렌더링한 항목에 고유한 key가 없어요.', 7, 50],
  ]],
  ['DB', 'DB', [
    ['고유 값이 중복됨', 'DB', 'EASY', '1062', 'ERROR 1062: Duplicate entry for key <KEY>', '유니크 인덱스가 적용된 열에 기존 값이 다시 들어왔어요.', 8, 66],
  ]],
  ['JAVA', 'Java', [
    ['값이 없는 객체에 접근', 'RUNTIME', 'BEGINNER', 'NullPointerException', 'java.lang.NullPointerException: Cannot invoke method on null', '객체가 초기화되기 전에 메서드를 호출했어요.', 11, 72],
  ]],
  ['GIT', 'Git', [
    ['원격 브랜치 푸시 거절', 'CONFIG', 'EASY', 'non-fast-forward', '[rejected] main -> main (non-fast-forward)', '원격 브랜치에 로컬에 없는 커밋이 있어요.', 9, 68],
  ]],
  ['PY', 'Python', [
    ['모듈을 찾을 수 없음', 'DEPENDENCY', 'BEGINNER', 'ModuleNotFoundError', 'ModuleNotFoundError: No module named <NAME>', '현재 활성화된 환경에 패키지가 설치되어 있지 않아요.', 6, 42],
  ]],
  ['INF', 'Infra', []],
  ['NODE', 'Node.js', []],
  ['DKR', 'Docker', []],
  ['LNX', 'Linux', []],
  ['C', 'C', []],
  ['TS', 'TypeScript', []],
  ['ETC', '기타', []],
];

const books = volumes.map<Book>(([code, name, samples], index) => ({
  id: index + 1, code, name, logoUrl: null, errorCount: samples.length,
}));

const entries = volumes.map(([, , samples], index) => samples.map<ErrorEntry>(
  ([name, category, difficulty, fixedValue, snapshot, causeSummary, likeCount, viewCount], ordinal) => ({
    errorId: (index + 1) * 100 + ordinal + 1,
    code: `${books[index].code}-${String(ordinal + 1).padStart(3, '0')}`,
    name,
    category: categories.find((item) => item.code === category) ?? categories[9],
    difficulty,
    fixedValue,
    snapshot,
    snapshotType: fixedValue ? 'RAW' : 'SYMPTOM',
    firstFinder: '샘플 사용자',
    cardCount: causeSummary ? 1 : 0,
    rep: causeSummary ? { causeSummary, likeCount, viewCount } : null,
  }),
));

function paginate<T>(items: T[], page: number, size: number): Page<T> {
  return {
    content: items.slice(page * size, (page + 1) * size),
    totalElements: items.length,
    totalPages: Math.ceil(items.length / size),
  };
}

function popularity(entry: ErrorEntry) {
  return entry.rep ? entry.rep.likeCount * 2 + Math.log1p(entry.rep.viewCount) : -Infinity;
}

export const demoCatalog: Catalog = {
  async books({ q, sort, page, size }) {
    const matches = books.filter((book) => `${book.name} ${book.code}`.toLowerCase().includes(q.toLowerCase()));
    matches.sort((a, b) => {
      if (sort === 'name') return a.name.localeCompare(b.name, 'ko');
      if (sort === 'recent') return b.id - a.id;
      return b.errorCount - a.errorCount || a.id - b.id;
    });
    return paginate(matches, page, size);
  },
  async book(id) {
    return books.find((item) => item.id === id) ?? null;
  },
  async categories() {
    return categories;
  },
  async errors(bookId, { q, category, difficulty, sort, page, size }) {
    const needle = q.toLowerCase();
    const candidates = (entries[bookId - 1] ?? []).filter((entry) =>
      (!category || entry.category.code === category) && (!difficulty || entry.difficulty === difficulty),
    );
    const recognizedFixedValue = candidates.find((entry) =>
      entry.fixedValue && needle.includes(entry.fixedValue.toLowerCase()),
    )?.fixedValue ?? null;
    const matchesFixed = (entry: ErrorEntry) => Boolean(recognizedFixedValue && entry.fixedValue === recognizedFixedValue);
    const matches = candidates.filter((entry) =>
      matchesFixed(entry) || [entry.name, entry.code, entry.snapshot, entry.fixedValue].some(
        (value) => value?.toLowerCase().includes(needle),
      ),
    );
    matches.sort((a, b) => {
      if (needle) {
        return Number(matchesFixed(b)) - Number(matchesFixed(a)) || popularity(b) - popularity(a);
      }
      if (sort === 'recent') return b.errorId - a.errorId;
      if (sort === 'number') return a.errorId - b.errorId;
      return popularity(b) - popularity(a);
    });
    const fixedMatchCount = matches.filter(matchesFixed).length;
    return {
      ...paginate(matches, page, size),
      recognizedFixedValue,
      fixedMatchCount,
      similarCount: needle ? matches.length - fixedMatchCount : 0,
    };
  },
};
