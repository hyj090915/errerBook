-- 로컬 예시 데이터. local 프로필에서 users 테이블이 비어 있을 때만 SampleDataLoader가 실행한다.
-- 예시 계정: dev01@errerbook.dev ~ dev20@errerbook.dev, 비밀번호 sample1234!

-- 사용자 20명
INSERT INTO users (email, password, nickname, created_at)
WITH RECURSIVE seq (n) AS (SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20)
SELECT CONCAT('dev', LPAD(n, 2, '0'), '@errerbook.dev'),
       '$2y$10$sXhjAbeyduMB1ncinS50QuLw5Eh6uLEHvuJsPRNfEfkoXe..DvEO2',
       CONCAT('dev', LPAD(n, 2, '0')),
       NOW() - INTERVAL (40 - n) DAY
FROM seq;

SET @dev01 = (SELECT id FROM users WHERE nickname = 'dev01');
SET @dev02 = (SELECT id FROM users WHERE nickname = 'dev02');
SET @dev03 = (SELECT id FROM users WHERE nickname = 'dev03');
SET @dev04 = (SELECT id FROM users WHERE nickname = 'dev04');
SET @dev05 = (SELECT id FROM users WHERE nickname = 'dev05');
SET @dev06 = (SELECT id FROM users WHERE nickname = 'dev06');
SET @dev07 = (SELECT id FROM users WHERE nickname = 'dev07');
SET @dev08 = (SELECT id FROM users WHERE nickname = 'dev08');
SET @dev09 = (SELECT id FROM users WHERE nickname = 'dev09');
SET @dev10 = (SELECT id FROM users WHERE nickname = 'dev10');
SET @dev11 = (SELECT id FROM users WHERE nickname = 'dev11');
SET @dev12 = (SELECT id FROM users WHERE nickname = 'dev12');
SET @dev13 = (SELECT id FROM users WHERE nickname = 'dev13');
SET @dev14 = (SELECT id FROM users WHERE nickname = 'dev14');
SET @dev15 = (SELECT id FROM users WHERE nickname = 'dev15');
SET @dev16 = (SELECT id FROM users WHERE nickname = 'dev16');
SET @dev17 = (SELECT id FROM users WHERE nickname = 'dev17');
SET @dev18 = (SELECT id FROM users WHERE nickname = 'dev18');
SET @dev19 = (SELECT id FROM users WHERE nickname = 'dev19');
SET @dev20 = (SELECT id FROM users WHERE nickname = 'dev20');

SET @spr = (SELECT id FROM books WHERE code = 'SPR');
SET @rct = (SELECT id FROM books WHERE code = 'RCT');
SET @db = (SELECT id FROM books WHERE code = 'DB');
SET @java = (SELECT id FROM books WHERE code = 'JAVA');
SET @git = (SELECT id FROM books WHERE code = 'GIT');
SET @py = (SELECT id FROM books WHERE code = 'PY');

SET @syntax = (SELECT id FROM categories WHERE code = 'SYNTAX');
SET @type = (SELECT id FROM categories WHERE code = 'TYPE');
SET @runtime = (SELECT id FROM categories WHERE code = 'RUNTIME');
SET @config = (SELECT id FROM categories WHERE code = 'CONFIG');
SET @dependency = (SELECT id FROM categories WHERE code = 'DEPENDENCY');
SET @network = (SELECT id FROM categories WHERE code = 'NETWORK');
SET @dbcat = (SELECT id FROM categories WHERE code = 'DB');
SET @logic = (SELECT id FROM categories WHERE code = 'LOGIC');
SET @style = (SELECT id FROM categories WHERE code = 'STYLE');
SET @unclassified = (SELECT id FROM categories WHERE code = 'UNCLASSIFIED');

-- 오류 항목. 대표 카드는 카드를 넣은 뒤 계산한다.
-- SPR 8개(많음), RCT, JAVA, PY 2개, DB, GIT 1개(적음), 나머지 책 0개(없음)
INSERT INTO error_entries
    (book_id, number, name, category_id, fixed_value, difficulty, snapshot, snapshot_type,
     ai_confidence, ai_edited, first_finder_id, created_at)
