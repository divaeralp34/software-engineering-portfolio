import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import App from './App';
import quizController from './controller/QuizController';
import questions from './model/basic_questions.json';

const renderAt = (path = '/') =>
  render(
    <MemoryRouter initialEntries={[path]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <App />
    </MemoryRouter>
  );

// Answer question `id` with the correct (or a deliberately wrong) option.
const answer = (id, { correct = true } = {}) => {
  const q = questions.find((x) => x.id === id);
  const pick = q.answers.find((a) => a.isCorrect === correct);
  return userEvent.click(screen.getByRole('radio', { name: pick.answer }));
};

beforeEach(() => quizController.reset());

describe('quiz page (original tests, updated)', () => {
  test('renders My Questions', () => {
    renderAt('/quiz');
    expect(screen.getByText(/My Questions/i)).toBeInTheDocument();
  });

  test('renders Capital question', () => {
    renderAt('/quiz');
    expect(screen.getByText(/What is the capital of Connecticut?/i)).toBeInTheDocument();
  });

  test('selects the Hartford radio button', async () => {
    renderAt('/quiz');
    const hartford = screen.getByRole('radio', { name: 'Hartford' });
    await userEvent.click(hartford);
    expect(hartford).toBeChecked();
  });

  test('What type of number is 101?', async () => {
    renderAt('/quiz');
    const prime = screen.getByRole('radio', { name: 'prime' });
    await userEvent.click(prime);
    expect(prime).toBeChecked();
  });

  test('shows "Correct!" feedback (replaces the old alert) when 4 is clicked', async () => {
    const alertMock = jest.spyOn(window, 'alert').mockImplementation(() => {});
    renderAt('/quiz');
    await userEvent.click(screen.getByRole('radio', { name: '4' }));
    expect(screen.getByText('Correct!')).toBeInTheDocument();
    expect(alertMock).not.toHaveBeenCalled(); // no more blocking alerts
    alertMock.mockRestore();
  });
});

describe('quiz behaviour', () => {
  test('wrong answer shows the correct answer', async () => {
    renderAt('/quiz');
    await userEvent.click(screen.getByRole('radio', { name: 'Stamford' }));
    expect(screen.getByText(/Not quite. The correct answer is Hartford/)).toBeInTheDocument();
  });

  test('an answered question is locked', async () => {
    renderAt('/quiz');
    await userEvent.click(screen.getByRole('radio', { name: 'Stamford' }));
    expect(screen.getByRole('radio', { name: 'Hartford' })).toBeDisabled();
    expect(screen.getByRole('radio', { name: 'Stamford' })).toBeChecked();
  });

  test('Done is disabled until every question is answered', async () => {
    renderAt('/quiz');
    const done = screen.getByRole('button', { name: 'Done' });
    expect(done).toBeDisabled();
    for (const q of questions.slice(0, -1)) await answer(q.id);
    expect(done).toBeDisabled();
    await answer(questions[questions.length - 1].id);
    expect(done).toBeEnabled();
  });

  test('progress bar tracks answered questions', async () => {
    renderAt('/quiz');
    const bar = screen.getByRole('progressbar');
    expect(bar).toHaveAttribute('aria-valuenow', '0');
    await answer(1);
    await answer(2);
    expect(bar).toHaveAttribute('aria-valuenow', '2');
    expect(screen.getByTestId('progress-label')).toHaveTextContent(`2 of ${questions.length} answered`);
  });
});

describe('functional flows across pages', () => {
  test('home -> quiz -> results with a perfect score', async () => {
    renderAt('/');
    await userEvent.click(screen.getByRole('link', { name: 'Start quiz' }));
    expect(screen.getByText(/My Questions/i)).toBeInTheDocument();

    for (const q of questions) await answer(q.id);
    await userEvent.click(screen.getByRole('button', { name: 'Done' }));

    expect(screen.getByRole('heading', { name: 'Your results' })).toBeInTheDocument();
    expect(screen.getByTestId('score')).toHaveTextContent(`Total score: ${questions.length}/${questions.length}`);
    expect(screen.getByTestId('grade')).toHaveTextContent('Grade A');
  });

  test('results reflect a mix of right and wrong answers', async () => {
    renderAt('/quiz');
    await answer(1, { correct: true });
    await answer(2, { correct: false });
    await answer(3, { correct: true });
    await answer(4, { correct: false });
    await answer(5, { correct: true });
    await userEvent.click(screen.getByRole('button', { name: 'Done' }));

    expect(screen.getByTestId('score')).toHaveTextContent('Total score: 3/5');
    expect(screen.getByTestId('grade')).toHaveTextContent('Grade D');

    const review = within(screen.getByRole('list', { name: 'Answer review' })).getAllByRole('listitem');
    expect(review).toHaveLength(questions.length);
    expect(review[1]).toHaveTextContent('correct: 4');
  });

  test('results page without a finished quiz points the user to the quiz', () => {
    renderAt('/results');
    expect(screen.getByText('No results yet')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Take the quiz' })).toBeInTheDocument();
  });

  test('Retake resets the score and returns to a fresh quiz', async () => {
    renderAt('/quiz');
    for (const q of questions) await answer(q.id);
    await userEvent.click(screen.getByRole('button', { name: 'Done' }));
    await userEvent.click(screen.getByRole('button', { name: 'Retake quiz' }));

    expect(screen.getByText(/My Questions/i)).toBeInTheDocument();
    expect(screen.getByRole('progressbar')).toHaveAttribute('aria-valuenow', '0');
    expect(screen.getByRole('radio', { name: 'Hartford' })).toBeEnabled();
    expect(quizController.getScore()).toBe(0);
  });

  test('navigation bar links reach every page', async () => {
    renderAt('/');
    await userEvent.click(screen.getByRole('link', { name: 'Quiz' }));
    expect(screen.getByText(/My Questions/i)).toBeInTheDocument();
    await userEvent.click(screen.getByRole('link', { name: 'Results' }));
    expect(screen.getByText('No results yet')).toBeInTheDocument();
    await userEvent.click(screen.getByRole('link', { name: 'Home' }));
    expect(screen.getByRole('heading', { name: 'Test your knowledge' })).toBeInTheDocument();
  });

  test('unknown routes show a not-found page', () => {
    renderAt('/nope');
    expect(screen.getByText('Page not found')).toBeInTheDocument();
  });
});
