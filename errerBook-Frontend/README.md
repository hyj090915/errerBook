# 에러 도감 프론트엔드

React, TypeScript, Vite, Tailwind CSS로 구현한 도감 책장과 도감별 오류 목록입니다.

## 로컬 실행

Node.js 20.19 이상 또는 22.12 이상을 사용합니다.

```sh
npm ci
npm run dev
npm run build
```

기본 실행은 화면에 표시된 샘플 데이터를 사용합니다. 검색과 필터 조건은 URL에 남아 새로고침하거나 뒤로 가도 유지됩니다.

## 백엔드 조회 API 연동

`.env.local`에서 데이터 모드를 전환합니다.

```dotenv
VITE_DATA_SOURCE=api
VITE_API_PROXY_TARGET=http://localhost:8080
```

Vite는 개발 및 미리보기 서버의 `/api` 요청을 Spring Boot로 전달합니다. 배포 시에는 같은 출처에서 `/api`를 라우팅하거나 빌드 전에 `VITE_API_BASE_URL`을 해당 API의 기본 주소로 지정하세요. 브라우저가 다른 출처의 API에 직접 접근하는 구성에서는 백엔드 CORS 설정이 필요합니다. 정적 호스팅은 `/books/:bookId` 직접 접근에 대해 `index.html`을 반환해야 합니다.

`GET /api/books`, `GET /api/books/{bookId}`, `GET /api/categories`, `GET /api/books/{bookId}/errors`를 호출합니다. 명세에 세부 형식이 없는 책 응답은 `id`, `code`, `name`, `logoUrl`, `errorCount`로 가정합니다. 페이지 요청은 0부터 시작하고, 응답은 `content`와 `totalElements`, `totalPages`를 사용합니다. 페이지 집계가 `page` 안에 있는 형식도 지원합니다. 오류 검색 메타는 최상위 필드에 있다고 가정합니다.