VALUES
    (@spr, 1, '지연 로딩 프록시 초기화 실패', @runtime, 'LazyInitializationException', 'MEDIUM',
     'LazyInitializationException: could not initialize proxy [User#<ID>] - no Session', 'RAW',
     0.92, FALSE, @dev02, NOW() - INTERVAL 30 DAY),
    (@spr, 2, '빈 순환 참조', @config, 'BeanCurrentlyInCreationException', 'MEDIUM',
     'BeanCurrentlyInCreationException: Requested bean is currently in creation', 'RAW',
     0.88, TRUE, @dev03, NOW() - INTERVAL 28 DAY),
    (@spr, 3, 'CORS 정책으로 요청 차단', @network, 'CORS', 'EASY',
     'CORS policy: No ''Access-Control-Allow-Origin'' header is present on the requested resource', 'RAW',
     0.95, FALSE, @dev04, NOW() - INTERVAL 25 DAY),
    (@spr, 4, '포트 8080이 이미 사용 중', @config, 'Port 8080 was already in use', 'BEGINNER',
     'Web server failed to start. Port 8080 was already in use.', 'RAW',
     0.97, FALSE, @dev05, NOW() - INTERVAL 20 DAY),
    (@spr, 5, 'JSON 직렬화 무한 순환', @runtime, 'StackOverflowError', 'MEDIUM',
     'StackOverflowError at com.fasterxml.jackson.databind.ser.BeanSerializer', 'RAW',
     0.81, FALSE, @dev06, NOW() - INTERVAL 15 DAY),
    (@spr, 6, '엔티티 기본 생성자 없음', @syntax, 'InstantiationException', 'EASY',
     'InstantiationException: No default constructor for entity: <NAME>', 'RAW',
     NULL, FALSE, @dev14, NOW() - INTERVAL 10 DAY),
    (@spr, 7, 'JWT 서명 검증 실패', @config, 'SignatureException', 'HARD',
     'SignatureException: JWT signature does not match locally computed signature', 'RAW',
     0.74, FALSE, @dev01, NOW() - INTERVAL 5 DAY),
    (@spr, 8, '저장했는데 행이 두 번 들어감', @logic, NULL, 'HARD',
     '저장 버튼을 누른 뒤 같은 내용의 행이 두 개 생겨요.', 'SYMPTOM',
     0.45, TRUE, @dev15, NOW() - INTERVAL 1 DAY),
    (@rct, 1, '렌더링이 반복되다 멈춤', @runtime, 'Too many re-renders', 'EASY',
     'Too many re-renders. React limits the number of renders to prevent an infinite loop.', 'RAW',
     0.90, FALSE, @dev02, NOW() - INTERVAL 22 DAY),
    (@rct, 2, '리스트 항목 키 누락', @style, 'unique "key" prop', 'BEGINNER',
     'Warning: Each child in a list should have a unique "key" prop.', 'RAW',
     0.86, TRUE, @dev17, NOW() - INTERVAL 12 DAY),
    (@db, 1, '고유 값이 중복됨', @dbcat, '1062', 'EASY',
     'ERROR 1062 (23000): Duplicate entry <VALUE> for key <KEY>', 'RAW',
     0.93, FALSE, @dev18, NOW() - INTERVAL 18 DAY),
    (@java, 1, '값이 없는 객체에 접근', @runtime, 'NullPointerException', 'BEGINNER',
     'java.lang.NullPointerException: Cannot invoke "String.length()" because "<VAR>" is null', 'RAW',
     0.96, FALSE, @dev19, NOW() - INTERVAL 16 DAY),
    (@java, 2, '잘못된 타입으로 형변환', @type, 'ClassCastException', 'MEDIUM',
     'java.lang.ClassCastException: class java.lang.Integer cannot be cast to class java.lang.String', 'RAW',
     0.79, FALSE, @dev20, NOW() - INTERVAL 8 DAY),
    (@git, 1, '원격 브랜치 푸시 거절', @config, 'non-fast-forward', 'EASY',
     '! [rejected] main -> main (non-fast-forward)', 'RAW',
     0.91, FALSE, @dev02, NOW() - INTERVAL 14 DAY),
    (@py, 1, '모듈을 찾을 수 없음', @dependency, 'ModuleNotFoundError', 'BEGINNER',
     'ModuleNotFoundError: No module named <NAME>', 'RAW',
     0.94, FALSE, @dev03, NOW() - INTERVAL 9 DAY),
    (@py, 2, '설치 중 알 수 없는 오류', @unclassified, NULL, 'HARD',
     '설치 명령을 실행하면 아무 메시지 없이 멈춰요.', 'SYMPTOM',
     0.38, FALSE, @dev01, NOW() - INTERVAL 2 DAY);

