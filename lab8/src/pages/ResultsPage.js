import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import quizController from '../controller/QuizController';

/** NEW PAGE: score summary plus a question-by-question review. */
export default function ResultsPage({ controller = quizController }) {
  const navigate = useNavigate();

  if (controller.getAnsweredCount() === 0) {
    return (
      <div className="card hero">
        <h1>No results yet</h1>
        <p className="lead">Take the quiz first and your score will show up here.</p>
        <Link to="/quiz" className="btn btn-primary">Take the quiz</Link>
      </div>
    );
  }

  const handleRetake = () => {
    controller.reset();
    navigate('/quiz');
  };

  const pct = controller.getPercentage();

  return (
    <div>
      <h1>Your results</h1>

      <div className="card score-card">
        <div className="score-ring" style={{ '--pct': pct }} aria-hidden="true">
          <span>{pct}%</span>
        </div>
        <div className="score-details">
          <p className="score-line" data-testid="score">
            Total score: {controller.getScore()}/{controller.getTotal()}
          </p>
          <p className="grade" data-testid="grade">Grade {controller.getGrade()}</p>
          <p className="message">{controller.getFeedbackMessage()}</p>
        </div>
      </div>

      <h2 className="section-title">Review</h2>
      <ul className="review" aria-label="Answer review">
        {controller.getResults().map((r) => (
          <li
            key={r.id}
            className={`card review-item ${r.isCorrect ? 'is-correct' : 'is-wrong'}`}
          >
            <p className="review-question">{r.question}</p>
            <p>
              Your answer: <strong>{r.selectedAnswer ?? 'No answer'}</strong>
              {r.isCorrect ? ' ✓' : ` ✗ (correct: ${r.correctAnswer})`}
            </p>
          </li>
        ))}
      </ul>

      <div className="actions">
        <button className="btn btn-primary" onClick={handleRetake}>
          Retake quiz
        </button>
        <Link to="/" className="btn btn-ghost">Home</Link>
      </div>
    </div>
  );
}
