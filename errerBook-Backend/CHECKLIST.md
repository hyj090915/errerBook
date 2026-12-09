# 에러도감 백엔드 체크리스트

기준: 에러도감 ERD · API 명세 (와이어프레임 최종본)
갱신: 2026.12.09

진행: 33개 중 12개 완료

> 이슈는 이 체크리스트 항목 단위로 만들고, PR이 머지되면 해당 항목을 체크함

---

## 1. 공통 기반

- [x] 엔티티 13개 (ERD 컬럼, 제약 일치)
- [x] Flyway 스키마
- [x] 시드 데이터: 카테고리 10개, 도감 13개, 로고 주소
- [x] 로컬 샘플 데이터 (카드 많음, 적음, 없음)
- [x] 공통 에러 응답 `{status, code, message}`
- [ ] Spring Security, JWT 발급과 검증 (Access 토큰만)
- [ ] 권한 적용: 조회는 비로그인, 등록·투표·댓글은 로그인, 수정·삭제는 작성자만
- [ ] S3 연결 (공개 버킷)

## 2. 인증 · users

- [ ] `POST /auth/signup` 회원가입 (BCrypt)
- [ ] `GET /auth/nickname-check` 닉네임 중복 확인
- [ ] `POST /auth/login` 토큰 발급
- [ ] `GET /users/me` 내 정보

## 3. categories · books

- [x] `GET /categories` 카테고리 목록
- [x] `GET /books` 책장 (정렬: 오류 수, 이름, 최근)
- [x] `GET /books/{bookId}` 책 제목, 오류 수

## 4. error_entries 오류

- [x] `GET /books/{bookId}/errors` 목록, 검색, 필터
- [x] `GET /errors/{errorId}` 상세, 카드 요약, 비슷한 오류 3개
- [ ] `POST /errors` 새 오류와 첫 카드, 도감 번호 발급
- [ ] `POST /errors/{errorId}/cards` 기존 오류에 카드 추가

## 5. cards 카드

- [x] `GET /cards/{cardId}` 본문, 조회수 (비로그인)
- [ ] 로그인 사용자 조회수, `myVote`, `isMine` 채우기
- [ ] `PUT /cards/{cardId}` 수정 (작성자만)
- [ ] `DELETE /cards/{cardId}` 소프트 삭제, 대표 카드 다시 계산

환경, 재현 단계, 링크, 이미지는 카드 등록과 수정 때 같이 저장

## 6. votes 투표

- [ ] `PUT /cards/{cardId}/vote` 좋아요, 싫어요 (자기 카드 불가)
- [ ] `DELETE /cards/{cardId}/vote` 투표 취소

## 7. comments 댓글

- [x] `GET /cards/{cardId}/comments` 최신순 목록
- [ ] 목록 `isMine` 채우기
- [ ] `POST /cards/{cardId}/comments` 작성
- [ ] `PATCH /comments/{commentId}` 수정 (작성자만)
- [ ] `DELETE /comments/{commentId}` 소프트 삭제 (작성자만)

## 8. 등록 흐름

- [ ] `POST /uploads/presigned` 이미지 업로드 주소 (jpg, png, webp, 5MB, 카드당 3장)
- [ ] `POST /register/similar` 2단계 비슷한 오류
- [ ] `POST /register/classify` 3단계 AI 분류 (신뢰도 0.7 미만이면 미분류 처리)

---

## 핵심 규칙

진행 개수에 넣지 않음. 해당 API를 만들 때 같이 확인

- [x] 카드 점수 공식, 조회수 구간 돌파 때 재계산
- [ ] 투표할 때 점수 바로 재계산
- [x] 대표 카드 갱신 (조회수 구간 돌파)
- [ ] 대표 카드 갱신 (카드 생성, 투표, 삭제)
- [x] 카드 접힘 `folded`
- [x] 조회수 하루 1회 (쿠키 `guest_key`)
- [x] 검색 순서: 고정 값 일치, 검색 점수, 대표 점수
- [x] 비슷한 오류: 같은 책, 같은 카테고리 가산
- [x] 원인, 해결 요약 60자 자르기
- [ ] 도감 번호 충돌 나면 최대 3번 재시도
- [ ] 마지막 카드가 삭제돼도 오류는 남김

## 확인 필요

- 첫 발견자 형식: 백엔드는 `{userId, nickname}`, 프론트는 닉네임 문자열. 어느 쪽에 맞출지 정해야 함