SET @spr1 = (SELECT id FROM error_entries WHERE book_id = @spr AND number = 1);
SET @spr2 = (SELECT id FROM error_entries WHERE book_id = @spr AND number = 2);
SET @spr3 = (SELECT id FROM error_entries WHERE book_id = @spr AND number = 3);
SET @spr4 = (SELECT id FROM error_entries WHERE book_id = @spr AND number = 4);
SET @spr5 = (SELECT id FROM error_entries WHERE book_id = @spr AND number = 5);
SET @spr6 = (SELECT id FROM error_entries WHERE book_id = @spr AND number = 6);
SET @spr8 = (SELECT id FROM error_entries WHERE book_id = @spr AND number = 8);
SET @rct1 = (SELECT id FROM error_entries WHERE book_id = @rct AND number = 1);
SET @rct2 = (SELECT id FROM error_entries WHERE book_id = @rct AND number = 2);
SET @db1 = (SELECT id FROM error_entries WHERE book_id = @db AND number = 1);
SET @java1 = (SELECT id FROM error_entries WHERE book_id = @java AND number = 1);
SET @java2 = (SELECT id FROM error_entries WHERE book_id = @java AND number = 2);
SET @git1 = (SELECT id FROM error_entries WHERE book_id = @git AND number = 1);
SET @py1 = (SELECT id FROM error_entries WHERE book_id = @py AND number = 1);

-- 모든 값을 채운 카드
INSERT INTO cards
    (error_entry_id, user_id, title, raw_type, raw_text, stack_trace, code_lang, code_file, code, run_command,
     http_method, http_path, http_status, http_request_body, http_response_body, config_file, config_content,
     expected_result, actual_result, cause, solution, like_count, dislike_count, view_count, created_at, updated_at)
VALUES
    (@spr1, @dev02, '트랜잭션 밖에서 연관 엔티티 접근', 'RAW',
     'org.hibernate.LazyInitializationException: could not initialize proxy [com.example.User#3] - no Session',
     'org.hibernate.LazyInitializationException: could not initialize proxy [com.example.User#3] - no Session\n\tat org.hibernate.proxy.AbstractLazyInitializer.initialize(AbstractLazyInitializer.java:165)\n\tat com.example.order.OrderController.create(OrderController.java:42)',
     'java', 'OrderController.java',
     'Order order = orderService.create(request);\nreturn new OrderResponse(order.getId(), order.getUser().getNickname());',
     './gradlew bootRun',
     'POST', '/api/orders', 500,
     '{"productId": 7, "quantity": 2}',
     '{"status": 500, "code": "INTERNAL_ERROR", "message": "서버 오류가 발생했습니다."}',
     'application.yml', 'spring:\n  jpa:\n    open-in-view: false',
     '주문 생성 후 주문자 닉네임이 응답에 포함된다.',
     '500 오류와 함께 LazyInitializationException이 발생한다.',
     '서비스의 트랜잭션이 끝난 뒤 컨트롤러에서 지연 로딩 필드인 user에 접근했어요. open-in-view가 꺼져 있어서 세션이 이미 닫혀 있었어요.',
     '응답 DTO 변환을 서비스 트랜잭션 안으로 옮기고, user가 꼭 필요한 조회는 fetch join으로 함께 가져오도록 바꿨어요.',
     15, 1, 420, NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 29 DAY);

