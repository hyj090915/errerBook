import { useCallback, useId, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { catalog } from '../catalog';
import { LoadState } from '../components/catalog-controls';
import { difficulties, type CardSummary, type ErrorDetail } from '../models';
import { useResource } from '../use-resource';

export function ErrorDetailPage() {
  const { errorId } = useParams();
  const id = Number(errorId);

  if (!/^\d+$/.test(errorId ?? '') || !Number.isSafeInteger(id) || id < 1) {
    return <MissingError />;
  }

  return <ErrorContents key={id} id={id} />;
}

function MissingError() {
  return (
    <main id="main" className="page-container">
      <div className="notice">
        <h1>오류를 찾을 수 없어요.</h1>
        <Link className="button" to="/">도감 책장으로</Link>
      </div>
    </main>
  );
}

function ErrorContents({ id }: { id: number }) {
  const { state } = useLocation();
  const load = useCallback(async (signal: AbortSignal) => (await catalog).error(id, signal), [id]);
  const resource = useResource(load);
  if (resource.status === 'ready' && !resource.data) return <MissingError />;

  const detail = resource.status === 'ready' ? resource.data : null;
  const listSearch = typeof state?.listSearch === 'string' && state.listSearch.startsWith('?') ? state.listSearch : '';

  return (
    <main id="main" className="page-container detail-page">
      <nav className="breadcrumb" aria-label="현재 위치">
        <Link to="/">도감 책장</Link>
        {detail && <>
          <span aria-hidden="true">/</span>
          <Link to={{ pathname: `/books/${detail.book.id}`, search: listSearch }}>{detail.book.name} 도감</Link>
          <span aria-hidden="true">/</span>
          <span aria-current="page">{detail.error.code}</span>
        </>}
      </nav>
      {resource.status !== 'ready' && <LoadState failed={resource.status === 'failed'} retry={resource.retry} />}
      {detail && <>
        <header className="detail-heading">
          <h1>{detail.error.name}</h1>
          {detail.error.fixedValue && detail.error.fixedValue !== detail.error.name && (
            <code className="detail-exception">{detail.error.fixedValue}</code>
          )}
        </header>
        <DetailBody detail={detail} />
      </>}
    </main>
  );
}

function DetailBody({ detail }: { detail: ErrorDetail }) {
  const { error, representativeCardId, cards } = detail;
  const { search } = useLocation();
  const requestedId = new URLSearchParams(search).get('card');
  const requestedCard = cards.find(({ cardId }) => String(cardId) === requestedId);
  const selected = requestedCard
    ?? cards.find(({ cardId }) => cardId === representativeCardId)
    ?? cards.find(({ folded }) => !folded)
    ?? cards[0];
  const selectedId = selected?.cardId;
  const isRepresentative = selectedId !== undefined && selectedId === representativeCardId;
  const load = useCallback(async (signal: AbortSignal) => {
    if (selectedId === undefined) return null;
    return (await catalog).card(selectedId, signal);
  }, [selectedId]);
  const resource = useResource(load);
  const card = resource.status === 'ready' ? resource.data : null;
  const rawText = card?.rawText?.trim() ? card.rawText : null;
  const message = rawText ?? error.snapshot;
  const messageType = rawText && card ? card.rawType : error.snapshotType;
  const messageLabel = messageType === 'SYMPTOM' ? '오류 증상' : (rawText ? '오류 메시지 원문' : '오류 메시지 요약');

  return (
    <>
      {requestedId !== null && !requestedCard && (
        <p className="solution-selection-note" role="status">선택한 카드를 이 오류에서 찾을 수 없어요.</p>
      )}
      <div className="detail-layout">
        <div className="detail-rail">
          {cards.length > 1 && (
            <CardPicker cards={cards} selectedId={selectedId} representativeCardId={representativeCardId} />
          )}
          <aside className="detail-record" aria-label="도감 기록">
            <div className="detail-record-face">
              <p className="detail-record-book"><code>{detail.book.code}</code><span>{detail.book.name} 도감</span></p>
              <p className="detail-record-number">{error.code}</p>
              <dl>
                <div><dt>분류</dt><dd>{error.category.name} · {difficulties[error.difficulty].label}</dd></div>
                <div><dt>최초 발견</dt><dd>{error.firstFinder}</dd></div>
                <div><dt>해결 기록</dt><dd>{error.cardCount}장</dd></div>
                {card && <>
                  <div><dt>카드 작성자</dt><dd>{card.author.nickname}</dd></div>
                  <div><dt>도움이 됐어요</dt><dd>{card.likeCount}</dd></div>
                </>}
              </dl>
            </div>
          </aside>
        </div>
        <div className="detail-content">
          {message && <TextBlock key={`${selectedId}-${messageLabel}`} label={messageLabel} text={message} />}

          <section className="detail-solution" aria-labelledby="solution-title" aria-busy={selected && resource.status === 'loading' ? true : undefined}>
            <h2 id="solution-title">{isRepresentative ? '대표 해결법' : '해결법'}</h2>
            {selectedId === undefined ? (
              <p className="detail-empty">아직 등록된 해결법이 없어요.</p>
            ) : resource.status !== 'ready' ? (
              <LoadState failed={resource.status === 'failed'} retry={resource.retry} />
            ) : card ? (
              <>
                {card.title !== error.name && <h3 className="solution-title">{card.title}</h3>}
                <div className="solution-body">
                  {card.cause?.trim() && <><h3>발생 원인</h3><p>{card.cause}</p></>}
                  {card.solution?.trim() ? (
                    <><h3>해결 방법</h3><p>{card.solution}</p></>
                  ) : <p className="detail-empty">해결 방법이 기록되지 않았어요.</p>}
                  {card.code?.trim() && <TextBlock label="코드" filename={card.codeFile} text={card.code} />}
                </div>
              </>
            ) : (
              <p className="detail-empty" role="status">이 해결법을 찾을 수 없어요.</p>
            )}
          </section>
        </div>
      </div>
    </>
  );
}

function CardPicker({ cards, selectedId, representativeCardId }: {
  cards: CardSummary[];
  selectedId?: number;
  representativeCardId: number | null;
}) {
  const { search, state } = useLocation();
  const isFolded = (card: CardSummary) => card.folded && card.cardId !== representativeCardId;
  const foldedCards = cards.filter(isFolded);

  const cardLink = (card: CardSummary) => {
    const params = new URLSearchParams(search);
    params.set('card', String(card.cardId));
    const isSelected = card.cardId === selectedId;
    const summary = card.solutionSummary || card.causeSummary;

    return (
      <li key={card.cardId}>
        <Link to={{ search: `?${params}` }} state={state} replace={isSelected}
          className="solution-option" aria-current={isSelected ? 'true' : undefined}>
          <span className="solution-option-name">
            <strong>{card.title}</strong>
            {isSelected && <span className="solution-selection-check" aria-hidden="true">✓</span>}
          </span>
          <span className="solution-option-meta">
            {card.cardId === representativeCardId && <span className="solution-representative">대표</span>}
            {card.author.nickname} · 도움 {card.likeCount}
          </span>
          {summary && <span className="solution-option-summary">{summary}</span>}
        </Link>
      </li>
    );
  };

  return (
    <nav className="solution-picker" aria-labelledby="solution-picker-title">
      <h2 id="solution-picker-title">해결법 카드</h2>
      <div className="solution-options">
        <ul>{cards.filter((card) => !isFolded(card)).map(cardLink)}</ul>
        {foldedCards.length > 0 && (
          <details open={foldedCards.some(({ cardId }) => cardId === selectedId) || undefined}>
            <summary>평가 낮은 카드 {foldedCards.length}장</summary>
            <ul>{foldedCards.map(cardLink)}</ul>
          </details>
        )}
      </div>
    </nav>
  );
}

function TextBlock({ label, text, filename }: { label: string; text: string; filename?: string | null }) {
  const id = useId();
  const [copyState, setCopyState] = useState<'copied' | 'failed'>();

  async function copy() {
    try {
      await navigator.clipboard.writeText(text);
      setCopyState('copied');
    } catch {
      setCopyState('failed');
    }
  }

  return (
    <div className="detail-text">
      <div className="detail-text-toolbar">
        <span id={id}>{label}</span>
        {filename && <code>{filename}</code>}
        <button type="button" className="button" aria-label={`${label} 복사`} onClick={copy}>
          {copyState === 'copied' ? '복사됨' : '복사'}
        </button>
      </div>
      <pre aria-labelledby={id} tabIndex={0}><code>{text}</code></pre>
      <span className={copyState === 'failed' ? 'detail-copy-error' : 'sr-only'} role="status">
        {copyState === 'copied' && `${label}를 복사했어요.`}
        {copyState === 'failed' && '복사할 수 없어요. 텍스트를 선택해 복사해 주세요.'}
      </span>
    </div>
  );
}
