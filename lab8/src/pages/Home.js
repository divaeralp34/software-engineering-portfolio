import React from 'react';
import { Link } from 'react-router-dom';
import quizController from '../controller/QuizController';

export default function Home({ controller = quizController }) {
  return (
    <div className="hero card">
      <p className="eyebrow">Software Engineering - Lab 8</p>
      <h1>Test your knowledge</h1>
      <p className="lead">
        {controller.getTotal()} quick questions, instant feedback, and a score
        breakdown when you finish.
      </p>
      <Link to="/quiz" className="btn btn-primary">
        Start quiz
      </Link>
    </div>
  );
}
