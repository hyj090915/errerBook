import type { Catalog } from './catalog';
import type { Book, CardDetail, CardSummary, Category, Difficulty, ErrorEntry, Page } from './models';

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
  snapshot: string, cause: string | null, likes: number, views: number, solution?: string,
];

const springCode = `@Transactional(readOnly = true)
public UserDto findUser(Long id) {
    User user = userRepository.findById(id).orElseThrow();
    return UserDto.from(user);
}`;

type DemoCard = CardDetail & Pick<CardSummary, 'cardId' | 'folded'>;

const springAlternatives: DemoCard[] = [
  {
    cardId: 10001,
    title: '조회 쿼리에 fetch join 적용',
    author: { nickname: '쿼리노트' },
    rawType: 'RAW',
    rawText: 'LazyInitializationException: failed to lazily initialize a collection of role: User.orders',
    cause: '영속성 컨텍스트를 벗어난 뒤 화면에서 주문 목록을 읽었어요.',
    solution: '주문 내역이 필요한 조회에만 fetch join을 사용하고, 조회 결과를 트랜잭션 안에서 DTO로 변환하세요.',
    codeFile: 'UserRepository.java',
    code: '@Query("select u from User u left join fetch u.orders where u.id = :id")\nOptional<User> findWithOrders(Long id);',
    likeCount: 17,
    folded: false,
  },
  {
    cardId: 10002,
    title: '조회 화면용 DTO 쿼리 사용',
    author: { nickname: '스프링로그' },
    rawType: 'RAW',
    rawText: 'LazyInitializationException: could not initialize proxy [Department#<ID>] - no Session',
    cause: '화면에 필요한 이름을 지연 로딩으로 가져오고 있었어요.',
    solution: '조회 쿼리에서 화면에 필요한 열만 골라 DTO로 반환하세요.',
    codeFile: null,
    code: null,
    likeCount: 1,
    folded: true,
  },
];

const spring: Sample[] = [
  ['지연 로딩 프록시 초기화 실패', 'RUNTIME', 'MEDIUM', 'LazyInitializationException', 'LazyInitializationException: could not initialize proxy [User#<ID>] - no Session', '트랜잭션이 끝난 후 지연 로딩 필드에 접근했어요.', 48, 312,
    '서비스의 읽기 트랜잭션 안에서 응답 DTO를 만드세요. 목록 조회에서 연관 엔티티가 항상 필요하다면 쿼리에 fetch join을 적용해 함께 조회하세요.'],
  ['빈 순환 참조', 'CONFIG', 'MEDIUM', 'BeanCurrentlyInCreationException', 'BeanCurrentlyInCreationException: Requested bean is currently in creation', '두 빈이 서로를 생성자로 주입하고 있어요.', 21, 180,
    '양쪽 빈이 공유하는 책임을 별도의 컴포넌트로 옮겨 의존 방향을 한쪽으로 통일하세요.'],
  ['CORS 정책으로 요청 차단', 'NETWORK', 'EASY', 'CORS', "CORS policy: No 'Access-Control-Allow-Origin' header is present", '요청 출처가 서버의 CORS 허용 목록에 없어요.', 37, 401,
    'Spring의 CORS 설정에 프론트 주소의 스킴, 호스트, 포트를 포함하세요. 브라우저 개발자 도구에서 OPTIONS 응답의 허용 출처를 확인하세요.'],
  ['포트 8080이 이미 사용 중', 'CONFIG', 'BEGINNER', 'Port 8080 was already in use', 'Web server failed to start. Port 8080 was already in use.', '실행 중인 다른 프로세스가 같은 포트를 사용하고 있어요.', 15, 220,
    '8080을 사용 중인 프로세스를 확인하고, 계속 실행해야 하는 서비스라면 이 앱의 server.port를 비어 있는 포트로 바꾸세요.'],
  ['JSON 직렬화 무한 순환', 'RUNTIME', 'MEDIUM', 'StackOverflowError', 'StackOverflowError at com.fasterxml.jackson.databind.ser', '양방향 연관관계가 있는 엔티티를 그대로 응답으로 반환했어요.', 12, 95,
    '응답 DTO에 필요한 필드만 담고, 관련 객체는 식별자나 요약 필드로 표현하세요.'],
  ['엔티티 기본 생성자 없음', 'SYNTAX', 'EASY', 'InstantiationException', 'InstantiationException: No default constructor for entity: <NAME>', '엔티티에 인자 없는 생성자가 빠져 있어요.', 6, 40,
    'JPA가 인스턴스를 만들 수 있도록 엔티티에 protected 기본 생성자를 추가하세요.'],
  ['JWT 서명 검증 실패', 'CONFIG', 'HARD', 'SignatureException', 'SignatureException: JWT signature does not match locally computed signature', '토큰 발급과 검증에 서로 다른 서명 키를 사용했어요.', 4, 33,
    '발급기와 검증기가 같은 알고리즘과 키 버전을 바라보는지 확인하세요. 비대칭 서명은 발급 키에 대응하는 공개 키로 검증하세요.'],
  ['저장했는데 행이 두 번 들어감', 'LOGIC', 'MEDIUM', null, '저장 버튼을 누른 뒤 같은 내용의 행이 두 개 생겨요.', null, 0, 0],
];

