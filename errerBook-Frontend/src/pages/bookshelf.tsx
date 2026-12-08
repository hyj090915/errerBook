import { useCallback } from 'react';
import { catalog } from '../catalog';
import { BookCard } from '../components/cards';
import { LoadState, Pagination, SearchForm, SortSelect, useCatalogParams } from '../components/catalog-controls';
import { bookSorts } from '../models';
import { useResource } from '../use-resource';

const pageSize = 12;

export function Bookshelf() {
  const { q, sort, page, update, selectPage } = useCatalogParams(bookSorts, 'errors');
  const load = useCallback(async (signal: AbortSignal) =>
    (await catalog).books({ q, sort, page, size: pageSize }, signal), [q, sort, page]);
  const books = useResource(load);

  return (
    <main id="main" className="page-container">
      <section className="shelf-heading" aria-labelledby="shelf-title">
        <h1 id="shelf-title">도감 책장</h1>
        <SearchForm label="도감 이름 검색" value={q} placeholder="도감 이름 검색 · 예: Spring, React"
            onSearch={(query) => update({ q: query })} />
      </section>

      <section className="shelf-section" aria-labelledby="collection-title">
        <div className="section-toolbar">
          <div className="flex flex-wrap items-baseline gap-x-3 gap-y-1">
            <h2 id="collection-title">{q ? '도감 검색 결과' : '전체 도감'}</h2>
            {books.status === 'ready' && <span role="status">{books.data.totalElements}권</span>}
          </div>
          <SortSelect options={bookSorts} value={sort} onChange={(value) => update({ sort: value })} />
        </div>

        {books.status !== 'ready' && <LoadState failed={books.status === 'failed'} retry={books.retry} />}
        {books.status === 'ready' && (books.data.content.length ? <>
          <div className="shelf-deck"><div className="book-grid">
            {books.data.content.map((book) => <BookCard key={book.id} book={book} />)}
          </div></div>
          <Pagination page={page} count={books.data.totalPages} onChange={selectPage} />
        </> : (
          <div className="notice">
            {books.data.totalElements > 0 ? <>
              <p>이 페이지에는 도감이 없어요.</p>
              <button className="button" onClick={() => selectPage(0)}>첫 페이지</button>
            </> : q ? <>
              <p>‘{q}’에 해당하는 도감이 없어요.</p>
              <div className="flex flex-wrap justify-center gap-2">
                <button className="button" onClick={() => update({ q: '기타' })}>기타 도감 검색</button>
                <button className="button" onClick={() => update({ q: '' })}>전체 도감 보기</button>
              </div>
            </> : <p>아직 등록된 도감이 없어요.</p>}
          </div>
        ))}
      </section>
    </main>
  );
}
