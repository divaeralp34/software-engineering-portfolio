import MyState from '../model/MyState';
import defaultQuestions from '../model/basic_questions.json';

/**
 * QuizController - all quiz / scoring LOGIC lives here.
 *
 * React components never touch the score directly; they call the controller
 * and render what it returns. That keeps the components thin and makes the
 * scoring rules unit-testable without rendering anything.
 */
export class QuizController {
  constructor(questions = defaultQuestions, state = new MyState()) {
    this.questions = questions;
    this.state = state;
  }

  getQuestions() {
    return this.questions;
  }

  getTotal() {
    return this.questions.length;
  }

  /**
   * Record the player's choice for a question.
   * @returns {boolean} whether the chosen answer was correct
   */
  selectAnswer(questionId, answerIndex) {
    const question = this.questions.find((q) => q.id === questionId);
    if (!question) {
      throw new Error(`Unknown question id: ${questionId}`);
    }
    const answer = question.answers[answerIndex];
    if (!answer) {
      throw new RangeError(
        `Question ${questionId} has no answer at index ${answerIndex}`
      );
    }
    const isCorrect = answer.isCorrect === true;
    this.state.recordAnswer(questionId, answerIndex, isCorrect);
    return isCorrect;
  }

  /** Index of the answer picked for a question, or null if unanswered. */
  getSelectedIndex(questionId) {
    const answer = this.state.getAnswer(questionId);
    return answer ? answer.answerIndex : null;
  }

  getScore() {
    return this.state.getScore();
  }

  getAnsweredCount() {
    return this.state.getCount();
  }

  /** True once every question has an answer. */
  isComplete() {
    return this.getTotal() > 0 && this.getAnsweredCount() === this.getTotal();
  }

  /** Score as a whole-number percentage of ALL questions (skips count as wrong). */
  getPercentage() {
    const total = this.getTotal();
    return total === 0 ? 0 : Math.round((this.getScore() / total) * 100);
  }

  getGrade() {
    const pct = this.getPercentage();
    if (pct >= 90) return 'A';
    if (pct >= 80) return 'B';
    if (pct >= 70) return 'C';
    if (pct >= 60) return 'D';
    return 'F';
  }

  getFeedbackMessage() {
    const pct = this.getPercentage();
    if (pct === 100) return 'Perfect score - flawless!';
    if (pct >= 80) return 'Great job - you really know your stuff.';
    if (pct >= 60) return 'Good effort - a little review and you will ace it.';
    return 'Keep practising - you will get there!';
  }

  /** One review row per question, used by the results page. */
  getResults() {
    return this.questions.map((q) => {
      const index = this.getSelectedIndex(q.id);
      const answered = index !== null;
      const correct = q.answers.find((a) => a.isCorrect);
      return {
        id: q.id,
        question: q.question,
        answered,
        selectedAnswer: answered ? q.answers[index].answer : null,
        correctAnswer: correct ? correct.answer : null,
        isCorrect: answered && q.answers[index].isCorrect === true,
      };
    });
  }

  reset() {
    this.state.reset();
  }
}

// One shared controller for the running app (the app's single source of truth).
const quizController = new QuizController();
export default quizController;
