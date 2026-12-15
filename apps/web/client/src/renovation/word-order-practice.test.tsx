import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, it } from 'vitest';
import { grade } from '@german-master/learning-engine';
import WordOrderPractice, { wordOrderBank } from './word-order-practice';

afterEach(() => {
  cleanup();
  localStorage.clear();
});

it('loads 300 distinct questions at each level and grades every authored order', () => {
  const identities = new Set<string>();
  for (const questions of Object.values(wordOrderBank)) {
    expect(questions).toHaveLength(300);
    for (const { exercise, rubric } of questions) {
      identities.add(exercise.id);
      for (const answer of rubric.acceptedAnswers) {
        expect(grade(exercise, rubric, answer, []).outcome).toBe('correct');
      }
    }
  }
  expect(identities.size).toBe(600);
});

it('restores draft and feedback by level, with storage isolated from another learner', () => {
  const props = { locale: 'en', storageKey: 'learner-one' } as const;
  const { exercise, rubric } = wordOrderBank.B1[0];
  const answer = rubric.acceptedAnswers[0];
  if (answer.type !== 'word_order') throw Error('Expected word-order answer');
  const tokens = answer.tokenIds.map(id => exercise.tokens.find(token => token.id === id)!.text);
  const selectToken = (token: string) => fireEvent.click(screen.getByRole('button', { name: token, exact: true }));
  render(<WordOrderPractice {...props}/>);
  selectToken(tokens[0]);
  fireEvent.change(screen.getByRole('combobox', { name: 'Level' }), { target: { value: 'B2' } });
  expect(screen.getByRole('combobox', { name: 'Level' })).toHaveValue('B2');
  cleanup();
  render(<WordOrderPractice {...props}/>);
  expect(screen.getByRole('combobox', { name: 'Level' })).toHaveValue('B2');
  fireEvent.change(screen.getByRole('combobox', { name: 'Level' }), { target: { value: 'B1' } });
  expect(screen.getByRole('button', { name: new RegExp(tokens[0] + ', 1\\.') })).toBeInTheDocument();
  tokens.slice(1).forEach(selectToken);
  fireEvent.click(screen.getByRole('button', { name: 'Check answer' }));
  expect(screen.getByRole('status')).toHaveTextContent('Correct');
  cleanup();
  render(<WordOrderPractice {...props}/>);
  expect(screen.getByRole('status')).toHaveTextContent('Correct');
  cleanup();
  render(<WordOrderPractice locale="en" storageKey="learner-two"/>);
  expect(screen.queryByText('Correct')).toBeNull();
  expect(screen.getByRole('button', { name: 'Check answer' })).toBeDisabled();
});