-- 나머지 카드
INSERT INTO cards
    (error_entry_id, user_id, title, raw_type, raw_text, code_lang, code, cause, solution,
     expected_result, actual_result, like_count, dislike_count, view_count, created_at, updated_at, deleted_at)
VALUES
    (@spr1, @dev03, 'fetch join으로 한 번에 조회', 'RAW',
     'LazyInitializationException: could not initialize proxy - no Session',
     'java', '@Query("select o from Order o join fetch o.user where o.id = :id")\nOptional<Order> findWithUser(Long id);',
     '목록 조회 후 연관 엔티티를 트랜잭션 밖에서 꺼냈어요.',
     '필요한 연관 엔티티를 fetch join으로 같이 조회했어요.',
     NULL, NULL, 9, 0, 210, NOW() - INTERVAL 27 DAY, NOW() - INTERVAL 27 DAY, NULL),
    (@spr1, @dev04, '조회 메서드에 readOnly 트랜잭션 적용', 'RAW',
     'LazyInitializationException: failed to lazily initialize a collection of role: User.orders',
     'java', '@Transactional(readOnly = true)\npublic UserResponse find(Long id) { ... }',
     '서비스 메서드에 트랜잭션이 없어서 조회 직후 세션이 닫혔어요.',
     '조회 메서드에 @Transactional(readOnly = true)를 붙이고 DTO 변환까지 안에서 처리했어요.',
     NULL, NULL, 6, 2, 150, NOW() - INTERVAL 24 DAY, NOW() - INTERVAL 24 DAY, NULL),
    (@spr1, @dev05, 'open-in-view를 켜서 임시로 해결', 'RAW',
     'LazyInitializationException: could not initialize proxy - no Session',
     NULL, NULL,
     'open-in-view가 꺼져 있었어요.',
     'spring.jpa.open-in-view를 true로 바꿨어요. 커넥션을 오래 잡아서 권장하지 않는 방법이에요.',
     NULL, NULL, 2, 7, 95, NOW() - INTERVAL 21 DAY, NOW() - INTERVAL 21 DAY, NULL),
    (@spr1, @dev06, '엔티티 대신 DTO 반환', 'RAW',
     'LazyInitializationException during JSON serialization',
     NULL, NULL,
     '컨트롤러가 엔티티를 그대로 반환해서 직렬화 중에 지연 로딩이 일어났어요.',
     '서비스에서 DTO로 바꿔서 반환했어요.',
     NULL, NULL, 4, 0, 60, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 12 DAY, NULL),
    (@spr1, @dev07, '작성자가 지운 카드', 'RAW',
     'LazyInitializationException',
     NULL, NULL, NULL, NULL,
     NULL, NULL, 0, 0, 10, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY),

    (@spr2, @dev03, '생성자 주입 순환 끊기', 'RAW',
     'The dependencies of some of the beans in the application context form a cycle: orderService -> paymentService -> orderService',
     'java', NULL,
     'OrderService와 PaymentService가 서로를 생성자로 주입받고 있었어요.',
     '공통 로직을 새 컴포넌트로 빼서 한쪽 방향으로만 의존하게 바꿨어요.',
     NULL, NULL, 8, 0, 180, NOW() - INTERVAL 28 DAY, NOW() - INTERVAL 28 DAY, NULL),
    (@spr2, @dev08, '@Lazy로 우회', 'RAW',
     'BeanCurrentlyInCreationException: Error creating bean with name ''orderService''',
     'java', 'public OrderService(@Lazy PaymentService paymentService) { ... }',
     '두 빈이 서로를 생성자로 주입했어요.',
     '한쪽 생성자 파라미터에 @Lazy를 붙여 프록시를 주입받게 했어요.',
     NULL, NULL, 3, 1, 70, NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 19 DAY, NULL),
    (@spr2, @dev09, '이벤트로 의존 관계 분리', 'RAW',
     'Requested bean is currently in creation: Is there an unresolvable circular reference?',
     NULL, NULL,
     '결제 완료 후 주문 상태를 바꾸려고 서로 호출하고 있었어요.',
     'ApplicationEventPublisher로 결제 완료 이벤트를 발행하고 주문 쪽에서 구독하게 바꿨어요.',
     NULL, NULL, 1, 0, 12, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NULL),

    (@spr3, @dev04, 'WebMvcConfigurer로 허용 출처 추가', 'RAW',
     'Access to fetch at ''http://localhost:8080/api/books'' from origin ''http://localhost:5173'' has been blocked by CORS policy',
     'java', 'registry.addMapping("/api/**").allowedOrigins("http://localhost:5173").allowedMethods("*");',
     '프론트 개발 서버 출처가 허용 목록에 없었어요.',
     'WebMvcConfigurer의 addCorsMappings에서 프론트 출처를 허용했어요.',
     NULL, NULL, 12, 0, 401, NOW() - INTERVAL 25 DAY, NOW() - INTERVAL 25 DAY, NULL),
    (@spr3, @dev10, 'Security 설정에 cors 추가', 'RAW',
     'Response to preflight request doesn''t pass access control check',
     'java', 'http.cors(Customizer.withDefaults());',
     'Spring Security가 preflight 요청을 먼저 막고 있었어요.',
     'SecurityFilterChain에 cors()를 켜고 CorsConfigurationSource 빈을 등록했어요.',
     NULL, NULL, 5, 1, 120, NOW() - INTERVAL 17 DAY, NOW() - INTERVAL 17 DAY, NULL),
    (@spr3, @dev11, 'Vite 프록시로 우회', 'RAW',
     'blocked by CORS policy',
     NULL, NULL,
     '개발 환경에서 출처가 달랐어요.',
     'vite.config의 server.proxy로 /api 요청을 백엔드로 넘겼어요.',
     NULL, NULL, 1, 0, 30, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY, NULL),
    (@spr3, @dev12, '모든 출처를 허용하면 됨', 'RAW',
     'blocked by CORS policy',
     NULL, NULL,
     'CORS 설정이 없었어요.',
     'allowedOrigins("*")로 전부 열었어요.',
     NULL, NULL, 2, 16, 300, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, NULL),

    (@spr5, @dev06, '@JsonIgnore로 순환 끊기', 'RAW',
     'java.lang.StackOverflowError at com.fasterxml.jackson.databind.ser.std.BeanSerializerBase.serializeFields',
     'java', '@JsonIgnore\n@OneToMany(mappedBy = "user")\nprivate List<Order> orders;',
     '양방향 연관관계 엔티티를 그대로 응답으로 내보냈어요.',
     '반대쪽 필드에 @JsonIgnore를 붙였어요.',
     NULL, NULL, 5, 0, 80, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY, NULL),
    (@spr5, @dev13, '응답 DTO를 따로 만들기', 'RAW',
     'Infinite recursion (StackOverflowError)',
     NULL, NULL,
     '엔티티를 응답 객체로 사용했어요.',
     '응답 전용 record를 만들고 필요한 값만 담아서 반환했어요.',
     NULL, NULL, 7, 0, 95, NOW() - INTERVAL 13 DAY, NOW() - INTERVAL 13 DAY, NULL),

    (@spr6, @dev14, '기본 생성자 추가', 'RAW',
     'InstantiationException: No default constructor for entity: com.example.Book',
     NULL, NULL,
     '엔티티에 인자 없는 생성자가 없었어요.',
     '@NoArgsConstructor(access = AccessLevel.PROTECTED)를 붙였어요.',
     NULL, NULL, 0, 0, 25, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY),

    (@spr8, @dev15, '버튼을 두 번 눌러 요청이 두 번 감', 'SYMPTOM',
     '저장 버튼을 빠르게 두 번 누르면 같은 글이 두 개 저장돼요. 오류 메시지는 없어요.',
     NULL, NULL, NULL, NULL,
     '글이 한 번만 저장된다.',
     '같은 내용의 글이 두 개 저장된다.',
     0, 0, 0, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL),

    (@rct1, @dev02, '렌더링 중 setState 호출 제거', 'RAW',
     'Uncaught Error: Too many re-renders. React limits the number of renders to prevent an infinite loop.',
     'tsx', '<button onClick={setOpen(true)}>열기</button>',
     'onClick에 함수가 아니라 호출 결과를 넘겨서 렌더링마다 상태가 바뀌었어요.',
     'onClick={() => setOpen(true)}처럼 함수로 감쌌어요.',
     NULL, NULL, 12, 0, 87, NOW() - INTERVAL 22 DAY, NOW() - INTERVAL 22 DAY, NULL),
    (@rct1, @dev16, 'useEffect 의존성 배열 확인', 'RAW',
     'Maximum update depth exceeded',
     'tsx', NULL,
     'useEffect 안에서 바꾸는 상태가 의존성 배열에 들어 있었어요.',
     '의존성 배열에서 해당 상태를 빼고 계산 값은 useMemo로 옮겼어요.',
     NULL, NULL, 3, 0, 20, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NULL),

    (@rct2, @dev17, 'map에 고유 key 지정', 'RAW',
     'Warning: Each child in a list should have a unique "key" prop.',
     'tsx', '{books.map((book) => <BookCard key={book.id} book={book} />)}',
     '배열로 렌더링한 항목에 key가 없었어요.',
     '배열 인덱스 대신 각 항목의 id를 key로 넣었어요.',
     NULL, NULL, 7, 0, 50, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 12 DAY, NULL),

    (@db1, @dev18, '저장 전에 중복 여부 확인', 'RAW',
     'ERROR 1062 (23000): Duplicate entry ''abc@example.org'' for key ''users.uq_users_email''',
     'sql', NULL,
     '이미 있는 이메일로 회원가입 요청이 들어왔어요.',
     '저장 전에 existsByEmail로 확인하고, 동시에 들어온 요청은 DataIntegrityViolationException을 잡아서 409로 응답했어요.',
     NULL, NULL, 8, 0, 66, NOW() - INTERVAL 18 DAY, NOW() - INTERVAL 18 DAY, NULL),

    (@java1, @dev19, 'Optional로 null 처리', 'RAW',
     'java.lang.NullPointerException: Cannot invoke "String.length()" because "name" is null',
     'java', 'String name = Optional.ofNullable(user.getName()).orElse("");',
     '값이 없는 필드를 확인 없이 사용했어요.',
     'Optional로 감싸서 기본값을 넣었어요.',
     NULL, NULL, 11, 0, 72, NOW() - INTERVAL 16 DAY, NOW() - INTERVAL 16 DAY, NULL),

    (@java2, @dev20, 'instanceof 패턴 매칭으로 확인', 'RAW',
     'java.lang.ClassCastException: class java.lang.Integer cannot be cast to class java.lang.String',
     'java', 'if (value instanceof String text) { ... }',
     'Object로 받은 값을 타입 확인 없이 String으로 형변환했어요.',
     'instanceof 패턴 매칭으로 타입을 확인한 뒤 사용했어요.',
     NULL, NULL, 2, 0, 15, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 8 DAY, NULL),

    (@git1, @dev02, 'pull --rebase 후 다시 push', 'RAW',
     '! [rejected] main -> main (non-fast-forward)\nerror: failed to push some refs',
     'bash', 'git pull --rebase origin main\ngit push origin main',
     '원격 브랜치에 로컬에 없는 커밋이 있었어요.',
     '원격 변경을 rebase로 받아온 뒤 다시 push했어요.',
     NULL, NULL, 9, 0, 68, NOW() - INTERVAL 14 DAY, NOW() - INTERVAL 14 DAY, NULL),

    (@py1, @dev03, '가상환경 활성화 후 설치', 'RAW',
     'ModuleNotFoundError: No module named ''requests''',
     'bash', 'source .venv/bin/activate\npip install requests',
     '패키지를 가상환경 밖에 설치했어요.',
     '가상환경을 활성화한 뒤 다시 설치했어요.',
     NULL, NULL, 6, 0, 42, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY, NULL);

