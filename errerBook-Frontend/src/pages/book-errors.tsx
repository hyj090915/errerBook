import { useCallback } from 'react';
import { Link, useParams } from 'react-router-dom';
import { catalog } from '../catalog';
import { ErrorCard } from '../components/cards';
import { LoadState, Pagination, SearchForm, SortSelect, useCatalogParams } from '../components/catalog-controls';
import { difficulties, errorSorts, type Book, type Category, type Difficulty } from '../models';
import { useResource } from '../use-resource';

const pageSize = 12;

function MissingBook() {
  return (
    <main id="main" className="page-container">
      <div className="notice">
        <h1>도감을 찾을 수 없어요.</h1>
        <Link className="button" to="/">도감 책장으로</Link>
      </div>
    </main>
  );
}

export function BookErrors() {
  const { bookId } = useParams();
  const id = Number(bookId);
  if (!/^\d+$/.test(bookId ?? '') || !Number.isSafeInteger(id) || id < 1) return <MissingBook />;
  return <BookContents key={id} id={id} />;
}

function BookContents({ id }: { id: number }) {
  const loadBook = useCallback(async (signal: AbortSignal) => {
    const source = await catalog;
    const book = await source.book(id, signal);
    if (!book) return null;
    return { book, categories: await source.categories(signal) };
  }, [id]);
  const bookInfo = useResource(loadBook);

  if (bookInfo.status === 'ready' && !bookInfo.data) return <MissingBook />;

  return (
    <main id="main" className="page-container">
      <nav className="breadcrumb" aria-label="현재 위치">
        <Link to="/">도감 책장</Link>
        {bookInfo.status === 'ready' && bookInfo.data && <><span aria-hidden="true">/</span>
          <span aria-current="page">{bookInfo.data.book.name} 도감</span></>}
      </nav>
      {bookInfo.status !== 'ready' && <LoadState failed={bookInfo.status === 'failed'} retry={bookInfo.retry} />}
      {bookInfo.status === 'ready' && bookInfo.data && <ErrorList {...bookInfo.data} />}
    </main>
  );
}

function ErrorList({ book, categories }: { book: Book; categories: Category[] }) {
  const { params, q, page, sort, update, selectPage } = useCatalogParams(errorSorts, 'popular');
  const categoryParam = params.get('category') ?? '';
  const category = categories.some((entry) => entry.code === categoryParam) ? categoryParam : '';
  const difficultyParam = params.get('difficulty') ?? '';
  const difficulty = Object.hasOwn(difficulties, difficultyParam) ? difficultyParam as Difficulty : '';
  const loadErrors = useCallback(async (signal: AbortSignal) =>
    (await catalog).errors(book.id, { q, sort, category, difficulty, page, size: pageSize }, signal),
  [book.id, q, sort, category, difficulty, page]);
  const errors = useResource(loadErrors);

  return (
    <>
      <header className="book-heading">
        <div className="flex flex-wrap items-baseline gap-x-3">
          <h1>{book.name} 도감</h1><span>오류 {book.errorCount}개</span>
        </div>
        <SearchForm multiline label={`${book.name} 도감에서 오류 검색`} value={q}
          placeholder="오류 메시지, 코드 또는 증상으로 검색"
          onSearch={(query) => update({ q: query })} />
        <p>오류 원문을 통째로 붙여넣어도 검색할 수 있어요.</p>
      </header>

      <section className="filter-panel" aria-label="오류 필터">
        <fieldset>
          <legend>카테고리</legend>
          <div className="filter-chips">
            <button type="button" aria-pressed={!category} onClick={() => update({ category: '' })}>전체</button>
            {categories.map((item) => (
              <button key={item.code} type="button" aria-pressed={category === item.code}
                onClick={() => update({ category: item.code })}>
                <span style={{ background: item.colorHex }} aria-hidden="true" />{item.name}
              </button>
            ))}
          </div>
        </fieldset>
        <fieldset>
          <legend>난이도</legend>
          <div className="filter-chips">
            <button type="button" aria-pressed={!difficulty} onClick={() => update({ difficulty: '' })}>전체</button>
            {Object.entries(difficulties).map(([key, item]) => (
              <button key={key} type="button" aria-pressed={difficulty === key}
                onClick={() => update({ difficulty: key })}>{item.label} <span aria-hidden="true">{'★'.repeat(item.stars)}</span></button>
            ))}
          </div>
        </fieldset>
      </section>

      <section className="results-section" aria-labelledby="results-title">
        <div className="section-toolbar">
          <div className="flex flex-wrap items-baseline gap-x-3 gap-y-1">
            <h2 id="results-title">{q ? '검색 결과' : '오류 목록'}</h2>
            {errors.status === 'ready' && <span role="status">{errors.data.totalElements}건</span>}
          </div>
          <SortSelect options={errorSorts} value={sort} disabled={Boolean(q)} onChange={(value) => update({ sort: value })} />
        </div>
        {errors.status !== 'ready' && <LoadState failed={errors.status === 'failed'} retry={errors.retry} />}
        {errors.status === 'ready' && <>
          {q && errors.data.recognizedFixedValue && (
            <p className="search-summary">
              인식된 고정 값 <code>{errors.data.recognizedFixedValue}</code>
              <span>일치 {errors.data.fixedMatchCount}건 · 비슷한 오류 {errors.data.similarCount}건</span>
            </p>
          )}
          {errors.data.content.length ? <>
            <div className="error-grid">{errors.data.content.map((entry) => <ErrorCard key={entry.errorId} entry={entry} />)}</div>
            <Pagination page={page} count={errors.data.totalPages} onChange={selectPage} />
          </> : (
            <div className="notice">
              {errors.data.totalElements > 0 ? <>
                <p>이 페이지에는 오류가 없어요.</p>
                <button className="button" onClick={() => selectPage(0)}>첫 페이지</button>
              </> : q || category || difficulty ? <>
                <p>검색 조건에 맞는 오류가 없어요.</p>
                <button className="button" onClick={() => update({ q: '', category: '', difficulty: '' })}>검색 조건 초기화</button>
              </> : <p>이 도감에는 아직 등록된 오류가 없어요.</p>}
            </div>
          )}
        </>}
      </section>
    </>
  );
}
