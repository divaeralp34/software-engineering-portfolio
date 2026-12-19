import React from 'react';

/**
 * One question with its radio answers. Purely presentational: the selected
 * index comes in as a prop and choices go out through onSelect.
 * Once answered, the question locks and shows instant feedback.
 */
export default function QuestionCard({ number, question, selectedIndex, onSelect }) {
  const answered = selectedIndex !== null && selectedIndex !== undefined;
  const selected = answered ? question.answers[selectedIndex] : null;
  const correct = question.answers.find((a) => a.isCorrect);
  const headingId = `question-heading-${question.id}`;

  let status = '';
  if (answered) status = selected.isCorrect ? 'is-correct' : 'is-wrong';

  return (
    <section className={`card question ${status}`} aria-labelledby={headingId}>
      <p className="question-number">Question {number}</p>
      <h2 id={headingId}>{question.question}</h2>

      <div className="options" role="radiogroup" aria-labelledby={headingId}>
        {question.answers.map((ans, i) => {
          const checked = selectedIndex === i;
          let optionState = '';
          if (checked) optionState = ans.isCorrect ? 'correct' : 'wrong';
          return (
            <label
              key={i}
              className={`option ${checked ? 'selected' : ''} ${optionState}`}
            >
              <input
                type="radio"
                name={`question-${question.id}`}
                value={i}
                checked={checked}
                disabled={answered}
                onChange={() => onSelect(question.id, i)}
              />
              <span className="option-text">{ans.answer}</span>
            </label>
          );
        })}
      </div>

      {answered && (
        <p
          className={`feedback ${selected.isCorrect ? 'good' : 'bad'}`}
          role="status"
        >
          {selected.isCorrect
            ? 'Correct!'
            : `Not quite. The correct answer is ${correct.answer}.`}
        </p>
      )}
    </section>
  );
}