-- 최소 값 카드: 제목과 원문만 있음
INSERT INTO cards (error_entry_id, user_id, title, raw_text, like_count, view_count, created_at, updated_at)
VALUES (@spr4, @dev05, '8080 포트 충돌',
        'Web server failed to start. Port 8080 was already in use.',
        3, 40, NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 20 DAY);

SET @full = (SELECT id FROM cards WHERE title = '트랜잭션 밖에서 연관 엔티티 접근');
SET @fetchjoin = (SELECT id FROM cards WHERE title = 'fetch join으로 한 번에 조회');
SET @circular = (SELECT id FROM cards WHERE title = '생성자 주입 순환 끊기');
SET @cors = (SELECT id FROM cards WHERE title = 'WebMvcConfigurer로 허용 출처 추가');
SET @rerender = (SELECT id FROM cards WHERE title = '렌더링 중 setState 호출 제거');
SET @dup = (SELECT id FROM cards WHERE title = '저장 전에 중복 여부 확인');
SET @push = (SELECT id FROM cards WHERE title = 'pull --rebase 후 다시 push');
SET @venv = (SELECT id FROM cards WHERE title = '가상환경 활성화 후 설치');
SET @foldcard = (SELECT id FROM cards WHERE title = '모든 출처를 허용하면 됨');

