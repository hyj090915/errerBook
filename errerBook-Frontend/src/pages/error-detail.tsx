import { useCallback, useId, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { catalog } from '../catalog';
import { LoadState } from '../components/catalog-controls';
import { difficulties, type ErrorDetail } from '../models';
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
  const { error, representativeCardId } = detail;
  const load = useCallback(async (signal: AbortSignal) => {
    if (representativeCardId === null) return null;
    return (await catalog).card(representativeCardId, signal);
  }, [representativeCardId]);
  const resource = useResource(load);
  const card = resource.status === 'ready' ? resource.data : null;
  const rawText = card?.rawText?.trim() ? card.rawText : null;
  const message = rawText ?? error.snapshot;
  const messageType = rawText && card ? card.rawType : error.snapshotType;
  const messageLabel = messageType === 'SYMPTOM' ? '오류 증상' : (rawText ? '오류 메시지 원문' : '오류 메시지 요약');

  return (
    <div className="detail-layout">
      <div className="detail-content">
        {message && <TextBlock key={messageLabel} label={messageLabel} text={message} />}

        <section className="detail-solution" aria-labelledby="solution-title">
          <h2 id="solution-title">대표 해결법</h2>
          {representativeCardId === null ? (
            <p className="detail-empty">아직 대표 해결법이 없어요.</p>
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
            <p className="detail-empty">대표 해결법을 찾을 수 없어요.</p>
          )}
        </section>
      </div>

      <aside className="detail-record" aria-label="도감 기록">
        <div className="detail-record-face">
          <p className="detail-record-book"><code>{detail.book.code}</code><span>{detail.book.name} 도감</span></p>
          <p className="detail-record-number">{error.code}</p>
          <dl>
            <div><dt>분류</dt><dd>{error.category.name} · {difficulties[error.difficulty].label}</dd></div>
            <div><dt>최초 발견</dt><dd>{error.firstFinder}</dd></div>
            <div><dt>해결 기록</dt><dd>{error.cardCount}장</dd></div>
            {card && <>
              <div><dt>대표 해결법 작성</dt><dd>{card.author.nickname}</dd></div>
              <div><dt>도움이 됐어요</dt><dd>{card.likeCount}</dd></div>
            </>}
          </dl>
        </div>
      </aside>
    </div>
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
