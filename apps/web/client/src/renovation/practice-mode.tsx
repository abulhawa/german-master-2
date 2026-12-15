import { lazy, Suspense } from 'react';
import { FoundationButton } from '../foundation/controls';

import type { JourneyStorage } from './storage';

export const WORD_ORDER_STORAGE_KEY = 'german-master-v2:word-order';

const WordOrderPractice = lazy(() => import('./word-order-practice'));
type Locale = 'en' | 'de';

export function PracticeModeButton({ locale, wordOrder, onToggle, disabled }: {
  locale: Locale; wordOrder: boolean; onToggle: () => void; disabled?: boolean;
}) {
  const label = wordOrder ? (locale === 'de' ? 'Gemischte Übungen' : 'Mixed practice')
    : (locale === 'de' ? 'Wortstellung' : 'Word order');
  return <FoundationButton className="gm-secondary" disabled={disabled} onClick={onToggle}>{label}</FoundationButton>;
}

export function WordOrderMode({ locale, owner = 'device', storage, preferredLevel }: {
  locale: Locale; owner?: string; storage?: JourneyStorage; preferredLevel?: 'B1' | 'B2';
}) {
  return <Suspense fallback={<p role="status">{locale === 'de' ? 'Aufgaben werden geladen…' : 'Loading questions…'}</p>}>
    <WordOrderPractice key={owner} locale={locale} storage={storage} preferredLevel={preferredLevel} storageKey={storage ? WORD_ORDER_STORAGE_KEY : WORD_ORDER_STORAGE_KEY + ':device'}/>
  </Suspense>;
}