-- 환경 (7종류 모두 사용)
INSERT INTO card_envs (card_id, kind, name, version, sort_order) VALUES
    (@full, 'LANGUAGE', 'Java', '21', 1),
    (@full, 'FRAMEWORK', 'Spring Boot', '4.0', 2),
    (@full, 'OS', 'macOS', '15', 3),
    (@full, 'BUILD_TOOL', 'Gradle', '9.0', 4),
    (@full, 'DB', 'MySQL', '8.4', 5),
    (@fetchjoin, 'FRAMEWORK', 'Spring Data JPA', NULL, 1),
    (@cors, 'FRAMEWORK', 'Spring Boot', '4.0', 1),
    (@cors, 'BROWSER', 'Chrome', '131', 2),
    (@rerender, 'FRAMEWORK', 'React', '19', 1),
    (@rerender, 'RUNTIME', 'Node.js', '22', 2),
    (@rerender, 'BROWSER', 'Chrome', NULL, 3),
    (@dup, 'DB', 'MySQL', '8.4', 1),
    (@push, 'OS', 'Windows', '11', 1),
    (@venv, 'LANGUAGE', 'Python', '3.12', 1),
    (@venv, 'OS', 'Ubuntu', '24.04', 2);

-- 재현 단계
INSERT INTO card_steps (card_id, sort_order, content) VALUES
    (@full, 1, 'spring.jpa.open-in-view를 false로 설정한다.'),
    (@full, 2, 'OrderService.create에서 주문을 저장하고 엔티티를 반환한다.'),
    (@full, 3, '컨트롤러에서 order.getUser().getNickname()을 호출한다.'),
    (@full, 4, 'POST /api/orders를 호출하면 500이 난다.'),
    (@circular, 1, 'OrderService 생성자에서 PaymentService를 주입받는다.'),
    (@circular, 2, 'PaymentService 생성자에서 OrderService를 주입받는다.'),
    (@circular, 3, '애플리케이션을 실행한다.'),
    (@rerender, 1, '버튼의 onClick에 setOpen(true)를 그대로 넣는다.'),
    (@rerender, 2, '페이지를 연다.');

