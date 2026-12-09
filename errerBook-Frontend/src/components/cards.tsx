import type { CSSProperties } from 'react';
import { Link } from 'react-router-dom';
import { difficulties, type Book, type ErrorEntry } from '../models';

const spines: Record<string, string> = {
  SPR: '#51836b', RCT: '#537d9e', DB: '#7768aa', JAVA: '#a26f57',
  GIT: '#ad6659', PY: '#597b9f', INF: '#5f78a0', NODE: '#627f58',
  DKR: '#6677a9', LNX: '#9a8053', C: '#657ba4', TS: '#4c77a2',
};

export function BookCard({ book }: { book: Book }) {
  const colors = { '--spine-color': spines[book.code] ?? '#707888' } as CSSProperties;

  return (
    <Link className="book-card" to={`/books/${book.id}`} style={colors}>
      <div className="book-volume">
        <span className="book-back" aria-hidden="true" />
        <span className="book-pages" aria-hidden="true" />
        <span className="book-page-top" aria-hidden="true" />
        <div className="book-cover">
          <span className="cover-mark" aria-hidden="true">
            {book.logoUrl && <img key={book.logoUrl} src={book.logoUrl} alt="" loading="lazy"
              onError={(event) => { event.currentTarget.hidden = true; }} />}
            <span className="cover-code">{book.code}</span>
          </span>
          <h3>{book.name}</h3>
          <span className="book-total">오류 {book.errorCount}개</span>
        </div>
      </div>
    </Link>
  );
}

function ErrorExcerpt({ entry }: { entry: ErrorEntry }) {
  const fixed = entry.fixedValue;
  const position = fixed && entry.snapshotType === 'RAW' ? entry.snapshot.indexOf(fixed) : -1;

  return (
    <div className="error-excerpt">
      {entry.snapshotType === 'SYMPTOM' && <span>증상</span>}
      <code title={entry.snapshot}>{fixed && position >= 0 ? <>
        {entry.snapshot.slice(0, position)}<mark>{fixed}</mark>{entry.snapshot.slice(position + fixed.length)}
      </> : entry.snapshot}</code>
    </div>
  );
}

export function ErrorCard({ entry, listSearch }: { entry: ErrorEntry; listSearch: string }) {
  const difficulty = difficulties[entry.difficulty];
  return (
    <Link className="error-card" to={`/errors/${entry.errorId}`} state={{ listSearch }}
      aria-labelledby={`error-title-${entry.errorId}`}>
      <code className="entry-number">{entry.code}</code>
      <div className="error-description">
        <h3 id={`error-title-${entry.errorId}`}>{entry.name}</h3>
        <ErrorExcerpt entry={entry} />
        {entry.rep?.causeSummary && <p className="cause" title={entry.rep.causeSummary}>{entry.rep.causeSummary}</p>}
        <p className="finder">최초 발견 {entry.firstFinder}</p>
      </div>
      <div className="error-classification">
        <span className="error-category"><i style={{ background: entry.category.colorHex }} aria-hidden="true" />{entry.category.name}</span>
        <span className="entry-difficulty">
          <span aria-hidden="true">{'★'.repeat(difficulty.stars)}{'☆'.repeat(4 - difficulty.stars)}</span> {difficulty.label}
        </span>
      </div>
      <div className="card-stats">
        <span>{entry.cardCount ? `정리 ${entry.cardCount}장` : '정리 없음'}</span>
        {entry.rep && <span>좋아요 {entry.rep.likeCount} · 조회 {entry.rep.viewCount}</span>}
      </div>
    </Link>
  );
}
