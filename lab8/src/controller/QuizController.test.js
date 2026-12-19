import { QuizController } from './QuizController';
import MyState from '../model/MyState';

// A small fixed question set so the tests do not depend on the real JSON.
const QUESTIONS = [
  { id: 1, question: 'Q1', answers: [{ answer: 'a', isCorrect: true }, { answer: 'b', isCorrect: false }] },
  { id: 2, question: 'Q2', answers: [{ answer: 'c', isCorrect: false }, { answer: 'd', isCorrect: true }] },
  { id: 3, question: 'Q3', answers: [{ answer: 'e', isCorrect: true }, { answer: 'f', isCorrect: false }] },
  { id: 4, question: 'Q4', answers: [{ answer: 'g', isCorrect: false }, { answer: 'h', isCorrect: true }] },
];

describe('QuizController (scoring logic)', () => {
  let controller;
  beforeEach(() => { controller = new QuizController(QUESTIONS, new MyState()); });

  describe('selectAnswer', () => {
    test('returns true and scores for a correct answer', () => {
      expect(controller.selectAnswer(1, 0)).toBe(true);
      expect(controller.getScore()).toBe(1);
    });

    test('returns false and does not score for a wrong answer', () => {
      expect(controller.selectAnswer(1, 1)).toBe(false);
      expect(controller.getScore()).toBe(0);
      expect(controller.getAnsweredCount()).toBe(1);
    });

    test('re-answering a question never inflates the score', () => {
      controller.selectAnswer(1, 0);
      controller.selectAnswer(1, 0);
      expect(controller.getScore()).toBe(1);
      expect(controller.getAnsweredCount()).toBe(1);
    });

    test('changing to a wrong answer removes the point', () => {
      controller.selectAnswer(1, 0);
      controller.selectAnswer(1, 1);
      expect(controller.getScore()).toBe(0);
    });

    test('throws on an unknown question id', () => {
      expect(() => controller.selectAnswer(99, 0)).toThrow('Unknown question id');
    });

    test('throws on an out-of-range answer index', () => {
      expect(() => controller.selectAnswer(1, 5)).toThrow(RangeError);
    });
  });

  describe('getSelectedIndex', () => {
    test('null before answering, the index afterwards', () => {
      expect(controller.getSelectedIndex(2)).toBeNull();
      controller.selectAnswer(2, 1);
      expect(controller.getSelectedIndex(2)).toBe(1);
    });
  });

  describe('completion', () => {
    test('is incomplete until every question is answered', () => {
      expect(controller.isComplete()).toBe(false);
      [1, 2, 3].forEach((id) => controller.selectAnswer(id, 0));
      expect(controller.isComplete()).toBe(false);
      controller.selectAnswer(4, 0);
      expect(controller.isComplete()).toBe(true);
    });

    test('an empty question set is never complete', () => {
      expect(new QuizController([], new MyState()).isComplete()).toBe(false);
    });
  });

  describe('percentage and grade', () => {
    const answerAll = (picks) => picks.forEach((idx, i) => controller.selectAnswer(i + 1, idx));

    test('100% / A when everything is right', () => {
      answerAll([0, 1, 0, 1]);
      expect(controller.getPercentage()).toBe(100);
      expect(controller.getGrade()).toBe('A');
    });

    test('75% / C with three of four right', () => {
      answerAll([0, 1, 0, 0]);
      expect(controller.getPercentage()).toBe(75);
      expect(controller.getGrade()).toBe('C');
    });

    test('50% / F with two of four right', () => {
      answerAll([0, 1, 1, 0]);
      expect(controller.getPercentage()).toBe(50);
      expect(controller.getGrade()).toBe('F');
    });

    test('unanswered questions count against the score', () => {
      controller.selectAnswer(1, 0);
      expect(controller.getPercentage()).toBe(25);
    });

    test('0% with an empty question set (no divide-by-zero)', () => {
      expect(new QuizController([], new MyState()).getPercentage()).toBe(0);
    });

    test.each([
      [90, 'A'], [89, 'B'], [80, 'B'], [79, 'C'], [70, 'C'], [69, 'D'], [60, 'D'], [59, 'F'], [0, 'F'],
    ])('grade boundary: %i%% -> %s', (pct, grade) => {
      const spy = jest.spyOn(controller, 'getPercentage').mockReturnValue(pct);
      expect(controller.getGrade()).toBe(grade);
      spy.mockRestore();
    });

    test('feedback message changes with the score', () => {
      const msgs = [100, 85, 65, 20].map((pct) => {
        const spy = jest.spyOn(controller, 'getPercentage').mockReturnValue(pct);
        const m = controller.getFeedbackMessage();
        spy.mockRestore();
        return m;
      });
      expect(new Set(msgs).size).toBe(4);
    });
  });

  describe('getResults', () => {
    test('builds a review row per question', () => {
      controller.selectAnswer(1, 0); // correct
      controller.selectAnswer(2, 0); // wrong
      const results = controller.getResults();
      expect(results).toHaveLength(4);
      expect(results[0]).toEqual({
        id: 1, question: 'Q1', answered: true,
        selectedAnswer: 'a', correctAnswer: 'a', isCorrect: true,
      });
      expect(results[1]).toMatchObject({ selectedAnswer: 'c', correctAnswer: 'd', isCorrect: false });
      expect(results[2]).toMatchObject({ answered: false, selectedAnswer: null, isCorrect: false });
    });
  });

  describe('reset', () => {
    test('clears every answer', () => {
      controller.selectAnswer(1, 0);
      controller.reset();
      expect(controller.getScore()).toBe(0);
      expect(controller.getAnsweredCount()).toBe(0);
      expect(controller.getSelectedIndex(1)).toBeNull();
    });
  });

  test('getTotal and getQuestions reflect the question set', () => {
    expect(controller.getTotal()).toBe(4);
    expect(controller.getQuestions()).toBe(QUESTIONS);
  });
});
