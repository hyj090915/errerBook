import { StrictMode, useEffect } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Link, Route, Routes, useLocation } from 'react-router-dom';
import { demoMode } from './catalog';
import { BookErrors } from './pages/book-errors';
import { Bookshelf } from './pages/bookshelf';
import './style.css';

function App() {
  const { pathname } = useLocation();

  useEffect(() => {
    window.scrollTo({ top: 0 });
  }, [pathname]);

  return (
    <>
      <a href="#main" className="skip-link">본문으로 이동</a>
      <header className="site-header">
        <div className="header-inner">
          <Link to="/" className="wordmark" aria-label="에러 도감 책장">
            <span className="brand-icon" aria-hidden="true">{'{ }'}</span>에러 도감
          </Link>
          {demoMode && <span className="sample-label">샘플 데이터</span>}
        </div>
      </header>
      <Routes>
        <Route path="/" element={<Bookshelf />} />
        <Route path="/books/:bookId" element={<BookErrors />} />
        <Route path="*" element={
          <main id="main" className="page-container">
            <div className="notice">
              <h1>페이지를 찾을 수 없어요.</h1>
              <Link className="button" to="/">도감 책장으로</Link>
            </div>
          </main>
        } />
      </Routes>
    </>
  );
}

createRoot(document.getElementById('root')!).render(
  <StrictMode><BrowserRouter><App /></BrowserRouter></StrictMode>,
);
