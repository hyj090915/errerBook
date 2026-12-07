import type { CSSProperties } from 'react';
import { Link } from 'react-router-dom';
import { difficulties, type Book, type ErrorEntry } from '../models';

const palettes = [
  ['#d2e6ae', '#293b17', '#729a4b'],
  ['#c8def8', '#22395a', '#6185c5'],
  ['#ede0fb', '#47255a', '#936ab3'],
  ['#f6cfaa', '#583313', '#bb6d37'],
  ['#f6cbcb', '#5c252b', '#c17276'],
  ['#f4e5a2', '#493d1e', '#bb9451'],
  ['#d7e7df', '#25403b', '#6c978b'],
];

export function BookCard({ book }: { book: Book }) {
  const paletteIndex = Array.from(book.code).reduce((sum, char) => sum + char.charCodeAt(0), 0) % palettes.length;
  const [paper, ink, accent] = palettes[paletteIndex];
  const colors = { '--cover': paper, '--cover-ink': ink, '--cover-accent': accent } as CSSProperties;

  return (
    <Link className="book-card" to={`/books/${book.id}`} style={colors}>
      <div className="book-cover" aria-hidden="true">
        <span className="cover-code">{book.code}</span>
        <span className="cover-art">
          {book.logoUrl ? <img src={book.logoUrl} alt="" loading="lazy"
            onError={(event) => { event.currentTarget.hidden = true; }} /> : null}
          <span className="cover-symbol">{'{ }'}</span>
        </span>
      </div>
      <div className="book-caption">
        <h3>{book.name} 도감</h3>
        <span>오류 {book.errorCount}개</span>
      </div>
    </Link>
  );
}

function Terminal({ entry }: { entry: ErrorEntry }) {
  const fixed = entry.fixedValue;
  const position = fixed && entry.snapshotType === 'RAW' ? entry.snapshot.indexOf(fixed) : -1;

  return (
    <div className="terminal">
      <div className="terminal-bar" aria-hidden="true"><i /><i /><i /></div>
      {entry.snapshotType === 'SYMPTOM' && <span className="terminal-label">증상</span>}
      <code>{fixed && position >= 0 ? <>
        {entry.snapshot.slice(0, position)}<mark>{fixed}</mark>{entry.snapshot.slice(position + fixed.length)}
      </> : entry.snapshot}</code>
    </div>
  );
}

export function ErrorCard({ entry }: { entry: ErrorEntry }) {
  const difficulty = difficulties[entry.difficulty];
  const colors = {
    '--category-color': entry.category.colorHex,
    '--category-tint': entry.category.tintHex,
  } as CSSProperties;

  return (
    <article className="error-card" style={colors}>
      <div className="error-card-meta">
        <span className="entry-number">{entry.code}</span>
        <span className="entry-difficulty" aria-label={`난이도 ${difficulty.label}`}>
          <span aria-hidden="true">{'★'.repeat(difficulty.stars)}{'☆'.repeat(4 - difficulty.stars)}</span>
        </span>
      </div>
      <h2>{entry.name}</h2>
      <div className="category-pill"><span />{entry.category.name}</div>
      <Terminal entry={entry} />
      <p className="finder">최초 발견 <strong>{entry.firstFinder}</strong></p>
      <p className="cause"><strong>{entry.rep ? '원인 요약' : '아직 정리가 없어요'}</strong>{entry.rep?.causeSummary}</p>
      <footer className="card-stats">
        <span>카드 {entry.cardCount}</span>
        {entry.rep && <><span>좋아요 {entry.rep.likeCount}</span><span>조회 {entry.rep.viewCount}</span></>}
      </footer>
    </article>
  );
}
