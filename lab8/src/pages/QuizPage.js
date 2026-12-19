import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import quizController from '../controller/QuizController';
import QuestionCard from '../components/QuestionCard';
import ProgressBar from '../components/ProgressBar';

export default function QuizPage({ controller = quizController }) {
  const navigate = useNavigate();
  const [, setTick] = useState(0); // re-render after the controller changes
  const questions = controller.getQuestions();

  const handleSelect = (questionId, answerIndex) => {
    controller.selectAnswer(questionId, answerIndex);
    setTick((t) => t + 1);
  };

  const handleDone = () => navigate('/results');

  return (
    <div>
      <h1>My Questions</h1>
      <ProgressBar value={controller.getAnsweredCount()} max={controller.getTotal()} />

      {questions.map((q, i) => (
        <QuestionCard
          key={q.id}
          number={i + 1}
          question={q}
          selectedIndex={controller.getSelectedIndex(q.id)}
          onSelect={handleSelect}
        />
      ))}

      <div className="actions">
        <button
          className="btn btn-primary"
          onClick={handleDone}
          disabled={!controller.isComplete()}
        >
          Done
        </button>
        {!controller.isComplete() && (
          <span className="hint">Answer every question to finish.</span>
        )}
      </div>
    </div>
  );
}
