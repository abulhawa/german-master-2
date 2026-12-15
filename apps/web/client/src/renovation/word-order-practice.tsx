import { useId, useRef, useState } from 'react';
import { z } from 'zod';
import { EvaluationSchema, OfflineRubricSchema, SessionSchema, type Answer } from '@german-master/contracts';
import { grade } from '@german-master/learning-engine';
import { answerText } from '../foundation/api';
import { FoundationButton, PracticeCard } from '../foundation/controls';
import { ExerciseInput } from '../foundation/exercise-input';
import { PracticeFeedback } from '../foundation/practice-feedback';
import { PracticePrompt } from './practice-prompt';
import { readyAnswer, type JourneyStorage } from './storage';
import b1Pilot from '../../../../../content/candidates/word-order-pilot/packs/b1-word-order-pilot.json';
import b2Pilot from '../../../../../content/candidates/word-order-pilot/packs/b2-word-order-pilot.json';
import b1First from '../../../../../content/candidates/word-order-expansion/packs/b1-word-order-expansion-1.json';
import b1Second from '../../../../../content/candidates/word-order-expansion/packs/b1-word-order-expansion-2.json';
import b1Third from '../../../../../content/candidates/word-order-expansion/packs/b1-word-order-expansion-3.json';
import b2First from '../../../../../content/candidates/word-order-expansion/packs/b2-word-order-expansion-1.json';
import b2Second from '../../../../../content/candidates/word-order-expansion/packs/b2-word-order-expansion-2.json';
import b2Third from '../../../../../content/candidates/word-order-expansion/packs/b2-word-order-expansion-3.json';

const PackSchema = z.object({
  session: SessionSchema,
  rubrics: z.array(OfflineRubricSchema),
});

function loadPacks(inputs: unknown[]) {
  return inputs.flatMap(input => {
    const { session, rubrics } = PackSchema.parse(input);
    const byRevision = new Map(rubrics.map(r => [`${r.exerciseId}@${r.exerciseRevision}`, r]));
    return session.questions.map((question, index) => {
      const exercise = question.exercise;
      const rubric = byRevision.get(`${exercise.id}@${exercise.revision}`);
      if (exercise.type !== 'word_order' || !rubric) throw Error('Invalid word-order pack');
      return { session, index, exercise, rubric };
    });
  });
}

export const wordOrderBank = {
  B1: loadPacks([b1Pilot, b1First, b1Second, b1Third]),
  B2: loadPacks([b2Pilot, b2First, b2Second, b2Third]),
};

const Level = z.enum(['B1', 'B2']);
const Draft = z.object({ type: z.literal('word_order'), tokenIds: z.array(z.string()) });
const Round = z.object({
  index: z.number().int().nonnegative().default(0),
  exerciseId: z.string().uuid().optional(),
  revision: z.number().int().optional(),
  draft: Draft.nullable().default(null),
  assisted: z.boolean().default(false),
  feedback: EvaluationSchema.nullable().default(null),
});
const Saved = z.object({ level: Level.default('B1'), B1: Round.default(Round.parse({})), B2: Round.default(Round.parse({})) });
const copy = {
  en: { level: 'Level', done: 'You’ve reached the end of this set', review: 'Review from the start',
    saved: 'Saved on this device', storage: 'Could not save practice. Try again.',
    hint: 'Hint', check: 'Check answer', skip: 'Skip', next: 'Continue', correct: 'Correct',
    incorrect: 'Not quite', yourAnswer: 'Your answer', accepted: 'Accepted answer' },
  de: { level: 'Niveau', done: 'Du hast alle Aufgaben dieser Auswahl gesehen', review: 'Von vorn wiederholen',
    saved: 'Auf diesem Gerät gespeichert', storage: 'Übung konnte nicht gespeichert werden. Versuche es erneut.',
    hint: 'Hinweis', check: 'Antwort prüfen', skip: 'Überspringen', next: 'Weiter', correct: 'Richtig',
    incorrect: 'Nicht ganz', yourAnswer: 'Deine Antwort', accepted: 'Akzeptierte Antwort' },
} as const;

