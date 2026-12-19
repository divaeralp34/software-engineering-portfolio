import MyState from './MyState';

describe('MyState (model)', () => {
  let state;
  beforeEach(() => { state = new MyState(); });

  test('starts empty', () => {
    expect(state.getScore()).toBe(0);
    expect(state.getCount()).toBe(0);
    expect(state.getAnswer(1)).toBeNull();
    expect(state.hasAnswered(1)).toBe(false);
  });

  test('records a correct answer', () => {
    state.recordAnswer(1, 2, true);
    expect(state.getScore()).toBe(1);
    expect(state.getCount()).toBe(1);
    expect(state.getAnswer(1)).toEqual({ answerIndex: 2, isCorrect: true });
    expect(state.hasAnswered(1)).toBe(true);
  });

  test('records an incorrect answer without raising the score', () => {
    state.recordAnswer(1, 0, false);
    expect(state.getScore()).toBe(0);
    expect(state.getCount()).toBe(1);
  });

  test('answering the same question twice overwrites (no score inflation)', () => {
    state.recordAnswer(1, 2, true);
    state.recordAnswer(1, 2, true);
    state.recordAnswer(1, 2, true);
    expect(state.getScore()).toBe(1);
    expect(state.getCount()).toBe(1);
  });

  test('changing an answer from correct to wrong lowers the score', () => {
    state.recordAnswer(1, 2, true);
    state.recordAnswer(1, 0, false);
    expect(state.getScore()).toBe(0);
  });

  test('only a strict boolean true counts as correct', () => {
    state.recordAnswer(1, 0, 'true');
    state.recordAnswer(2, 0, 1);
    expect(state.getScore()).toBe(0);
  });

  test('tracks several questions independently', () => {
    state.recordAnswer(1, 2, true);
    state.recordAnswer(2, 1, false);
    state.recordAnswer(3, 0, true);
    expect(state.getScore()).toBe(2);
    expect(state.getCount()).toBe(3);
  });

  test('reset clears all answers', () => {
    state.recordAnswer(1, 2, true);
    state.reset();
    expect(state.getScore()).toBe(0);
    expect(state.getCount()).toBe(0);
  });

  test('zeroScore (original API) now works and clears state', () => {
    state.recordAnswer(1, 2, true);
    expect(() => state.zeroScore()).not.toThrow();
    expect(state.getScore()).toBe(0);
  });

  test('legacy my_score / my_count getters mirror the new methods', () => {
    state.recordAnswer(1, 2, true);
    state.recordAnswer(2, 1, false);
    expect(state.my_score).toBe(1);
    expect(state.my_count).toBe(2);
  });
});