const volumes: Array<[string, string, Sample[]]> = [
  ['SPR', 'Spring', spring],
  ['RCT', 'React', [
    ['렌더링이 반복되다 멈춤', 'RUNTIME', 'EASY', 'Too many re-renders', 'Too many re-renders. React limits the number of renders.', '렌더링 중에 상태를 바꾸는 코드가 반복 실행돼요.', 12, 87,
      '사용자 동작에 따른 상태 변경을 이벤트 핸들러 안으로 옮기세요. onClick에는 호출 결과 대신 함수를 전달하세요.'],
    ['리스트 항목 키 누락', 'SYNTAX', 'BEGINNER', 'unique "key" prop', 'Each child in a list should have a unique "key" prop.', '배열로 렌더링한 항목에 고유한 key가 없어요.', 7, 50,
      'map에서 반환하는 최상위 요소의 key에 데이터의 고유 ID를 쓰세요. 목록을 재정렬해도 같은 항목의 key는 유지되어야 해요.'],
  ]],
  ['DB', 'DB', [
    ['고유 값이 중복됨', 'DB', 'EASY', '1062', 'ERROR 1062: Duplicate entry for key <KEY>', '유니크 인덱스가 적용된 열에 기존 값이 다시 들어왔어요.', 8, 66,
      '메시지에 나온 인덱스를 확인하세요. 기존 행을 갱신하려는 요청이라면 해당 행의 식별자로 UPDATE하고, 신규 값이어야 한다면 중복을 안내하세요.'],
  ]],
  ['JAVA', 'Java', [
    ['값이 없는 객체에 접근', 'RUNTIME', 'BEGINNER', 'NullPointerException', 'java.lang.NullPointerException: Cannot invoke method on null', '객체가 초기화되기 전에 메서드를 호출했어요.', 11, 72,
      '스택 트레이스에서 처음 등장하는 애플리케이션 코드 줄을 확인하세요. 그 객체를 만드는 경로에서 null이 가능한지 확인하고 호출 전에 처리하세요.'],
  ]],
  ['GIT', 'Git', [
    ['원격 브랜치 푸시 거절', 'CONFIG', 'EASY', 'non-fast-forward', '[rejected] main -> main (non-fast-forward)', '원격 브랜치에 로컬에 없는 커밋이 있어요.', 9, 68,
      'git fetch로 원격에 추가된 커밋을 가져오고 로컬 변경과 비교하세요. 팀이 사용하는 merge 또는 rebase 방식으로 통합하고 다시 푸시하세요.'],
  ]],
  ['PY', 'Python', [
    ['모듈을 찾을 수 없음', 'DEPENDENCY', 'BEGINNER', 'ModuleNotFoundError', 'ModuleNotFoundError: No module named <NAME>', '현재 활성화된 환경에 패키지가 설치되어 있지 않아요.', 6, 42,
      '프로젝트 가상 환경을 활성화한 뒤 같은 인터프리터로 python -m pip를 실행해 의존성을 설치하세요.'],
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

const samplesByBook = volumes.map(([, , samples], index) => samples.map(
  ([name, category, difficulty, fixedValue, snapshot, causeSummary, likeCount, viewCount, solution], ordinal) => {
    const errorId = (index + 1) * 100 + ordinal + 1;
    const snapshotType = fixedValue ? 'RAW' : 'SYMPTOM';
    const firstFinder = '샘플 사용자';
    const deck: DemoCard[] = [];
    if (causeSummary && solution) {
      deck.push({
        cardId: errorId,
        title: name,
        rawType: snapshotType,
        rawText: snapshot,
        codeFile: errorId === 101 ? 'UserService.java' : null,
        code: errorId === 101 ? springCode : null,
        cause: causeSummary,
        solution,
        author: { nickname: firstFinder },
        likeCount,
        folded: false,
      });
    }
    if (errorId === 101) deck.push(...springAlternatives);

    const error: ErrorEntry = {
      errorId,
      code: `${books[index].code}-${String(ordinal + 1).padStart(3, '0')}`,
      name,
      category: categories.find((item) => item.code === category) ?? categories[9],
      difficulty,
      fixedValue,
      snapshot,
      snapshotType,
      firstFinder,
      cardCount: deck.length,
      rep: causeSummary ? { causeSummary, likeCount, viewCount } : null,
    };
    return { error, deck };
  },
));
const entries = samplesByBook.map((samples) => samples.map(({ error }) => error));
const demoCardsById = new Map(samplesByBook.flatMap((samples) =>
  samples.flatMap(({ deck }) => deck.map((card) => [card.cardId, card] as const)),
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
  async error(id) {
    const bookIndex = Math.floor(id / 100) - 1;
    const sample = samplesByBook[bookIndex]?.find(({ error }) => error.errorId === id);
    if (!sample) return null;
    const { error, deck } = sample;
    return {
      error,
      book: books[bookIndex],
      representativeCardId: deck[0]?.cardId ?? null,
      cards: deck.map(({ cardId, title, author, likeCount, folded, cause, solution }) => ({
        cardId, title, author, likeCount, folded, causeSummary: cause, solutionSummary: solution,
      })),
    };
  },
  async card(id) {
    return demoCardsById.get(id) ?? null;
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
