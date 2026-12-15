import type { Ref } from 'react';
import type { Exercise } from '@german-master/contracts';

export function PracticePrompt({ exercise, locale, heading }: {
  exercise: Exercise; locale: 'en' | 'de'; heading?: Ref<HTMLHeadingElement>;
}) {
  const instruction = exercise.instruction[locale];
  const repeatedBank = exercise.type === 'word_order' &&
    exercise.prompt === exercise.tokens.map(token => token.text).join(' / ');
  const compact = exercise.type === 'choice' || exercise.type === 'gap_choice' && exercise.slots.length === 1;
  return <>
    {!compact && !repeatedBank && exercise.type !== 'short_answer' && instruction !== exercise.prompt && <p>{instruction}</p>}
    <h1 ref={heading} tabIndex={-1} lang={repeatedBank ? locale : 'de'}>{repeatedBank ? instruction : exercise.prompt}</h1>
  </>;
}