-- 참고 링크
INSERT INTO card_links (card_id, sort_order, url) VALUES
    (@full, 1, 'https://docs.jboss.org/hibernate/orm/6.6/userguide/html_single/Hibernate_User_Guide.html#fetching'),
    (@full, 2, 'https://docs.spring.io/spring-boot/appendix/application-properties/index.html'),
    (@cors, 1, 'https://docs.spring.io/spring-framework/reference/web/webmvc-cors.html'),
    (@rerender, 1, 'https://react.dev/reference/react/useState#im-getting-an-error-too-many-re-renders');

-- 투표: 카드의 like_count, dislike_count만큼 작성자를 뺀 사용자 순서대로 넣는다.
INSERT INTO votes (card_id, user_id, type, created_at, updated_at)
SELECT card_id, user_id, IF(rn <= like_count, 'LIKE', 'DISLIKE'), created_at, created_at
FROM (
    SELECT c.id AS card_id, u.id AS user_id, c.like_count, c.dislike_count,
           c.created_at + INTERVAL 1 DAY AS created_at,
           ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) AS rn
    FROM cards c
    JOIN users u ON u.id <> c.user_id
) planned
WHERE rn <= like_count + dislike_count;

-- 댓글: 많음(대표 카드), 적음, 없음. 삭제된 댓글 포함
INSERT INTO comments (card_id, user_id, content, created_at, updated_at, deleted_at) VALUES
    (@full, @dev03, '저도 똑같은 상황이었는데 DTO 변환 위치 옮기니까 해결됐어요.', NOW() - INTERVAL 29 DAY, NOW() - INTERVAL 29 DAY, NULL),
    (@full, @dev04, 'open-in-view를 끈 이유도 같이 적어주시면 좋을 것 같아요.', NOW() - INTERVAL 28 DAY, NOW() - INTERVAL 28 DAY, NULL),
    (@full, @dev02, '본문에 이유 추가했어요!', NOW() - INTERVAL 28 DAY, NOW() - INTERVAL 27 DAY, NULL),
    (@full, @dev08, 'fetch join이랑 EntityGraph 중에 뭐가 나을까요?', NOW() - INTERVAL 25 DAY, NOW() - INTERVAL 25 DAY, NULL),
    (@full, @dev09, '조회 조건이 고정이면 fetch join, 여러 곳에서 재사용하면 EntityGraph가 편했어요.', NOW() - INTERVAL 24 DAY, NOW() - INTERVAL 24 DAY, NULL),
    (@full, @dev10, '광고성 댓글', NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 19 DAY),
    (@full, @dev11, '스택 트레이스까지 있어서 바로 이해됐어요.', NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 10 DAY, NULL),
    (@full, @dev12, '감사합니다. 덕분에 시간 아꼈어요.', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NULL),
    (@cors, @dev05, '배포 환경 출처도 같이 넣어야 하더라고요.', NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 20 DAY, NULL),
    (@cors, @dev06, '맞아요, 환경 변수로 빼두면 편해요.', NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 19 DAY, NULL),
    (@foldcard, @dev13, '운영에서는 위험한 방법이에요.', NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, NULL),
    (@push, @dev07, 'force push보다 이게 안전하네요.', NOW() - INTERVAL 13 DAY, NOW() - INTERVAL 13 DAY, NULL);

-- 점수: (like - dislike) * 2 + ln(view + 1)
UPDATE cards SET score = (like_count - dislike_count) * 2 + LN(view_count + 1);

-- 대표 카드: 삭제되지 않은 카드 중 점수 1등. 카드 0장이면 NULL 유지
UPDATE error_entries e
JOIN (
    SELECT error_entry_id, id, score,
           ROW_NUMBER() OVER (PARTITION BY error_entry_id ORDER BY score DESC, id) AS rn
    FROM cards
    WHERE deleted_at IS NULL
) ranked ON ranked.error_entry_id = e.id AND ranked.rn = 1
SET e.representative_card_id = ranked.id,
    e.representative_score = ranked.score;
