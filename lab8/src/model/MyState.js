/**
 * MyState - the quiz MODEL.
 *
 * Holds the raw state of one quiz attempt: which answer the player picked for
 * each question and whether that answer was correct. It contains NO scoring
 * policy (percentages, grades, messages) - that lives in the controller.
 *
 * Answers are stored per question id, so answering the same question twice
 * overwrites the earlier answer instead of inflating the score (a bug in the
 * original component-level counter).
 */
class MyState {
  constructor() {
    this.answers = {};
  }

  /** Record (or overwrite) the answer for a question. */
  recordAnswer(questionId, answerIndex, isCorrect) {
    this.answers[questionId] = {
      answerIndex,
      isCorrect: isCorrect === true,
    };
  }

  /** The stored answer for a question, or null if it is unanswered. */
  getAnswer(questionId) {
    return this.answers[questionId] || null;
  }

  hasAnswered(questionId) {
    return this.getAnswer(questionId) !== null;
  }

  /** Number of correctly answered questions. */
  getScore() {
    return Object.values(this.answers).filter((a) => a.isCorrect).length;
  }

  /** Number of questions answered so far (right or wrong). */
  getCount() {
    return Object.keys(this.answers).length;
  }

  /** Clear everything - start a fresh attempt. */
  reset() {
    this.answers = {};
  }

  // Backwards-compatible names from the original model / component.
  zeroScore() {
    this.reset();
  }

  get my_score() {
    return this.getScore();
  }

  get my_count() {
    return this.getCount();
  }
}

export default MyState;