export default function WordOrderPractice({ locale, storage = window.localStorage, storageKey, preferredLevel = 'B1' }: {
  locale: 'en' | 'de'; storage?: JourneyStorage; storageKey: string; preferredLevel?: 'B1' | 'B2';
}) {
  const [state, setState] = useState(() => {
    try {
      const stored = storage.getItem(storageKey);
      return Saved.parse(stored ? JSON.parse(stored) : { level: preferredLevel });
    } catch { return Saved.parse({ level: preferredLevel }); }
  });
  const [failed, setFailed] = useState(false);
  const c = copy[locale];
  const level = state.level;
  const round = state[level];
  const current = wordOrderBank[level][round.index];
  const heading = useRef<HTMLHeadingElement>(null);
  const feedbackRegion = useRef<HTMLDivElement>(null);
  const selectId = useId();
  // A new rubric revision can be practised independently of any old answer.
  const active = round.exerciseId === current?.exercise.id && round.revision === current?.exercise.revision
    ? round : Round.parse({ index: round.index });
  function commit(next: typeof state) {
    try {
      storage.setItem(storageKey, JSON.stringify(next));
      setState(next);
      setFailed(false);
      return true;
    } catch {
      setFailed(true);
      return false;
    }
  }
  function advance(index: number) {
    if (commit({ ...state, [level]: Round.parse({ index }) })) requestAnimationFrame(() => heading.current?.focus());
  }
  function save(changes: Partial<typeof round>) {
    return commit({ ...state, [level]: { ...active, exerciseId: current.exercise.id, revision: current.exercise.revision, ...changes } });
  }
  function check() {
    const answer = readyAnswer(current.exercise, active.draft);
    if (!answer || active.feedback) return;
    if (save({ feedback: grade(current.exercise, current.rubric, answer, active.assisted ? ['hint'] : []) })) {
      requestAnimationFrame(() => feedbackRegion.current?.focus());
    }
  }
  function draft(answer: Answer | null) {
    if (answer === null) return save({ draft: null });
    const parsed = Draft.safeParse(answer);
    return parsed.success && save({ draft: parsed.data });
  }

  return <PracticeCard>
    <label className="gm-field" htmlFor={selectId}>{c.level}
      <select id={selectId} value={level} onChange={event => commit({ ...state, level: Level.parse(event.target.value) })}>
        <option>B1</option><option>B2</option>
      </select>
    </label>
    <p className="gm-meta">{c.saved}</p>
    {failed && <p role="alert">{c.storage}</p>}
    {current ? <>
      <PracticePrompt heading={heading} exercise={current.exercise} locale={locale}/>
      {active.feedback && active.draft ? <PracticeFeedback
        regionRef={feedbackRegion} correct={active.feedback.outcome === 'correct'}
        outcome={active.feedback.outcome === 'correct' ? c.correct : c.incorrect}
        answer={answerText(active.draft, current.session, current.index)}
        accepted={answerText(active.feedback.outcome === 'correct' ? active.draft : active.feedback.acceptedAnswer, current.session, current.index)}
        answerLabel={c.yourAnswer} acceptedLabel={c.accepted} explanation={active.feedback.explanation[locale]}
        nextLabel={c.next} onNext={() => advance(round.index + 1)}
      /> : <>
        <ExerciseInput key={current.exercise.id} exercise={current.exercise} locale={locale}
          initialAnswer={active.draft} onAnswer={() => {}} onDraft={draft}/>
        {active.assisted ? <p>{current.exercise.hint[locale]}</p> :
          <FoundationButton className="gm-secondary" onClick={() => save({ assisted: true })}>{c.hint}</FoundationButton>}
        <FoundationButton disabled={!readyAnswer(current.exercise, active.draft)} onClick={check}>{c.check}</FoundationButton>
        <FoundationButton className="gm-secondary" onClick={() => advance(round.index + 1)}>{c.skip}</FoundationButton>
      </>}
    </> : <>
      <h1 ref={heading} tabIndex={-1}>{c.done}</h1>
      <FoundationButton onClick={() => advance(0)}>{c.review}</FoundationButton>
    </>}
  </PracticeCard>;
}
