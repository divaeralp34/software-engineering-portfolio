import './App.css';
import { Routes, Route, Link } from 'react-router-dom';
import NavBar from './components/NavBar';
import ScrollToTop from './components/ScrollToTop';
import Home from './pages/Home';
import QuizPage from './pages/QuizPage';
import ResultsPage from './pages/ResultsPage';

function NotFound() {
  return (
    <div className="card hero">
      <h1>Page not found</h1>
      <Link to="/" className="btn btn-primary">Back home</Link>
    </div>
  );
}

// The Router itself is provided by index.js (BrowserRouter) or by tests (MemoryRouter).
function App() {
  return (
    <div className="App">
      <ScrollToTop />
      <NavBar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/quiz" element={<QuizPage />} />
          <Route path="/results" element={<ResultsPage />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
