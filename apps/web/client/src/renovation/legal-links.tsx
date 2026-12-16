import { shellCopy } from './shell-locales';
import './legal-links.css';

type Locale = 'en' | 'de';

export function PrivacyPolicyLink({locale, settings = false}: {locale: Locale; settings?: boolean}) {
  return <a className={settings ? 'gm-button gm-settings-row gm-secondary' : undefined} href="/privacy" target="_blank" rel="noopener noreferrer">{shellCopy[locale].privacyPolicy}</a>;
}

export function LegalLinks({locale}: {locale: Locale}) {
  const c = shellCopy[locale];
  return <footer className="gm-legal-links" aria-label={c.legal}>
    <PrivacyPolicyLink locale={locale}/>
    <a href="/delete-account" target="_blank" rel="noopener noreferrer">{c.accountDeletion}</a>
  </footer>;
}
