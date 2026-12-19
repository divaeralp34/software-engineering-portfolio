import questions from './basic_questions.json';

describe('basic_questions.json (model data)', () => {
  test('contains at least one question', () => {
    expect(Array.isArray(questions)).toBe(true);
    expect(questions.length).toBeGreaterThan(0);
  });

  test('question ids are unique', () => {
    const ids = questions.map((q) => q.id);
    expect(new Set(ids).size).toBe(ids.length);
  });

  test.each(questions.map((q) => [q.id, q]))(
    'question %i is well formed with exactly one correct answer',
    (_id, q) => {
      expect(typeof q.question).toBe('string');
      expect(q.question.length).toBeGreaterThan(0);
      expect(q.answers.length).toBeGreaterThanOrEqual(2);
      q.answers.forEach((a) => {
        expect(typeof a.answer).toBe('string');
        expect(typeof a.isCorrect).toBe('boolean');
      });
      expect(q.answers.filter((a) => a.isCorrect)).toHaveLength(1);
    }
  );
});
