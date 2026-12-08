import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';

export function useCatalogParams<Sort extends string>(sorts: Record<Sort, string>, defaultSort: Sort) {
  const [params, setParams] = useSearchParams();
  const selectedSort = params.get('sort');
  const sort = selectedSort && Object.hasOwn(sorts, selectedSort) ? selectedSort as Sort : defaultSort;
  const pageParam = Number(params.get('page'));

  function update(values: Record<string, string>) {
    setParams((previous) => {
      const next = new URLSearchParams(previous);
      if (!Object.hasOwn(values, 'page')) next.delete('page');
      for (const [key, value] of Object.entries(values)) {
        if (value && !(key === 'sort' && value === defaultSort)) next.set(key, value);
        else next.delete(key);
      }
      return next;
    });
  }

  return {
    params,
    sort,
    q: params.get('q')?.trim() ?? '',
    page: Number.isSafeInteger(pageParam) && pageParam > 0 ? pageParam - 1 : 0,
    update,
    selectPage(next: number) {
      update({ page: next === 0 ? '' : String(next + 1) });
      window.scrollTo({ top: 0 });
    },
  };
}

export function SearchForm({ value, placeholder, label, multiline, onSearch }: {
  value: string;
  placeholder: string;
  label: string;
  multiline?: boolean;
  onSearch: (query: string) => void;
}) {
  const [search, setSearch] = useState({ value, draft: value });
  if (search.value !== value) setSearch({ value, draft: value });
  const field = {
    'aria-label': label,
    value: search.value === value ? search.draft : value,
    placeholder,
    onChange: (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
      setSearch({ value, draft: event.target.value }),
  };

  return (
    <form className="search-form" role="search" onSubmit={(event) => {
      event.preventDefault();
      onSearch(field.value.trim());
    }}>
      <span className="search-icon" aria-hidden="true" />
      {multiline ? <textarea rows={1} {...field} onKeyDown={(event) => {
        if (event.key === 'Enter' && !event.shiftKey && !event.nativeEvent.isComposing) {
          event.preventDefault();
          event.currentTarget.form?.requestSubmit();
        }
      }} /> : <input type="search" {...field} />}
      <button className="button button-primary" type="submit">검색</button>
    </form>
  );
}

export function SortSelect<Sort extends string>({ value, options, disabled, onChange }: {
  value: Sort;
  options: Record<Sort, string>;
  disabled?: boolean;
  onChange: (sort: Sort) => void;
}) {
  return (
    <label className="sort-select">
      <span className="sr-only">정렬</span>
      <select value={value} onChange={(event) => onChange(event.target.value as Sort)} disabled={disabled}>
        {Object.entries(options).map(([key, label]) => <option key={key} value={key}>{label as string}</option>)}
      </select>
    </label>
  );
}

export function Pagination({ page, count, onChange }: {
  page: number;
  count: number;
  onChange: (page: number) => void;
}) {
  if (count < 2) return null;

  return (
    <nav className="pagination" aria-label="페이지 이동">
      <button className="button" disabled={page <= 0} onClick={() => onChange(page - 1)}>이전</button>
      <span aria-current="page">{page + 1} / {count}</span>
      <button className="button" disabled={page >= count - 1} onClick={() => onChange(page + 1)}>다음</button>
    </nav>
  );
}

export function LoadState({ failed = false, retry }: { failed?: boolean; retry: () => void }) {
  if (!failed) return <p className="notice" role="status">불러오는 중이에요.</p>;
  return (
    <div className="notice" role="alert">
      <p>데이터를 불러오지 못했어요.</p>
      <button className="button" onClick={retry}>다시 시도</button>
    </div>
  );
}
