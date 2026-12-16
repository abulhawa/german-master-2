# German Master 2.0 current checkpoint

## Web legal navigation and theme — 16 December 2026

Add public Home legal links, Settings privacy links and sign-in legal links, with English/German labels. Match both static legal documents to the GM2 generated theme tokens, app icon and stored appearance preference. The direct URLs and policy text remain unchanged and require no JavaScript. Production deployment remains owner-authorized and manual. CI and production verification are separate gates.

## Refined app icon ready for the next update — 16 December 2026

The blue-and-white ü now has square umlaut dots and a taller right stem. The
same mark supplies the Android launcher, Play listing asset and web icons.
The current Play submission and live listing were left as submitted.

`npm run check`, `npm test` (694 passed) and the learner-product build passed.
Android debug assembly, lint and unit tests passed (231 passed, one opt-in
screenshot test skipped). The icon was inspected at 32 px. Device launcher
appearance remains unverified. For the next authorized release, check the
launcher on-device and publish the matching Play listing and web assets.

## Android 0.2.09 submitted to Play Production review — 16 December 2026

The owner completed the trader declaration and sent the Production change for
review. Play's [Publishing overview](https://play.google.com/console/u/1/developers/6040910460130597068/app/4973994228174159248/publishing)
lists version 30 (0.2.09) under Changes in review, with a full rollout queued and
quick checks still running. Managed publishing is off, so approval can trigger
automatic publication. Version 29 remains the last published release at this
checkpoint. The in-place upgrade test of version 30 is still pending.

## Android 0.2.09 queued for submission — 16 December 2026

Saved the version 30 Production rollout in Publishing overview. Google Play
reports one unsubmitted change and an incomplete app-level trader status
declaration. The developer account is classified as a trader, but the owner
must confirm whether it applies to German Master at app level. No declaration
was saved and no review was submitted. Managed publishing is off and the
in-place upgrade check remains outstanding.

## Android 0.2.09 accepted as a Play Production draft — 16 December 2026

Play Console validated the signed 0.2.09 AAB, version code 30, and saved it
with German release notes in [Production draft release 3](https://play.google.com/console/u/1/developers/6040910460130597068/app/4973994228174159248/tracks/4697412911303751048/releases/3/prepare).
Production review and rollout have not been submitted. The approved upload
certificate was verified on the signed bundle before upload.

Play generated a signed universal APK for the draft, which can be used without
rolling out to a tester track. The Edge download remains unfinished and its
internal downloads page is unavailable to browser automation. Next, complete
that download in Edge, verify the downloaded APK against the known Play app
signing certificate, then replace version 29 in place on the OnePlus 5 and run
the bounded checks before submitting the release.

## Android 0.2.09 checks green, awaiting owner signing — 16 December 2026

The [full Android release workflow](https://github.com/abulhawa/german-master-2/actions/runs/49727013153)
passed on `b192bfc9`. Preview APK packaging was isolated from lint after the
combined CI step failed. Local full checks also passed: 231 native tests,
one optional owner screenshot capture skipped, no failures, plus debug and
preview assembly and debug, release and preview lint.

The unsigned production-configured AAB is at
`apps/android/app/build/outputs/bundle/release/app-release.aab` with SHA-256
`395b7534491dc1942a564c4df0d4a0a3cc2e6473d1f4eccef9fbfa1f209e6146`.
The Android sources are identical between artifact revision `c8200980` and
the CI-only change `b192bfc9`. The updated preview reopened preserved Practice
feedback on the OnePlus 5. The same phone still has Play-installed version 29
with the app signing certificate.

The next action is for the owner to sign the version 30 AAB with the verified
upload key. Then upload it as a Play draft and, if Play provides a signed APK
before rollout, verify its signing certificate and install it over version 29
without clearing data. If a signed draft APK is unavailable, confirm the
test distribution scope before using the existing internal track. Production
publication remains conditional on that test. No signed bundle, upload, or
release was present at handoff. Web deployment remains off.

## Android 0.2.09 release validation — 16 December 2026

Moved the Android candidate to version code 30 following the Play listing's
existing version code 29. Aligned the eight failing suites with the accepted
continuous Practice and Settings behavior while preserving draft, feedback,
receipt and navigation assertions. The HTTP tests now verify the completed
batch's server receipt before inspecting the next allocated batch. The targeted
run passed 51 of 53 tests on the first revision. The remaining two failures
were corrected and the full affected Practice Access suite passed on rerun.
The earlier full Android CI reproduced the same 25 failures against the old
revision.

Installed the production version 29 from Play on the OnePlus 5 and verified
its Play app-signing certificate. This is the baseline for the pending in-place
test. The separate preview remains installed. The release bundle still requires
owner signing and Play-signed in-place verification. Vercel automatic deployment
remains disabled.

## Android publication preflight — 16 December 2026

The owner authorized Play publication only after green CI and Android tests.
The candidate at `fb0737ba` did not meet that condition. Local debug assembly
and lint passed. The full native unit run completed 232 tests with 25 failures
and one skip. Two failures are in the authoritative HTTP candidate suite and
23 are native UI, navigation or screenshot assertions. The [full Android CI
run](https://github.com/abulhawa/german-master-2/actions/runs/49671066962)
was started for the exact candidate. Web checks, web accessibility and
repository-safety CI passed for that revision.

Play Console lists version code 29 (0.2.08) as active, and the candidate still
declares 29. The saved upload keystore certificate matches Play's upload
certificate. Play signs installed copies with a distinct app signing key. The
connected phone has only the isolated preview, so the required in-place upgrade
test of the actual app is pending. No bundle was signed or uploaded and no
release was published.

Next, reproduce and triage the failing Android suites on the same candidate.
After the failing tests are resolved, use an unused version code above 29,
complete owner signing and verify the Play-signed in-place upgrade before
production publication.

## Web Practice parity for the word-order handoff — 15 December 2026

Web Practice offers Word order from both the signed-out and signed-in paths,
using the same eight source packs as the 600-question Android preview bank.
The 300 B1 and 300 B2 questions include the latest wording and accepted-order
revisions. Switching modes leaves the mixed round, MCQ selection and feedback
intact. Word order can be practised offline, preserves each level's position
and answer locally, and scopes signed-in storage to the current account and its
existing local cleanup. The focused question presentation suppresses duplicated
instructions and shows the submitted order after correct feedback. Signed-out
mixed Practice has an explicit Save practice action. Close still returns Home
with the draft preserved.

The new bank is available via Word order. Its attempts stay on the device.
The Android preview's one-in-five rotation is a parity gap for a future shared
content release. Server-managed mixed batches and account sync still use the
current published catalog. To close the mixed-rotation gap before claiming full
parity, prepare and verify an immutable shared catalog release and its selection
policy before separate activation approval. The older 32-question preview pack
and standalone correction are outside the 600-question Web bank.

Local validation exercised all 600 questions and their accepted orders, tested
switching without claiming or replacing mixed drafts, and verified the guest
mode at 360 px and 1366 px, including an offline reload. The web deployment
switch remains off. Play and the real signed Android upgrade test remain held.

## B1/B2 Android replacement candidate — 15 December 2026

The owner approved B1/B2-only Android Practice. The picker offers B1 and B2
together or separately. A saved A1/A2 Practice level falls back to the combined
pool. Multiple-choice and gap-choice questions remain available at both levels.
Wortschatz and B2 Prüfung retain their vocabulary filters and flashcards.

The standard Android launcher now opens the legacy tabs and the keyboard-free
Practice card. Release bundles the reviewed offline question bank and the
approved vocabulary seed. The new word-order candidate packs remain in the
separate preview; the release bank has dedicated word order at B1 only.
Practice history stays local, and account-owned history from a legacy install is
excluded from the new local views. The vocabulary seed only runs for an empty
word table. Room has no destructive fallback and supported migrations no longer
delete stored rows. The preserved legacy and current version 17 schemas match.

For the in-place test, select a device with the legacy package installed. In
Android Studio build a signed release APK from this revision with the public
release Auth configuration and the certificate matching that installed APK.
Compare version codes and use a candidate code at least as high as the test
install. For any future Play submission, confirm the live maximum separately.
Install with replacement and without uninstalling or clearing data. Open
Wortschatz and B2 Prüfung and reveal a flashcard in each, check the Practice
picker and answer an MCQ at each level, then close and reopen to verify draft,
feedback and history. Open Account and verify a fresh email account in an
approved environment when that test resumes.

Verification passed for the optimized unsigned release APK, release lint,
30 focused tests and preview assembly. The release manifest retains
`com.germanverbmaster.android` with version code 29. The APK contains 1,360
B1 and 1,392 B2 multiple-choice questions, plus gap-choice questions, and
excludes preview candidate packs. The release guard used a synthetic public
Auth value for local verification. On the OnePlus 5, an in-place update of
the isolated preview opened Wortschatz, preserved existing Practice feedback,
and showed B1 and B2 only in the Practice picker.

The connected device currently contains the isolated preview package only.
Owner signing and the true in-place device test remain pending. Play is held.

The GitHub main integration is source-only. Both Vercel configurations disable
automatic deployment from main. A future web release requires separate owner
authorization and a deliberate deployment or re-enablement.

## German review of the B1/B2 word-order expansion — 15 December 2026

Reviewed the 540 generated questions through their 48 sentence patterns,
phrase combinations and accepted orders. The new preview revision improves
B1 wording and adds 34 acceptable word orders in three B2 families. The
600-question bank now has 139 questions with alternative answers. The
original 540 rubrics remain available for saved preview questions.

The OnePlus 5 completed fresh signup, rejected sign-in before confirmation,
and showed the signed-in identity after confirmation through a temporary
local Auth fixture. The owner deferred further signup work. Live email
delivery and the rest of the on-device account lifecycle remain deferred.

## B1/B2 word-order expansion to 600 — 15 December 2026

The [expansion generator](content/candidates/word-order-expansion/README.md)
adds 540 candidates from 48 curated sentence patterns, filling the mapped
target of 300 B1 and 300 B2 questions with the 60-item pilot. Each of the 24
families has 25 distinct sentences. The corpus has 105 rubrics with alternate
answers and 107 additional accepted orders. The earlier 32 B2 candidates
remain in the preview alongside this mapped corpus.

Select **Word order** in the Practice picker for consecutive reordering
questions. An explicit B1 or B2 level restricts the pool. Normal mixed
practice retains the one-in-five cadence. Candidate releases are separate
from published content, and saved questions retain their release and revision.

The grading suite checked all 600 questions, including accepted alternatives,
incorrect opening orders and missing chips. The preview build and lint
passed. The APK contains both 300-question candidate sets. On the OnePlus 5,
the Word order filter worked at both levels and an expansion question at
each level graded correctly. The next step is editorial review in batches
before production activation. Android Play remains held.

## B1/B2 word-order pilot — 15 December 2026

The [family map](content/candidates/word-order-pilot/README.md) defines 12
families per level, targeting 25 exercises in each family. The pilot adds
60 original items, 30 per level across all 24 families. Sixteen questions
accept more than one order, with 18 additional accepted sequences.

The legacy Android preview includes both pilot packs in Practice with
All word types and an explicit B1 or B2 level. The existing five-question
cadence continues. The B2 rotation retains the earlier 32-question pack,
and saved rounds retain their original release. The grading check exercised
every pilot rubric and the Compose simulation traversed 122 cases, including
all 60 pilot questions and deliberately wrong arrangements. Preview build
and lint passed. Both 30-question packs matched the source files in the
installed APK. The first B1 pilot question graded correctly on the OnePlus 5.

Next, review the pilot before expanding by batches of 100 toward 300 per
level. Production activation and Android Play remain separate.

## B2 word-order expansion — 15 December 2026

The legacy Android preview includes 32 new B2 word-order questions in a
local candidate pack. They cover passive constructions, relative clauses,
reported speech, unreal conditions, inversion and paired connectors. Six
rubrics accept an alternate order. The existing general B2 library has
2,844 questions, predominantly choice and gap-choice.

In Practice, select B2 with All word types to enter the rotation. The
preview introduces a word-order question first, then one every fifth
question, advancing through the candidate pack. The preview keeps existing
question drafts and uses a separate content release ID for the new items.
This completes the B2 expansion deferred below for the preview. Production
content activation and Android Play remain separate.

On the OnePlus 5, dragged the first B2 answer into order and confirmed
that it graded correctly. The second word-order exercise appeared after
four other B2 questions. The Compose simulation traversed all 32 new
exercises and 30 existing questions. The APK contains the full pack.

## Fresh-account acceptance scope — 15 December 2026

The owner removed migration of legacy learner progress from replacement
acceptance. Use a new learner account for acceptance.

The legacy Android Account tab opens the existing GM2 email forms when
Auth is configured. It offers registration and password recovery only
with the project that owns the existing email callbacks. Practice history
stays local in this preview.

The local Auth fixture created a fresh account and exercised the Android
SDK's signup and sign-in calls. It verified that the provider rejected
sign-in before simulated confirmation and with the wrong password, then
returned the expected identity after confirmation and cleared the session
on sign-out. The email form tests passed for password confirmation and
the reset request. The OnePlus 5 opened the offline Account tab after the
preview update. The BMAX preview lacks live Auth configuration, so real
email delivery and sign-in on the phone remain to be verified with an
approved test environment. Android Play remains on hold.

## Word-order correction in the legacy Android preview — 15 December 2026

The preview uses a local revision 2 for the `weil … arbeite` exercise. It
accepts both “weil ich heute im Büro arbeite” and “weil ich im Büro heute
arbeite”. The published revision and in-flight drafts retain their original
rubric. The Practice screen hides a prompt when it only repeats the chip
bank, keeps real prompt context, and shows the submitted order after a
correct result. The revised content is a preview candidate.

The 30-question simulation passed using the alternate order for the revised
exercise. A separate regression test checked both valid orders, verb placement
and the unchanged revision 1 rubric. The updated APK included the candidate
and reopened the existing Practice feedback on the OnePlus 5.

Deferred backlog: expand the reviewed word-order pool beyond the 11 B1
subordinate clauses. Add B2 coverage and other sentence structures in a
separate content review. No corpus expansion or production activation is
part of this change.

## 30-question keyboard-free simulation — 15 December 2026

The Android Compose simulator passed 30 questions from the bundled general
pool: all 11 word-order items, 10 multiple-choice items and nine gap-choice
items, including a two-gap question. For word order, the test tapped a
deliberately wrong sequence, verified rejection, dragged a chip into
position and verified the corrected answer. Multiple choice checked both
wrong and corrected options. The simulator covers the shared controls and
offline grader. Earlier OnePlus drag evidence used the separate debug
fixture.

Word order currently covers B1 subordinate clauses only. The prompt repeats
the scrambled words already displayed as chips. One rubric accepts
“weil ich heute im Büro arbeite” but omits the plausible alternate
“weil ich im Büro heute arbeite”. Review equivalent orders with the
shared content contract before expanding the pool. The 30-question
simulation and seven related input and grading tests passed. No preview
application behavior or published questions changed in this audit.

## Approved compact Practice layout — 15 December 2026

The legacy Android preview shows the selected filters and a History button
in place of the score cards. A1/A2 are visibly unavailable in the picker.
History retains its result filters and counts and shows accuracy. Help
opens Hint or the existing Grammar reference. Hints appear beside the
question, and longer choice screens show a More choices control. Feedback
uses the completed, highlighted sentence where supplied and keeps the
original question when needed for context. Check answer and Continue remain
above the legacy tabs.

On the OnePlus 5, verified recovery of existing feedback after installing
the update, History accuracy and incorrect filtering, B1 selection, the
A1/A2 availability labels, Hint, and returning from Grammar. At 200% font
scale, tapping More choices exposed the last option with Check answer still
visible. Restored the device's original font scale. Preview assembly, lint,
and nine focused tests passed.

Review the installed preview. The reviewed B1/B2 question mix, Account
verification and A1/A2 content remain as described below. Android Play
remains on hold.

## Legacy Practice choices fit on screen — 15 December 2026

The Android handoff preview omits redundant directions on multiple-choice
and single-gap questions. Single gaps also omit the repeated slot heading.
Choice rows retain a 48 dp minimum touch target. Reordering and multi-gap
questions retain their instructions. On the OnePlus 5 the long question
about resolving a conflict showed all four choices, Hint and Check answer
without a swipe. Submitting the correct option updated the counter and
showed the completed sentence and explanation. In the debug fixture on the
same phone, dragging reordered placed tokens and the completed sentence
serialized as a word-order answer. Assembly, preview lint and seven
focused input and grading tests passed.

The handoff branch is the GitHub sync target for this work. Next, sample more
long prompts and larger system text sizes. Keep the existing preview
limitations and Play hold.

## Legacy Practice action placement — 15 December 2026

The OnePlus learner simulation found that Check answer and Continue usually
required a separate scroll. In the legacy Android preview, both now sit
above the tabs. Grammar and Skip share one compact row. The question and
feedback can still scroll, and the footer stays in place. The normal GM2
learner shell keeps its existing action layout.

Installed the updated preview over the earlier preview without clearing its
data. On the OnePlus 5, a selected answer survived the Grammar reference
and the replacement install. Check answer and Continue both worked without
a swipe. Continue showed a new question and retained the updated counter.
On a longer question, scrolling exposed a fourth choice and Hint while
Check answer retained identical bounds. Preview assembly and lint passed.

Next, review whether the learner can tell when more choices are below the
fold and consolidate the preview's mixed-language labels. Variety remains
limited by the reviewed pool. The general bundle contains 11 word-order
questions, all B1, and no matching questions. The Account and A1/A2
limitations below still apply. Android Play remains on hold.

## BMAX offline legacy Android preview — 15 December 2026

The handoff now builds and runs as the separate `learnerPreview` package.
Wortschatz, B2 Prüfung, Practice and Account use the legacy navigation.
The original Practice filters and history remain in place. The Practice card
uses the reviewed GM2 keyboard-free question sets. Local answers use the
saved attempt ID when written to history so reopening feedback cannot add
the same answer twice. The preview loads approved legacy vocabulary from the
repository and no longer constructs a dummy loopback Supabase client.

On the USB-connected OnePlus 5 (Android 15), verified a populated vocabulary
flashcard and its reveal, a B2 flashcard reveal, Account opening offline,
keyboard-free answer submission, feedback surviving tab navigation and an
in-place preview update, one history entry and counter increment after
reopening feedback, and Continue opening a new question. Only the preview
package was installed. `assembleLearnerPreview`, `lintLearnerPreview` and 21
focused debug unit tests passed. The tests cover choice, gaps, matching,
word-order drag and the affected legacy content/data helpers. Matching has
fixture coverage only and is absent from the bundled general question pool.

This is an offline device-review build. Legacy account sign-in and sync are
unverified. The BMAX build has no auth configuration and the preview history
stays local. The reviewed replacement question pool covers B1/B2, so the
preserved A1/A2 Practice filters report no questions. Existing vocabulary
databases are kept. Next, review the installed preview and verify Account
with approved test auth configuration. Full Practice parity also needs a
reviewed A1/A2 source mapped to keyboard-free interactions.
Android Play remains on hold.

## Legacy Android preview handoff — 15 December 2026

Preserve the legacy Android layout, tabs, buttons, navigation and existing
non-typing activities, including flashcards. Preserve B2 and Account. Within
the existing practice flow, replace only exercises that require typed answers
with the GM2 non-typing interactions, including choice, drag-and-drop and
reordering as appropriate. Keep the existing non-typing activities in Practice.

The legacy launcher, account and vocabulary changes on this handoff branch are
work in progress. The legacy data provider still points to a disabled loopback
endpoint. No build or device acceptance was performed for this snapshot.
On the mini PC, confirm ADB sees the OnePlus 5, inspect the pending wiring and
compare legacy Practice routes against the original app. Complete the mapping
and wiring before assembling the separate learnerPreview package. Verify legacy
tabs, flashcards, B2, Account and the keyboard-free replacement questions on
the phone. Keep Play publication on hold.

## OnePlus 5 development device — 15 December 2026

USB ADB commands succeeded on the OnePlus 5 (Android 15, API 35).
Neither the store package nor the preview package was present. A localhost
USB smoke check reached the November web build and fetched its assets in Chrome,
but Home was not verified. The temporary server and ADB forwarding were stopped.
The legacy-shell changes are present as uncommitted Android work. Next, resolve
and review the legacy account and vocabulary wiring, then build a separate
preview package for physical acceptance on this phone. Android Play remains held.

## Continuous Practice and compact layouts — 18 November 2026

Owner removed the learner-facing session concept. Signed-in Practice now has
a compact Back / Grammar / Skip toolbar, without a question counter, batch
progress bar, end-session dialog, batch summary or local discard controls.
Back preserves the saved draft. Internal batches, completion receipts and
retry/account protections remain. Signed-out drafts persist locally without
authorizing account transfer; finite-pool exhaustion remains explicit.

Practice padding/gaps are reduced. Topic rows group their divider with their
content and use smaller vertical padding, retaining readable counts and touch
targets. Web has the corresponding continuous-practice and compact-topic changes.
No full legacy-shell restoration is claimed by this Practice/layout slice.

Verification: 15 focused native tests and Android lint passed; all 63 tests in
the affected web journey/guest files passed. Web type checks and learner-product
build passed. Final topic-spacing edits are visual changes, checked by the
configured preview assembly/device readback rather than another broad test run.
Older native tests which assert obsolete session/guest dialogs still require
alignment; this is not a claim that the entire historical suite passes.
Configured preview assembly passed. The same-signature preview was replaced
using `adb install -r` and launched on the Legion's USB-connected Pixel.
Physical readback verified the compact question toolbar without the counter or
progress bar, Back returning without an end dialog, and compact Topics rows.
Final Home says "Ready to practise?" and Topics no longer mentions sessions or
discard. The store application's update timestamp remains unchanged.
The latest launch displays the existing refresh/save warning; cached practice
and catalog remain available. Loading/refresh diagnosis and the full legacy-shell
restoration remain unfinished. No answer was submitted during the UI readback.
Web changes are local only; no production deployment or Play action occurred.

## Preview installation and corrected owner scope — 18 November 2026

Installed exact `feature/legacy-android-shell-low-typing` head `166cdad7` on
the USB-connected Pixel from the Legion laptop using the configured
learnerPreview APK. Production public configuration guard and assembly passed.
The preview signing certificate matched; replacement installation and foreground
launch succeeded. Existing preview installation date and saved B2 home were
retained; the separate store application's update timestamp was unchanged.
Focused tests/lint were interrupted after the owner rejected the resulting UI;
do not report these checks as passed.

Owner clarified: retain the entire original legacy application UI and behavior,
including flashcards, B2 and Account. Replace only the existing Practice tab's
content with the new question interactions. Do not add a tab or substitute the
v2 learner shell. This supersedes the installed branch's guest-card-only styling.

The unfinished legacy-entry attempt is preserved in a private patch and is
excluded from the active changes. It has NOT been installed. In
particular, the imported account/sync provider is disabled in GM2; the older
loopback preview provider restores dependency construction, not functioning
account/sync. Do not ship that placeholder as preservation of old functionality.
Next resolve the legacy-screen service wiring while preserving data and account
boundaries, then check all legacy tabs and Practice before another installation.
No uninstall, data clear, store build/upload or production change occurred.

## Legacy typing conversion live — 5 November 2026

**Completed and deployed.** PR [#33](https://github.com/abulhawa/german-master-2/pull/33)
was merged as `ec6123d7644f3bae9440cf02112d3648853dcdf5`; all four
required GitHub checks passed on the exact candidate head. The new immutable
production release `93000000-0000-4000-8000-000000000001` has 5,619
members: 103 low-typing choice/gap-choice revisions, 5,516 unchanged members,
**zero** mandatory typed questions, and zero unapproved revisions.
Runtime manifest `2129c015b28f02333e2ee38dfc40006d17dde58ed8a01f829e2c6548aed39df2`
was reproduced in isolated PGlite and verified against the installed Supabase
release. Previous 9200 release and its 103 typed historical revisions, old
sessions, and learner data are preserved. No schema reset, historical revision
updates or destructive migration occurred.

Vercel production deployment `dpl_78x7ZUoukAK8oTexkobdWrEdgkbg` reached
READY at the exact merge SHA; it was assigned `germanmaster.qortxai.com`.
A fresh public page fetch resolved the production Home/practice landing page;
a deployment-scoped error/fatal log query found no matching entries. Full
authenticated live journey and physical Android acceptance were not repeated
by this conversion. Native offline source is updated, but **Android Play
publication remains on owner hold**. The final live receipt, exact head,
validation, data-integrity results and evidence limitations are documented
in the closing [PR #33 comment](https://github.com/abulhawa/german-master-2/pull/33).
There is no remaining conversion task or separate publication approval gate.

## Reviewed dataset deployed — 4 November 2026

Completed direct-production rollout of PR #31: checked head `55d828eb`, merged
main `56e38fdb`. Vercel `dpl_2qQWY8WbH5hXvLRdXDf5TzGo9Gq9` is READY on the
existing production domains. Clean Supabase `sqgjsmiaprsuilcjmaav` now has exactly
2,613 exercise revisions and 2,613 new release members. Twenty-five checked
additive transactions plus final membership publication verified every new/old
runtime row and preserved all previous releases and learner data.

All 2,588 reviewed questions are accounted for: 2,466 new + 22 already live,
100 excluded across 50 material-defect targets. Applies 91 additional exact
semantic-rechecked corrections. Explicit Work remains gated (54 questions).
General libraries are B1 1,283 / B2 1,276, with 125-question bounded saved rounds
on both clients and frozen explicit review. No source authoring/review mutation.

All hosted activation checks pass; local 201 backend, 466 client and 20 HTTP
checks pass, as do native 15 candidate/access tests, lint and assembly. Actual
production B1/B2 browser checks verify a 125-question set from larger topic pools,
offline draft/feedback reload, correct grading, continuation and API 401 guards.
No production page errors or matching error/fatal log groups were observed.
See `docs/operations/enrichment-wave-2-production-2026-11-04.md` for exact hashes,
deployment, evidence limits and non-destructive rollback.

No staging, service pause, billing/project deletion, existing learner mutation,
phone installation or Android Play release occurred. Next: continue the independent
editorial review after 0078, or prepare exact validated corrections for the 50
excluded targets. No further approval ceremony for already reviewed content.

## Full reviewed dataset activation — 4 November 2026 (in progress)

The expansion accounts for all 2,588 reviewed questions: 22 already live, 2,466
additional eligible questions, 100 excluded in 50 whole targets with unresolved
material defects. Applies 91 exact semantic-rechecked corrections, retains optional
suggestions as reviewed and freezes all 78 source/findings sets without touching
the independent review branch. Explicit Work remains 54 gated questions; other
General pools have 1,283 B1 / 1,276 B2 questions. POS supplies topics, lexical
kind is explicit and three connectors grammar objectives retain grammar kind.

Both clients select at most 125 from the whole eligible library and preserve the
frozen set for explicit review. Pack pages are bounded separately and topic lists
deduplicate pages. The contract bound is unchanged; source authoring flags and
exercise identities remain frozen. Shared catalog/bundle select the new 2,613-
member release locally. Full candidate database/manifest/grade/adoption acceptance
passed; type/generated checks and browser cold-start fixture passed. Larger product
asset is precached under an explicit 12 MiB asset limit (not a session limit).
Full local/native/hosted checks and live import/deployment are in progress.

Next: finish checks, commit/push expansion PR; after green checks, import the
additive immutable content while old selection stays live, verify every actual
runtime row/digest, merge the exact checked activation, observe Vercel READY and
test new production topic/125-item rounds, offline reload, grade and continuation.
No staging, service pause, billing, archive deletion or Play release. The earlier
22-question wave remains the current live selection until this expansion deploys.

## First enrichment wave live; expanding reviewed pool — 4 November 2026

PR #30 is merged at main `14b2ae0b`; Vercel production
`dpl_CMUP8gvk3MJ3rwaTZGEC6jvTsJud` is READY. Atomic additive import on clean
project `sqgjsmiaprsuilcjmaav` verified all 147 expected rows and preserved all
old members before commit. New B1/B2 guest topic, draft/feedback reload, grading,
Continue and API 401 protection passed on the actual production domain in fresh
contexts. See `docs/operations/enrichment-wave-1-production-2026-11-04.md` for the
exact evidence/limits and rollback target. No other service, billing, learner
data, existing revision, schema or Play operation was changed.

Owner challenges the small wave: 2,588 reviewed questions must not be confused
with 22 shipped. The 125 bound is per saved round, not per library. Follow-up
branch `release/enrichment-reviewed-expansion-2026-11-04` adds equivalent shuffled
selection of at most 125 questions on web/native, retaining full eligible pools
and frozen round state. Next prepare the larger hash-bound reviewed subset,
apply only exact rechecked material corrections and exclude unresolved defects;
map lexical POS/topics and context explicitly, and release after checks under
the direct-production authorization. Keep the independent reviewer untouched.

## Direct production enrichment activation — 4 November 2026 (in progress)

Owner explicitly supersedes staging: "no staging, directly to production".
The pending unrelated-project pause proposal is cancelled. Activate only the
reviewed wave 1 (11 targets / 22 questions) on existing clean production and
existing Vercel project; keep Android Play held and independent review untouched.
Active runtime catalog and shared web/native bundle now select the generated
147-member additive release and bounded B1 77 / B2 70 General pools. Generator
pins its original basics/catalog and hash-checks the recovered previous offline
base, so regeneration remains identical after activation rather than appending
the wave twice. Focused acceptance and root type/generated checks pass.

Live preflight confirms the previous 125-member manifest exactly matches the
candidate base. Previous Vercel production deployment is
`dpl_BqZFcnYf9dic4biNaVPeDMN48wcG` at `27fdd13f`. Production import must compare
all expected old/new immutable member rows inside the transaction before commit.
No learner writes, old revision updates or release deletion. Retain both releases
on rollback. Prefer restoring the previous runtime selector while retaining the
new bundle/revisions, allowing new pinned rounds to remain readable; a full old
asset rollback is not claimed safe for temporary new-question guest rounds.

At this source checkpoint no database import/merge/production activation has
occurred. Finish full local/hosted checks, execute/verify the exact additive import,
merge the checked activation, observe production READY and check actual guest
question grading and API access. Record the final deployment/receipt afterward.

## Enrichment acceptance continuation — 4 November 2026

Repaired the stale hosted-browser scenario without restoring retired learner
controls. The actual learner Settings smoke asserts that download/manual-sync
controls are absent. A separate explicit local-preview-only acceptance page
mounts the retained OfflineDesk engine; all prior browser cold-restart,
assisted-draft, feedback-on-reload, offline completion/late-sync, waiting-worker,
cache ownership and 320px assertions remain. The test reports this scope honestly:
it is not proof of production account or native device lifecycle. The production
build excludes the acceptance HTML and component. Product flow is unchanged.

Local root checks and all tests pass again: 200 backend, 465 web, 20 HTTP.
Preview build and repaired Chromium 151.0.7922.34 acceptance pass. Production
web/API build passes and contains no acceptance fixture. Native tests consume the
exact generated candidate only as a unit-test resource, never shipped assets:
both tests pass, covering all 22 accepted answers in the native grader, native
saved-state serialization, B1 77 / B2 70 pool/header identities, and rejection of
126 questions. Native lint/debug-assembly and hosted outcomes are checked before
handoff and reported on PR #30; no device/Play acceptance is implied.

Live staging constraint is now verified: the organization is Free, with both
active project slots occupied by clean GM2 production and the unrelated
`Ali's Project`; old GM2 is INACTIVE. Current Supabase billing documentation
confirms two active free projects, excluding paused projects. Resuming old GM2
therefore needs a slot freed. A specific owner question is pending about
temporarily pausing `Ali's Project` for staging. Do not pause another service,
upgrade, create/restore a project or change billing without the corresponding
answer/authorization. Preserve old account history. No live mutation or
production activation occurred. Independent editorial review remains untouched.

Next: confirm hosted browser check on this repair, then, if the owner authorizes
the other service interruption, resume old GM2 and inspect its actual baseline,
catalog and account isolation before any additive staging import. Prove live
web/native lifecycle and rollback before activating the 22-question wave.

## Reviewed enrichment wave 1 — 4 November 2026

### Verification follow-up

Implementation commit `e7cff367` is pushed to draft PR #30. Local root test run
finished successfully: 200 backend + 465 web + 20 HTTP tests. Hosted repository
safety run 41822455602 passes with 1,435 commits scanned and no findings;
accessibility acceptance, dependency verification and backend tests/typecheck
also pass. Hosted web builds complete, but browser/offline acceptance in run
41822455555 fails at `apps/web/scripts/verify-offline-shell.mjs:61`: it waits for
the retired Settings `Offline practice` summary (30-second selector timeout).
That script and active client sources are unchanged from main in this PR. This
is an unresolved acceptance-script/product-flow mismatch, not a passed offline
journey. Do not restore retired controls or bypass the browser gate. Align this
test with the already approved current flow and preserve its offline/draft/late-
sync assertions before release; no broad UI work was started in this time box.

A read-only production query confirms exactly two published releases: original
five-revision starter and current 125-revision basics, whose manifest matches
the candidate's pinned previous manifest. The new wave release is absent. No
production writes or environment changes occurred. In addition to isolated live
staging/native acceptance, the failing hosted browser gate blocks activation.

Owner authorizes incremental integration/deployment: reviewed = editorially
approved, without another human editorial gate. Production still requires the
technical release gates. PR #30 now contains a hash-bound inactive candidate,
not just policy. Independent review branch is untouched; its pinned head is
`71064b6bde57f1b2cf88d36885521545cd9f4003`. Saved review validators pass: 1,536
questions in initial 49 batches, plus 1,052 in extension 0050–0078.

Wave 1 selects 11 everyday noun targets / 22 questions from batch 0001: 17
unchanged, five exact-proposal-hash-bound semantically rechecked corrections.
Frozen source/evidence exports preserve pending source review flags and immutable
identities. The derived manifest records owner-approved AI editorial decisions,
source/review/validator/output hashes, exclusions and a distinct release ID.
The unchanged canonical validator validates with existing initial-30 context;
only selected new targets are imported. Runtime metadata explicitly maps them to
lexical / Everyday vocabulary / General German. Previous 125 release members
remain unchanged. Generated SQL and shared offline bundle are inactive under
`content/candidates/enrichment-wave-1/`.

Whole General sessions are bounded at B1 77 / B2 70, avoiding paging redesign in
this wave. Every General pack header pins the new additive release, so both
clients' existing concatenation saves old and new questions against the correct
membership. Larger waves still need bounded selection on both clients.

Local checks: root `npm ci` offline (724 packages, zero reported vulnerabilities),
root `npm run check`, 200 backend tests, 465 web unit tests, unchanged original
49-batch and extension review validators, normal and production builds pass.
Focused enrichment acceptance also passes after the final bundle/header changes:
transactional manifest verification/rollback on mismatch, exact import replay,
collision refusal, all new accepted answers grade correct, saved-answer replay,
old-session/configuration rollback preservation, immutable revision refusal,
whole B1/B2 guest-round adoption with draft/replay, and 126-question rejection.
HTTP and hosted CI outcomes are recorded in the subsequent verification entry.
No native runtime/device acceptance is claimed for this inactive bundle.

Repository safety: reproduced all 8,072 findings as 8,004 variant keys and 68
context keys, all public enrichment identities from generic-api-key. Added a
default-inheriting rule-specific AND exception for exact identity lines only in
enrichment JSON/evidence paths. History scan then reports zero findings; dummy
credential probes in the same allowed path still produce two detections. Scanner,
workflow, history scope and all other rules remain unchanged. See
`docs/operations/enrichment-safety-scan-2026-11-04.md`.

Release blocker: connector reports old GM2 project `zgmyrpzwgtydwlzponih` INACTIVE;
the clean replacement `sqgjsmiaprsuilcjmaav` is ACTIVE_HEALTHY and serves production.
There is no separate active staging target. No project reactivation/creation,
billing change, live import, active catalog/bundle replacement, merge, production
deployment or Android upload occurred. Next: establish an isolated existing
staging target, verify baseline/prior manifest and run live web/native saving,
offline/grade/replay and rollback acceptance, then activate this candidate only
after all gates pass. Preserve the Android Play owner hold.

## Android learner-text encoding correction — 28 October 2026

Owner reported a garbled Loading label and explicitly requested correction and
deployment to phone and web. `LearnerShell.kt` contained mojibake for the loading
ellipsis and several German umlauts. Restored the actual Unicode characters in
loading, local-preview, report, sync, skill-detail and progress copy. No grading,
persistence or interaction behavior changed. Web learner copy already has valid
encoding and needs no source change. Active native learner/foundation/resources
and web renovation source scans show no remaining matching corruption markers.

Existing LearnerShell tests pass 9/9; lintDebug and assembleDebug pass offline.
Next: guarded configured-preview build, data-preserving replacement installation
on the phone, and owner-authorized main push/Vercel rollout. Keep content drafts
unpublished and the Android store-release hold intact. This checkpoint records
local verification; installation/deployment results must be recorded afterward.

## Owner-authorized web and phone rollout — 28 October 2026

Owner explicitly requested deployment to web and phone. Final complete web unit
rerun passed 465/465 across 101 files, superseding the prior partial-rerun limit.
Pushed main at `e6376123e086fc358075462f253f5688a59a7b30`. The existing Vercel
production integration built deployment `dpl_Eqwcr6HPE2Zfwmn4HhMwffNekWBB` to
READY in about 33 seconds and assigned the existing production domains, including
`https://germanmaster.qortxai.com`. Live homepage HTTP 200, unauthenticated catalog
HTTP 401 and delivery of the new continuous-practice bundle passed. A recent
10-minute error-level runtime-log query returned no matching logs; no log drains
are configured. These are bounded rollout checks, not authenticated lifecycle
acceptance or evidence of learner outcomes.

The guarded configured learner-preview build passed against the existing clean
production public Auth/API configuration. Replacement installation on the
connected Pixel succeeded with `adb install -r`, without uninstalling or clearing
data. The resolved learner-preview launcher started successfully and became the
resumed activity. Package remains versionCode 29 / versionName 0.2.08-preview.
No practice answers, account changes or draft modifications were performed for
this installation check; exact draft restoration was not retested on the device.

The 20-question expansion pilot remains unpublished. No schema/content/database
operation, environment change or Play upload occurred. Android owner UX/store
approval hold remains. Previous production artifact `dpl_7ZmgVaKZCtgbymvzZG1TZjvLaqoC`
at `502a61c` is recorded for investigation, not declared a validated rollback for
newly saved larger practice sets. Next: owner checks the installed preview and
live flow; retain remaining lifecycle gates and review legacy material before
the separately authorized content-publication step. This rollout checkpoint is
committed locally; no second application deployment is needed for documentation.

## Continuous practice boundaries — 28 October 2026

Owner direction supersedes the historical five-question new-round rule. Web
and Android now treat five as the client-requested authenticated batch size:
after final feedback Continue or final Skip, a completed batch is confirmed and
the next eligible session starts in place, preserving topic/target focus. Frozen
completion and next-session requests remain durable for retry; the completion
screen does not flash during the handoff. Content availability is refreshed
before starting again, and an exhausted pool retains an honest summary with a
topic-change route.

Signed-out web and Android traverse the full eligible bundled pool without
recycling. The B1 general bundle exercises 65 distinct items (B2 general has
60). Session, focused-session and adoption payload contracts are bounded at
125 so the saved adopted round retains its real question count, draft and index;
126 is rejected. Authenticated clients still request batches of at most five.
Android offline continues atomically only into a valid, unexpired session in its
two-session prepared reserve. Once that finite reserve is exhausted, it keeps
the terminal saved summary until an explicit exit/topic change. Web OfflineDesk
has no product-flow consumer, so no retired download UI was restored for parity.

Account isolation now wraps guest-round adoption in the captured-account and
active-learner guards. This fixes an Android path that previously fell through
to the API's default “saving unavailable” implementation. Web also completes
the authoritative original batch before fetching the focused successor.

Evidence: focused web boundary/guest/adoption tests passed 69/69; the full web
unit run passed 464/465 before the remaining fixture navigation assertion was
updated, and the corrected ownership/temporary-practice files then passed 9/9.
The full web suite was not rerun after that last test-only correction. Root
backend tests passed 199/199; root HTTP tests passed 20/20 and the focused
boundary HTTP checks passed 7/7. Generated contracts, design/native guest and
grammar checks passed; web and backend TypeScript checks passed; learner-product
Vite build passed. The npm wrapper is unavailable on this host, so checks ran
through the installed Node runtime directly; `npm ci` was not run.

Android focused practice, guest-entry/access, contract, repository and
authoritative-HTTP tests passed (53 tests, 0 failures). The fresh guest-entry
regression loaded all 65 B1 questions and reached Question 6 after five skips.
`lintDebug` and `assembleDebug` passed. No emulator/device run was performed.

Parent-owned work completed alongside this slice: the unpublished 20-question
General German expansion pilot and legacy-source prioritization are recorded in
`docs/content/general-expansion-2026-10-28.md`; content remains unpublished.
Obsolete stopped recovery containers were removed after the parent verified
112 private manifest hashes and DB/Storage restore; backup archives and image
remain preserved. No private recovery paths are tracked.

No deployment, push, live database access or store release occurred. Android's
publication hold remains. Committed locally with message
`fix(practice): continue across finite batch boundaries`. Next: if a future
verification pass is requested, rerun the complete web unit suite after its
final fixture-selector correction; no other implementation work is queued in
this slice.

## Local/remote history reconciliation - 28 October 2026

Owner reported main diverged by 10 local and 27 remote commits. Fresh fetch
confirmed remote main at `7faca9b`. Local Settings/evidence work had continued
without integrating the newer CI/security/dependency history. A non-rewriting
merge now incorporates origin/main and retains all local commits. Automatic
merge was conflict-free; the only overlapping app-source change removes the
delayed web navigation focus callback, preserving the remote accessibility fix.
No native source changed on the remote side. Clean npm ci against the merged
lockfile, root generated/TypeScript checks, the vendored deepmerge security
regression and 49 web journey tests pass. No broad retesting was performed.

No push/deployment, store release or device modification is part of this repair.
Main auto-deployment remains a separate rollout boundary. Future continuation
must reconcile fetched history before implementing on a stale local main.

## Astra Settings implementation, instant choices and safe Back - 28 October 2026

Owner authorized implementing Astra's actual-screenshot recommendations, then
explicitly requested readable language choices, immediate preference persistence,
and fixing Android Back exiting from Settings. Both clients now use compact,
consistently styled groups for Account, Language/appearance and Practice
preferences. Real-account Sign out is one row opening a compact Cancel / Sign out
dialog; no expanding drawer or repeated headings. Deletion request stays within
Account with secondary styling. Normal authenticated preferences have no separate
Save action; selecting a level/language persists immediately using existing
frozen request/revision checks and durable retries. Fixture-only setup tools are
retained for engine tests, outside the configured learner flow.

Native language and theme rows show current readable values and explicit choice
dialogs; English/Deutsch replaces toggled EN/DE text, including nested practice
preferences. Native Back returns nested preferences to Settings and Settings to
Home; platform dialogs dismiss first. Existing practice/pending work is retained.
Main account preferences are inline on web, using real Settings navigation.

Web affected tests, including automatic-save retry/reopen and sign-out
cancellation/confirmation, pass across bounded reruns (93 tests); root generated/
type checks and production build pass. Native 19 focused tests and lintDebug pass,
covering selection autosave, dialog cancellation, Back through Settings and
existing draft-preserving access. Guarded configured preview build and replacement
installation passed without clearing data. Physical UI confirms the visible email,
three compact groups, English/Deutsch picker, Sign out confirmation, and Back
dismissing the language dialog then returning Settings to Home inside the app.
Sign-out was cancelled; no live preference value or account was changed by this
physical check. Screenshots remain private. Owner then requested wrapping up to
preserve allowance; no additional tests or discretionary work at this handoff.
No web deployment, account deletion, store upload or release approval is implied.

Next: owner reviews the corrected configured mobile preview; preserve remaining
lifecycle acceptance and the separate Android publication hold.

## Owner-requested Astra Settings review - 28 October 2026

Astra reviewed real physical Pixel screenshots of collapsed and expanded Settings
at `14b0236`, with explicit context that the first Sign out opens an inline
disclosure rather than signing out. Verdict: understandable grouping, but not yet
conventional/polished. Main issue is three Sign out labels and excessive expansion
for a simple action. Recommended: one action with a compact Cancel / Sign out
confirmation; rename Edit preferences to Practice preferences; keep Account
compact and use consistent rows across Account, Language/appearance and Practice
preferences. Account deletion should remain a secondary support-request action.

This is model-assisted screenshot usability review, not owner acceptance or
runtime/accessibility verification. No app implementation was changed in this
review. Screenshots containing personal account information remain private and
are not tracked. Recommendations await the owner's direction; existing release
and publication boundaries remain.

## Account actions grouped together - 28 October 2026

Owner found sign-out and deletion scattered across Settings. Web and Android now
keep email, sign-out and account deletion inside one Account card, with appearance
and practice preferences outside it. Web sign-in management stays in that same
card. Signed-out deletion requests also sit with account entry controls. Existing
sign-out retention, deletion-request behavior, provider bindings and practice
storage are unchanged. Grammar remains absent from Settings.

Affected web suites pass after tightening the Settings heading selector to its
page-level heading; the Account subheading is intentional. Root generated/type
checks and production web/API build pass. Native 16 focused Settings/access tests,
lintDebug and the guarded configured-preview build pass. The configured APK was
replacement-installed successfully without data clearing. Phone was locked at the
post-install inspection; no physical acceptance of this latest layout is claimed.
No web deployment, deletion, store upload or approval change.

Next: owner reviews the single Account group in the configured preview; preserve
the Android release hold and remaining lifecycle evidence.

## Correct configured preview and Settings header - 28 October 2026

Physical owner-requested inspection found the prior installed preview was an
unconfigured fixture: it showed Local preview only and no account email. The
earlier installation-success checkpoint did not prove authenticated configuration.
This was a build/install error, not evidence that the owner's login had failed.

Rebuilt against the clean production public Auth/API configuration, with
verifyV2ReleaseConfiguration, 16 focused native tests, lintDebug and preview
assembly passing. The configured artifact is separately retained as
`apps/android/app/build/outputs/apk/learnerPreview/app-learnerPreview-configured.apk`.
Replacement installation succeeded without clearing app data. After the owner
unlocked the phone, UI hierarchy inspection confirmed the actual email visible
under Settings / Sign-in details, no Local preview warning, and no Grammar button.
No password, token or email value is recorded in this checkpoint.

Owner explicitly rejects Grammar inside Settings. Native shared headers and web
account navigation now omit it there for signed-in and signed-out learners;
practice/Home access remains. Web affected suites pass 87/87, root generated/type
checks and production web/API builds pass. No web deployment or store upload.

Use `tools/android/build-configured-preview.ps1` with the three public GM_V2_*
environment values for future physical previews; it validates configuration and
retains a distinct configured APK. Normal unconfigured test artifacts must never
be substituted for the authenticated preview. Script syntax is checked; its
underlying guard/build tasks passed in this correction.

Next: owner reviews the corrected Settings. Keep remaining lifecycle evidence and
Android publication approval separate; this is not full release acceptance.

## Grouped Settings without data-management controls - 28 October 2026

Owner rejected overloaded Settings and explicitly requested the same grouped,
nontechnical experience on web and Android. Current account email stays visible;
language/appearance and practice preferences are grouped. Reconnect is not shown
for an already verified native account. Manual sync, export and download entries
are removed from learner Settings, including the signed-out Downloads link.
Internal storage, account isolation and sync operations are retained. Sign-out
retains unfinished work without exposing local-data management for real accounts.
Existing fixture-only privacy tools and engine tests remain outside the product.

Owner explicitly retains account-and-related-data deletion requests. Both Settings
screens now open the existing public deletion-request instructions; the web link
opens separately to preserve practice. The page covers email/Google/Microsoft,
verified ownership and the existing support email route. Opening it submits
nothing and performs no deletion. Automated identity deletion remains disabled;
its password-only flow has not been enabled for social-only accounts. No account,
database, credential, content release or production setting was changed.

Local checks: clean root npm ci, generated/TypeScript checks, 199 backend tests,
458 web unit tests, then 90 focused web tests after final sign-out changes pass.
Native 16 focused Settings/access tests, lintDebug and learnerPreview assembly
pass offline using JVM tests, without a device or emulator. The HTTP fixture now
prepares offline work through its repository rather than retired Downloads UI;
it retains exact draft/restart/event/isolation assertions. Final HTTP suite passes
20/20; root generated/TypeScript checks and production web/API build pass. The
updated preview was replacement-installed successfully on the connected Pixel
without clearing app data. No device UI/UX acceptance is claimed by installation.
No web deployment/store upload.

Next: owner reviews the simpler preview. Keep Android UX/publication approval
and other lifecycle evidence separate; do not reopen broad audits or restore
manual data-management screens from older tests or documentation.

## Visible native account identity - 28 October 2026

Follow-up: owner connected the Pixel; ADB replacement installation of the updated
preview APK succeeded without clearing app data. The preview launcher was opened.
Settings/email display has not been inspected on the device in this follow-up;
the earlier local tests remain the verification evidence. No store upload.

Owner reports both Google and Microsoft sign-in working on the phone, but no
visible current account. This is owner-reported provider acceptance; no new
agent-operated device flow is claimed. Android Settings now includes Sign-in
details and selectable Email, matching the existing web Settings account details.
The email comes from the Auth user returned during verified account binding,
stays in memory and is hidden after account/session changes, expiry, invalidation
or local-only access. Missing email shows a reconnect message; no JWT email,
provider-name guess or extra personal-data persistence is used.

Verification uses only local JVM/Compose tests, lint and preview assembly, plus
the existing web provider suite. No physical device, emulator, live Auth request,
deployment or store publication is involved. Results: 11/11 focused native
provider/shell tests pass, lintDebug and assembleLearnerPreview pass offline;
25/25 existing web provider-journey tests pass. The preview APK is at
`apps/android/app/build/outputs/apk/learnerPreview/app-learnerPreview.apk`.
No web source change was required because verified email presentation exists.
Android owner UX/publication hold remains. Next: install the resulting preview
when requested and review Settings; other lifecycle gates remain outstanding.

## Android implementation disposition - 28 October 2026

Owner resumed Android readiness, then explicitly asked to skip checks and work
only on remaining implementation, or report if none remains. No outstanding core
implementation item was identified in the current finite stabilization scope.
Whole-round adoption/resume, round-specific consent/account isolation, native
Continue, provider controls and privacy export are implemented. Cross-device
unfinished-draft resume remains an explicitly documented limitation, outside this
bounded scope; Work and identity deletion retain their existing release gates.

No application source changed. The started offline native test/lint/preview build
was interrupted at the owner's direction; no fresh passing result is claimed.
ADB listed no connected device; no device interaction or account modification
occurred. Existing Google and exact-draft restart evidence remains unchanged.

Remote inspection found main advanced to `7faca9b`, with CI/security changes and
no Android application-source changes relative to this checkpoint. Local history
has two unpushed evidence commits and was not merged or pushed during this pass.
Do not attribute remote CI results to the local candidate automatically.

Next action when the owner requests acceptance: preserve the existing account
round and finish Microsoft handoff, offline/reconnect/sync, inspected export and
second-account isolation. These checks are deferred, not waived or passed.
Android readiness is not complete; renewed owner UX approval, applicable live
Play versionCode verification and owner signing/publication remain separate.

## Physical Google sign-in and account-round restoration - 27 October 2026

Budget-bounded owner-authorized device acceptance on the configured Pixel preview
at `bedea9f`: Settings opens email plus recognizable Google/Microsoft controls.
Google opens the correct clean-project account chooser. Owner selected the account
and completed consent; the app returned to authenticated Home and loaded the live
B1 catalog. This is completed native Google handoff evidence, not just configuration.

Started a five-question account round. Entered the ungraded partial answer `Antr`
on question 1 (Plural: der Antrag), chose Close practice / Pause and return Home,
force-stopped and cold-launched the app, then selected Continue practice. The same
question and exact EditText draft `Antr` were restored. No answer submission or
mastery evidence was generated by this check. The preserved account round remains
open on the phone. No data clearing or sign-out occurred.

Latest live allowance showed 89% five-hour consumption (11% remaining), so device
work stopped to preserve the owner's required 10% reserve. No reset credits or
paid fallback. Microsoft native handoff, disconnected/reconnect/sync, inspected
export and second-account isolation are NOT completed by this pass. No Android
publication/UX approval is inferred. No source defect was found in the checked flow.

Next after renewed budget authorization: preserve this account round; verify native
Microsoft sign-in/account isolation with owner identity handoff, then the bounded
offline/reconnect/export matrix. Do not repeat the passing Google/restart checks
without a new failure. Android release hold remains; do not call readiness complete.

## Budget-bounded Android acceptance follow-up - 27 October 2026

Owner authorized a focused device pass while preserving at least 10% of the
five-hour allowance. Initial live usage was 75% consumed; latest sampled usage
was 80% consumed. No reset credits, paid service or new worker was used.
Checkout/code remains at the deployed social-login implementation `bedea9f`.
Hosted accessibility, CodeQL and repository safety pass at that revision; web
and Android CI were still running when sampled. No new complete CI pass claimed.

Device is connected and unlocked, but the owner switched to another app before
the sign-in check. Interaction was paused to avoid tapping outside German Master.
No new OAuth/device acceptance is claimed. Next: owner opens German Master Preview
and leaves it untouched for a short provider sign-in/callback and saved-round
restoration pass; password/consent handoffs stay owner-controlled. Keep the 10%
reserve and stop around 12% remaining with a committed checkpoint if necessary.

## Social login activation and authorized web rollout - 27 October 2026

Owner entered both provider credentials, approved callback/provider configuration,
and explicitly requested commit/push for personal live-site verification. Both
Google and Microsoft/Azure are now enabled in the clean Supabase project. The
Microsoft Application ID was reconciled to the existing GermanVerbMaster app;
Google callback persistence was checked after reopening its existing web client.
Exact native production/preview return URLs are saved. No secret is tracked.

Both web and native social UI gates are enabled in this candidate. Work practice
remains disabled. Owner will verify real signup/sign-in on the deployed site;
activation is not a claim that completed OAuth exchange/account lifecycle passed.
Latest checks: root generated/type checks pass; focused web provider suite 25/25
and native access suite 10/10 pass; configured native preview assembles. Production
web/API build is checked before push. Earlier full local suites are recorded below.

Physical Pixel evidence: existing round/draft retained through explicit save/sign-in,
Home cancellation and Keep practising; selected Berufe remained checked at question
1/5. Check answer showed Correct without the timestamp exception. Force-stop/cold
restart plus Keep practising restored the same question and feedback. No account
attachment or store publication occurred. Broader live account/export/isolation
acceptance and Android owner UX/publication hold remain open.

Next: owner verifies Google and Microsoft signup/sign-in/cancellation on the live
site after the authorized main push deploys. Reproduce/fix any callback failure
without clearing practice or weakening account isolation. Record actual deployment
result; do not tag a fully accepted release from configuration/unit evidence alone.

## Bounded readiness fixes and provider setup - 27 October 2026

Owner requested finishing readiness and resuming Google/Microsoft activation.
The previous local-check failures below are superseded by these fresh results:
root `npm test` passes 199 backend + 458 web + 20 HTTP tests; generated/type checks
and production build pass. Offline-shell browser acceptance and the accessibility
browser audit pass after fixing the stale Account selector, repeated navigation
inside the offline test polling callback, and the web Home link's 44px target.
Native full suite: 212 tests, zero failures/errors, one existing skip. LintDebug,
assembleDebug and learnerPreview builds pass offline. Restored deterministic
starter fixtures and current explicit-exit/five-question assertions; duplicate
Grammar selectors now distinguish the topic row from the reference button.

A real native submission defect was found and fixed: nanosecond clock timestamps
violated the strict GuestAttempt contract. Native temporary-practice answers now
use canonical millisecond timestamps, with a high-resolution clock regression.
This matches web Date ISO serialization; no grading/content policy changed.
Automated renders are test artifacts, not renewed owner UX/TalkBack acceptance.

Provider setup is in progress under explicit owner configuration approval. The
existing Google web client and Microsoft GermanVerbMaster registration were found;
both had callbacks for older implementations. GM2 callbacks are now saved in both
registrations, Google is enabled in the clean Supabase project using the
owner-entered replacement secret, and exact production/preview Android return
URLs are saved. Microsoft secret entry and actual both-client provider handoffs
remain pending. Application social gates stay disabled until accepted handoffs;
no credential value is recorded in tracked evidence. See dated readiness report.

Phone is ADB-authorized. The updated preview was replacement-installed without
data clearing; the first build used local-fixture configuration and is not live
Auth acceptance. A second preview was built with the existing production public
configuration. The production-configured preview was then replacement-installed successfully.
Device functional acceptance remains in progress; auto-lock was observed. No store publication, push, deployment or release tag in this slice.

Next: finish owner credential handoff, prove Google/Microsoft sign-in/cancellation
and native round retention, then enable provider UI on both clients in the same
slice. Preserve round-only consent/account isolation and complete remaining real
lifecycle/export/rollback evidence before a candidate tag. Android publication
hold remains. Do not infer hosted CI success from these local checks.

## Release readiness reassessment - 27 October 2026

New owner request resumes bounded readiness work. **Not release-ready; M2 remains
active.** See [dated assessment](docs/operations/release-readiness-2026-10-27.md)
for the completion matrix, hosted CI failures, verification and exact next action.
This section supersedes stale deployment/evidence statements below.

Read-only Vercel inspection: production is READY at `dd8c873`, deployment
`dpl_959ot7XCCsrCYknBdKEZrqfVqnKx`; earlier not-deployed wording is stale.
No deployment, push, tag, content/database change or store operation in this slice.

Fixed demonstrated native unfinished-round loss on Settings to Home: only completed
rounds are cleared by non-practice navigation. Pinned lifecycle fixtures compare
exact round/draft/position; web equivalent retention regression passes. Native
access/practice 20/20, lintDebug and assembleDebug pass offline. This is Robolectric
and build evidence; physical device is ADB-unauthorized. Broader hosted native
functional failures remain open; do not equate this focused result with acceptance.

Fresh checks: generated/web/backend TypeScript and production build pass; backend
199/199 and web 457/457 pass; updated guest suite 14/14 passes. Separate HTTP run
passes 20/20, but full root npm test reproduces an offline cold-host failure
(19/20 HTTP). It remains unresolved. Hosted browser offline-shell Account timeout
and 32px Home-link accessibility target also remain open. Guardrail manifest and
runbook reconciled to current finite scope; passing guardrails is not readiness.

Next: resolve offline/browser failures, reconcile remaining native functional
failures, then complete real lifecycle/privacy/export/account-isolation acceptance
and compatible rollback verification on the exact candidate. No release tag until
candidate gates pass. Cross-device unfinished-draft resume remains unavailable;
Work/social stay disabled. Android owner UX/publication hold remains.


## Current priority — stabilize the core, 26 October 2026

Owner adopted the [finite stabilization plan](docs/operations/stabilize-release-2026-10-26.md).
This section supersedes the historical priorities below. Keep the architecture;
fix whole-round saving, consent/account isolation and native Continue. Work content
and Google/Microsoft remain implemented but hidden behind disabled release gates;
activation is no longer a prerequisite for the core web release. Android Play
approval remains separate. M2 remains the active milestone; no gates are declared
closed by this implementation. No new features, redesign or broad audit.

Implemented: additive v2 whole-round adoption pins existing published revisions,
grades answers authoritatively and records skips in one transaction. Zero-answer
drafts, position, partial word order and current feedback transfer into durable
account practice. Identical retries are safe; changed payloads and another account
cannot adopt the same round. Existing unfinished account rounds are preserved.
Web consent now carries a frozen snapshot, round id, initiating-tab token and bound
subject. Another tab's temporary work cannot become the automatically saved round.
Native Continue retains its session; exercises lacking starter suggestions use
the shared input renderer. A newly signed-in account does not inherit an empty
Practice route from another account.

Limits: this is a local stabilization change, not a release candidate or deployment.
Adopted drafts resume from durable storage on the same client. Restoring an
unfinished adopted round on another device is not implemented; do not promise
cross-device draft resume. Existing confirmed progress synchronization is separate.
Real signup/cancellation, disconnected/restart/sync, export artifact and second
account/device acceptance remain open. No live provider, production or content
settings changed; no database migration/reset or Android publication. Astra's
audit and immutable-payload finding are preserved in the stabilization plan;
implementation continued with Luna/high at owner request.

Verification: final web TypeScript and generated contract/design/grammar checks
pass; production learner build passes. The initial full web run passed 437 and
failed 20 old-flow assertions. Those tests were updated to the approved temporary
practice, explicit exits and five-question preferences; final combined affected
suite passes 101/101. Focused API adoption tests pass 16/16;
Android main and test Kotlin compile. Final backend/HTTP and native runtime results
are recorded below before handoff. No physical device acceptance is claimed.

Final broad checks: backend 198 passed / 1 failed (historical timezone/content
bounding test); HTTP integration 11 passed / 9 failed (Event constructor/test-realm
and inherited route/resume expectations, plus one offline enabled-state failure).
Navigation now dispatches window.Event to fix the demonstrated test-realm mismatch;
the HTTP suite has not been repeated after that correction. These failures are not
declared harmless or cleared. Native focused runtime run completed 10 tests with
5 failures; it exposed a typed-input fallback defect, corrected to shared text
fields, and stale fixed-starter/scroll assertions. Final compilation results below
qualify this correction. Debug assembly/lint and fresh device acceptance remain
unverified for this slice. Final native compileDebugKotlin passes after the typed
fallback and default-General gate corrections; test Kotlin also compiles. Three
targeted runtime tests still fail on scroll-query assumptions; runtime acceptance
is not claimed. These limits prevent calling the change release-ready.

Content: model-assisted source spot review of the bundled general B1/B2 prompts,
accepted answers and all 11 article MCQs found no demonstrated two-answer MCQ
defect in that reviewed set. This is not independent human review or proof of the
current live inventory. The known unpublished Work ambiguity stays deferred with
the disabled feature; no immutable published revision was edited.

Exact next action: finish the bounded lifecycle acceptance against the committed
candidate, including cross-device draft behavior as an explicit limitation or
critical defect according to the promised release behavior. Only reproducible
critical failures, privacy/data-integrity problems and serious content errors block
the candidate; lesser issues go after release. Tag only after candidate gates pass.
Web release and the later small real-learner pilot are separate from Android Play
approval. Owner now prioritizes job applications; stop discretionary app work at
this checkpoint.

## Historical checkpoints

### Additional bounded stabilization — 26 October 2026

Owner explicitly resumed work using the remaining allowance. Fixed a real catalog
regression: changing level/context hid previously practised targets even though
they remain eligible for reinforcement. Catalog and runtime selection now retain
those existing targets; new targets remain bounded by preferences. Existing rounds,
immutable revisions and historical timezone evidence remain unchanged.

Verification: focused backend profile/adoption suites 20/20 pass; web/backend
TypeScript pass. HTTP rerun after window.Event fixed three failures (14/20 pass).
The remaining six content journeys assumed remount always went Home; updated them
to accept actual restored Practice navigation and await background reads. The
content integration rerun passes 7/7, retaining exact frozen-attempt replay and
one-evidence assertions. No full combined HTTP/backend rerun after these changes.

Android lintDebug and assembleDebug pass offline. Updated native access tests for
explicit temporary-practice leave choices, current topic labels and actual auth
return routes. One run reached 9/10, but the final run passed 8/10: randomized
answer selection/draft preservation remains unstable, and another native access
assertion remains unresolved. Do not call native runtime acceptance complete or
weaken draft assertions. Final next action is to reproduce these failures with a
deterministic selected exercise and check draft persistence before/after recreation.
No release, installation, live account/content operation or provider change.

Remaining release limits above still apply, especially cross-device draft resume,
live lifecycle/export/account isolation and owner Android UX approval. Work and
social capabilities stay disabled. Stop at the saved allowance checkpoint.

Updated 25 October 2026. See the [current backlog reassessment](docs/operations/backlog-reassessment-2026-10-25.md); dated entries below preserve implementation history. Recovery tracking: [issue #20](https://github.com/abulhawa/german-master-2/issues/20). Earlier checkpoints are preserved in [history](docs/operations/history/progress-through-2026-10-23.md); their paths are relative to repository root.

## Priority and authorization

Recover and verify the existing clean replacement, then simplify the learner experience. Keep the monorepo, contracts, engine, schema, published content, identity and offline guarantees. M2 is the sole active milestone. New features remain frozen; Google/Microsoft sign-in is queued for later. Android release remains blocked until explicit owner UX approval.

Owner authorized isolated Vercel previews and the owner's Outlook inbox for signup/recovery acceptance. The owner entered passwords and completed email handoffs personally. No permission to change production bindings, deploy production, retire the old project, delete existing accounts, change billing or release Android. Leave saved SMTP settings alone.

## Verified progress

- Vercel CLI 65.2.0 is installed user-wide and authenticated. Existing Vercel app guidance/tools are available. The shared official MCP endpoint is user-configured and OAuth-authenticated, with write confirmations configured; its own documentation search and authenticated team lookup pass after tool refresh. No duplicate standalone skills installed.
- Recovery branch `recovery/issue-20-local-20261024` is pushed through `b67e4c0`; PR #21/#22 changes are integrated there without merging those GitHub PRs or changing `main`. The branch also retains the Home language selector and persistent guest-prompt fixes.
- Protected replacement preview at [the stable test URL](https://german-master-v2-git-recovery-issue-2-c7c627-abulhawas-projects.vercel.app/) runs `b67e4c0` as deployment `dpl_GkJvnxzNVb3QpbZ3A93PSbGAd5GK`. Its seven branch variables select replacement-verification and the clean project, with only backend/Auth database credentials. Identity deletion is disabled; no admin secret is installed. Exact isolated signup/recovery callbacks were added to the replacement; existing production callback and SMTP were retained.
- First preview exposed signed-in requests blocked by hosting protection because fetch omitted cookies. `cc20b2c` uses same-origin hosting cookies while retaining verified bearer authority, current-session/subject guards, cross-origin cookie exclusion and refused redirects. Protection remains enabled. Browser Home/topics/profile and real practice now work; application-level unauthenticated catalog/profile return 401.
- Replacement inventory before acceptance: baseline 1, 29 RLS-enabled tables, 65 targets, 125 revisions and two already-published releases; security advisor clean and four restricted TLS connections pass. Do not reset or republish content. Acceptance now has one confirmed test user/profile, five allocated sessions, three test attempts and two partial-completion receipts. These are acceptance records, not learner-outcome evidence.
- Owner signup/confirmation and recovery handoffs returned to signed-in Home. Agent verified authoritative correct/incorrect submissions, a two-of-fifteen partial summary, Progress, feedback persistence across reload, duplicate-tab ownership handoff, downloaded-session local answer retention after reload and successful sync of its answer/completion with zero pending events. No full network-disconnection or physical Android claim.
- Export UI reports downloaded; file capture timed out and browser policy blocked download-list inspection. File contents/artifact validation remains open. Sign-out after sync passed; fresh password sign-in passed and restored the saved review checks, needs-practice target and account preferences.
- New acceptance findings: shared signed-in incorrect copy is being aligned to Not quite / Noch nicht ganz; downloaded availability stayed at zero until reload when issuance was slightly ahead of the cached check. A bounded worker reproduced stale time-boundary status and implemented guarded local issuance/expiry refresh with two deterministic regressions. Engine validity/hash rules, account ownership and network retry policies are unchanged. Final combined checks pass. The refinements are deployed; the browser loaded the matching final deployment bundle and a fresh two-session download became available without reload while retaining the earlier saved session.

## Verification and next action

Final combined verification at `b67e4c0`: root generated/web/backend type checks, 198 backend tests, 431 web tests, 20 HTTP tests and production learner/API build pass. The two deterministic boundary regressions and 62 focused copy/journey tests also pass; staged secret scan has no findings. No Android source changed or native suite repeated.

Production remains deployment `dpl_5iYh7e2NDy5KENpEvRsxozGUhByd` at `a9f0c3ae`. Its ten production environment entries were compared before/after preview setup and were unchanged. No live API-health repair or production cutover is claimed.

Exact next action: close the remaining acceptance gaps: export artifact, actual disconnected/reconnect behaviour, second-account boundaries, real native journey and separately authorized deletion. Final signed-in 390px override did not apply to the claimed browser tab, so no new mobile viewport acceptance is claimed. Present a rollback-aware production cutover proposal only after relevant gates and explicit owner acceptance; do not cut over automatically.

Evidence: [account acceptance](docs/operations/recovery-account-acceptance-2026-10-24.md), [earlier verification](docs/operations/recovery-verification-2026-10-24.md), [continuation](docs/operations/continuation.md).

## Production cutover — 24 October 2026

Owner explicitly authorized integrating recovery into main, changing the existing production backend binding, and deploying immediately; the site has no active learners. This supersedes the earlier preview-only boundary above. Android release hold remains.

Main now includes the recovery fixes through 2f71508. Existing Vercel project deployed production dpl_C2C7QCLbkvMY8kam7Xt2npjcKqmX from that main revision, READY, with germanmaster.qortxai.com and gvm.qortxai.com assigned. Production configuration selects the clean replacement, GM_ENVIRONMENT=production, its publishable key, all four restricted database connections and its server-only admin key. Both identity-deletion switches remain disabled. No schema/content reset, SMTP change, account deletion, DNS change or Android release occurred. Previous deployment/configuration metadata are retained privately; the prior deployment points to an inactive backend and is not a working account-service rollback.

Verification: fresh root type checks and production build passed; all four restricted TLS/read-only database checks passed. Both live domains return homepage 200 and unauthenticated catalog/profile 401 authentication_required, replacing the previous 503. Real production browser guest practice accepted Berufe and rendered Correct. Signed-in production login was not repeated; earlier signup/recovery/practice/sync acceptance was on the same replacement through preview. Two local test reruns stalled and were stopped; no fresh full-suite pass is claimed. Prior exact application revision passed 198 backend, 431 web and 20 HTTP tests. Fresh main GitHub CI was still running at handoff.

Owner requested stopping further allowance consumption to preserve studies. Stop discretionary testing/investigation. On a future explicit resume, inspect hosted CI results first; retain export/disconnect/second-account/native acceptance gaps and disabled deletion. Production deployment is complete; M2 is not closed.

Minimal favicon follow-up: added a conventional favicon.ico wrapping the existing 64px PNG without changing its artwork or page UI. Learner production build and emitted ICO integrity check passed. Pushing main deploys it to the existing production domains; Vercel dashboard refresh timing remains outside application control.

## Guest-mode navigation hotfix (24 October 2026)

After production cutover, a critical visitor flow was reported: entering "Try German Master" left no route to the original welcome/Home screen, and Sign in / Create account disappeared from guest Home unless an unattached local answer made the save prompt visible. This affected returning guests, skipped-only practice, and completed/dismissed prompts.

Branch `fix/guest-exit-and-sign-in-20261024` changes guest-only presentation: direct Sign in on focused practice, permanent sign-in and registration from guest Home, explicit return to the welcome page with a resumable unfinished session, and account access when guest storage is damaged. Drafts, graded attempts, optional attachment and backend rules remain untouched. Focused regressions cover no-answer navigation, draft preservation, completed/dismissed prompts, reload and damaged guest storage. Responsive header actions wrap.

Verification/deployment boundary: GitHub PR #23 CI and review must pass before merging to main, which automatically deploys production. No database or Android release changes. Next action: examine PR #23 checks; merge the verified fix; confirm live guest exit, sign-in entry and resumed draft on germanmaster.qortxai.com.

## Practice access correction — 24 October 2026

Owner changed product direction: release blockers only, user-facing issues first. Practice opens without sign-in or a separate welcome/Try/guest gate. Account-dependent pages offer contextual Sign in / Create account and explain the requirement. No account promotions during/after practice. Owner explicitly authorized immediate main/production deployment of this correction.

Implemented on web: direct practice Home, contextual Progress/Downloads/Account gates, return to an active draft, no completion signup prompt, and English/German copy. Local storage schemas, grading, account isolation and explicit transfer remain intact. Signed-out content remains the existing five-question reviewed pack; full catalog access is not added by this patch. Android parity is still pending under the release hold.

Validation: root generated/web/backend type checks and production build passed; 70 focused mounted practice/auth/attachment/signed-in journey regressions passed. A fixture-configured production bundle passed desktop 1280px and mobile 390px browser checks for direct Home, all three contextual account pages, canceled sign-in with retained draft, grading and promotion-free summary; no horizontal overflow or page errors. This uses synthetic local configuration, not live account acceptance. Broader local test runs stalled and were stopped; a dependency reinstall also hit a Windows file lock and was restored with an offline install. No fresh full-suite pass is claimed. Existing storage/ownership tests remain intact.

Deploy this commit through main on the existing german-master-v2 production project, then verify the live unsigned-in browser flow and hosted CI. Existing account-lifecycle/native acceptance gaps remain open.

Production result: commit `200f9b1` is deployed READY as
`dpl_7H18XttVS66kCGMJnX3Ks4ChvT1A` on the existing production domains.
Actual public-site browser checks passed at 1280px and 390px: direct Home,
Progress/Downloads/Account messages and both auth options, cancel sign-in with
retained choice draft, correct grading, and completion without signup promotion.
No page errors or horizontal overflow. No real account was created or used.
Hosted accessibility acceptance and the web build/browser job passed; full web/
backend CI results were still pending when this entry was written. Updated the
existing tab-return helper to use Start practice and the choice-based draft.
Exact next action: inspect the remaining hosted CI results; then continue only
user-facing release blockers. Android parity and prior lifecycle gaps stay open.

## Web / Android parity correction — 24 October 2026

Standing owner direction: always keep web and native Android user-facing
behavior in sync, completing both clients in the same slice. Recorded in root
AGENTS.md and the shared practice presentation contract. A release hold affects
publication, not implementation parity; unavoidable differences must be named
as release blockers.

Android now follows the web practice-access change: direct practice Home,
Start/Continue/Repeat, contextual Progress/Downloads/Account pages with the
account-required message and Sign in / Create account, and no practice Home or
completion account promotions. Close and system Back retain the choice draft;
auth cancellation returns to practice Home and can resume it. Completion has
Finish and the same counts. Account-entry wording no longer calls this guest
mode, and a verified sign-in clears stale auth-entry mode.

Also corrected a pre-existing backend mismatch: Android release configuration
and signup/recovery callback eligibility now select the clean replacement used
by production web, instead of the retired project. Canonical HTTPS callbacks,
publishable-key validation and verified subject ownership remain in force.
No hosted Auth, SMTP, database or content settings changed. Synthetic offline
release-configuration checks accept the clean project and refuse the retired
project; this is configuration validation, not a live signup/recovery pass.

Verification after the final backend guard correction: five mounted Robolectric
practice-access regressions (including system Back and auth cancellation), four
provider and four signed-in shell regressions passed (13 total). Debug assembly
and lint passed with zero lint errors (19 existing warnings). Earlier web behavior
has live desktop/mobile acceptance and hosted Web checks passed at 53df03c.
There is no connected device or configured emulator; no native device runtime
or renewed TalkBack acceptance is claimed. Android remains unpublished and the
owner's explicit UX/release hold remains. Full native account-lifecycle and
existing export/disconnect/second-account acceptance gaps are still open.

Exact next action: keep both clients aligned for the next user-facing blocker;
complete real native UX/account acceptance on an available device before asking
for Android release approval. Do not restart the stopped screenshot review or
accepted TalkBack scope without a new request or demonstrated critical defect.

## Pixel installation — 24 October 2026

Owner requested installing the aligned Android app on their Pixel. Built the
learnerPreview variant from 12e7230 with the clean replacement project, canonical
production API and the public publishable key from the deployed web artifact.
Verified configuration without printing the key. Offline preview assembly passed.
ADB replacement install succeeded on the connected Pixel 10 Pro for the existing
preview package, preserving its data and leaving the separate store app intact.
No uninstall, data clear, owner signing-key access or Play upload occurred.

Launched German Master Preview successfully (cold launch, app process running).
Device UI hierarchy confirms direct Practise German Home, retained existing
completion state (Repeat the five questions), and Progress / Downloads / Account
without Sign in / Create account on Home. This closes install/basic launch
verification only; no complete native account lifecycle or owner UX acceptance
is claimed. The Android publication hold remains. Exact next action: owner tests
the installed preview; address demonstrated user-facing blockers on both clients.

## Navigation release blocker — 24 October 2026

Owner rejected the installed preview's missing app navigation. The earlier
practice-access patch preserved a stripped-down local host instead of the
blueprint's navigation shell; source flow alignment was not adequate UI parity.

Corrected both clients: persistent Home / Progress / Topics bottom navigation
(narrow web / Android), desktop web rail, active destination indicators, Account
in the header/rail, and Downloads within Account. Account-required pages keep
the main navigation. Topics exposes the existing B1 five-question foundations
pack without sign-in; it does not expose the full authenticated catalog or add
content. Practice remains focused, with safe Close and draft restoration.
Android shares its actual navigation component between local and signed-in
shells; Home and Topics use the same calmer card hierarchy across clients.

Verification: root generated/web/backend type checks, production build, 71
focused web regressions and 14 native UI/provider/shell regressions pass. Android
debug and learnerPreview assembly and lint pass (zero errors). Local built-bundle
browser checks at 1280px/390px pass navigation, public Topics, account prompts,
auth cancellation, draft restoration, grading and summary; no overflow/page errors.
A root npm test rerun stalled during backend tests and was stopped; do not claim
a new local full-suite pass. Hosted CI will provide the complete offline run.

The Pixel disconnected during the build. The new production-configured preview
APK is built, but replacement installation failed because no ADB device was
available. The owner was asked to reconnect/unlock the Pixel. Do not claim the
navigation fix is installed or device-accepted until it is actually verified.
Exact next action: deploy/verify web through main and check hosted CI; reconnect
the Pixel, replace-install the preview without data clearing, and verify visible
navigation on the device. Android publication/UX approval remains held.

Web rollout result: navigation commit 7cd7f47 deployed READY as
`dpl_Gj2kWehyV3WKB7tNUaq3QktPhNHA`. Live public-site checks at 1280px and
390px passed persistent navigation, Topics, contextual account requirements,
return from auth, retained draft, grading and completion. Web client/HTTP and
web build/browser CI jobs passed; backend CI was still running at this update.
Android CI exposed a stale synthetic production configuration still naming the
retired project. Updated the CI fixture to the clean project and added an
explicit retired-project rejection check; the production guard is retained.
Local positive/negative configuration checks already passed. Corrected only
line endings in the shared-shell call site; no additional runtime behavior.
The Pixel remains absent from ADB after the owner's reconnect acknowledgement;
replacement installation/device navigation verification remains pending.

## Navigation device verification completed — 24 October 2026

Owner reconnected/unlocked the Pixel 10 Pro. Replacement install of the new
production-configured preview succeeded without uninstalling or clearing data.
Physical-device UI checks passed Home / Topics / Progress navigation, public
Topics without signup, the contextual Progress account requirement while keeping
all three tabs visible, and returning Home with the existing unfinished session
still available. Left the app open on Home. These checks did not submit answers,
create an account, alter saved credentials or claim a complete native lifecycle.

A focused device visual check exposed white system-bar gutters in dark mode.
Both native hosts now draw the scaffold behind safe insets and use the shared
navigation bar's standard system insets. Final debug/preview builds, 14 focused
native tests and lint pass; the final preview was installed and the same device
navigation checks passed again. Dark system bars were visually verified. The
existing stopped screenshot campaign and accepted TalkBack scope were not
reopened; only this reported navigation defect received focused visual QA.

Hosted Web checks for 7cd7f47 passed all jobs, including backend checks, web/HTTP
integration and browser/build verification. The corrected Android CI run at
d2e3552 was still building its unsigned release-check artifact at this update;
no full hosted native pass is claimed yet. Exact next action: inspect that hosted
result and address demonstrated user-facing release blockers on both clients.
Owner UX approval and Android store publication remain separate and held.

## Owner rejects overall UI — 24 October 2026

Owner rejects the overall hard-reset UI, beyond the earlier navigation defects,
and requests a contemporary, suitable design without supplying a reference app.
Treat this as renewed visual/interaction design work within the existing feature
freeze. Passing behavior checks and earlier focused device checks do not satisfy
owner UX acceptance.

Inspected the current live signed-out Home and Topics visually. Findings include
repeated session labels/actions, weak content hierarchy, excessive empty space,
and Topics presented as a plain list inside an oversized card. Created a private,
interactive design proposal covering responsive Home/navigation, Topics, account
gates and a sample choice/feedback interaction. This is a proposal, not integrated
web/Android code or a new content pack. Browser preview verified Home-to-practice,
selection, disabled/enabled Check, and incorrect feedback. No native runtime,
production change, renewed accessibility acceptance or complete redesign is claimed.

Next action: use owner feedback on the concrete visual proposal to refine the
direction, then implement the agreed design across web and native Android in the
same slice, preserving account isolation, drafts and existing practice semantics.
The Android publication hold remains.

## Approved direction implemented mobile first — 24 October 2026

Owner accepted the concrete proposal and requested autonomous mobile-first
implementation without a phone. Implemented native Android and aligned mobile
web in the same slice. See [mobile design](docs/product/mobile-design-2026-10-24.md).
Shared generated colours, Compose typography/shapes, compact headers, calmer Home
cards, topic rows, answer choices, question progress and feedback now follow the
approved direction. Sign-in and contextual account gates use the same treatment.
Account-backed Progress has a useful empty state and the existing practice action;
destination changes reset scroll. Drafts, grading, content revisions, account
isolation and explicit attachment are preserved. M2 remains the active milestone.

Verification: offline root dependency reinstall, generated/web/backend checks,
production learner/API build and full root test run passed (198 backend, 434 web,
20 HTTP tests). After final web layout refinements, checks/build and 71 mounted
guest/account journey regressions passed again. Native final focused run passed
35 tests across seven suites, including 11 native render cases. Debug and
learnerPreview assembly and lint passed (zero errors, 19 existing warnings).
Rendered light/dark, narrow German, large text, practice, Topics, authentication
and fixture-backed Home/Progress were visually inspected. A discovered native
scroll-retention defect and web CSS spacing conflict were corrected.

Local browser verification passed the guest practice journey at 390px, German
Home at 320px and desktop layout at 1280px, with no horizontal overflow. These are
local real-component checks, not new production or live-account acceptance.
The final learnerPreview APK was separately assembled with the existing clean
production project/public key/API origin and passed the release-configuration
guard. No private credential was used. No emulator image/device was available;
no physical install, live native Auth or renewed TalkBack acceptance is claimed.
No push, deployment or store publication occurred.

Exact next action: review the built mobile preview with the owner; install it on
an available device without clearing data, complete native/live account acceptance,
then address demonstrated issues before requesting Android release approval.
Prior export/disconnect/second-account gates remain open. Keep the approved visual
direction and both clients aligned; do not restart broad design analysis.

## Mobile redesign installed — 24 October 2026

Owner requested installation on the connected Pixel 10 Pro. ADB replacement
installation of the production-configured learnerPreview APK built from 708ba9b
succeeded, without uninstalling or clearing data. The separate store package was
not replaced. Explicit launch succeeded and the preview process is running.
Device UI hierarchy confirms the new Home headline, Home / Progress / Topics
navigation and an available practice action. Left the preview open on Home.
This verifies installation/basic launch only; no new answers, account lifecycle,
owner UX acceptance or store release is claimed. Android publication remains held.

## Settings and appearance access correction — 24 October 2026

Owner reported that the redesigned app still felt restrictive because settings
and theme controls were missing. Replaced the ambiguous secondary header icon
with a visible Settings label on web/native. Language and System / Light / Dark
controls are available before sign-in; only account-backed operations remain
gated. The Settings account section explains syncing instead of claiming the
whole page needs an account. Native theme changes also update system-bar icon
contrast and feedback colours. Local theme preferences survive recreation; native
signed-out language now persists. Device appearance is separate from account
identity/practice storage; draft and explicit-attachment schemas are unchanged.

Validation: root generated/web/backend checks, production build and all 435 web
tests pass. Seventy-two focused mounted web regressions include theme persistence
and retained practice. Eleven focused native access/shell tests pass, including
theme changes across recreation with a saved draft; explicit light/dark native
render checks also pass. Debug assembly and lint pass (zero errors, 22 warnings,
including KTX suggestions and the now-unused prior account-label resource).
An initial lint process crashed internally; the stable-source rerun passed.
Local 390px browser checks confirm visible Settings, account-free controls and a
saved dark theme after reload. Production-configured preview assembly and its
configuration guard pass.

Replacement installation on the owner's Pixel succeeded without uninstalling or
clearing data. After owner unlock, device hierarchy showed the running preview
and visible Settings label. The phone auto-locked again during interaction;
do not claim a completed physical theme-toggle or native live-account journey.
No store release, web deployment, push or backend configuration change occurred.
Exact next action: owner tries Settings in the installed preview; address concrete
issues while keeping web/native aligned and the Android publication hold intact.

## Quick grammar reference restored — 24 October 2026

Owner explicitly requests the old reference menu in GM2 on both clients, overriding
the feature freeze for this bounded restoration. Restored a global Grammar entry
in the shared shell and focused practice, without sign-in. Both implementations
offer the same topic menu, content search, topic return, tables, notes, expandable
rules/examples/common mistakes and safe dismissal over the current draft.
See [reference behaviour](docs/product/grammar-reference.md).

Canonical content is `content/reference/grammar-reference.json`: 14 menu topics,
16 original tables and 151 examples. The preserved original Android source and
the imported source match. Every reference field is preserved and compared in a
JVM regression. A detected extraction encoding error was corrected before
acceptance. Web bundles this JSON; Android copies the same file into its assets.
No backend/API, published exercise revision, grading, mastery or account storage
changes. Reference lookup works offline; German reference prose is retained with
English/German interface labels. M2 remains the sole active milestone.

Validation: root generated/web/backend checks and production build pass. Full
root run passed 198 backend, 438 web and 20 HTTP tests. A subsequent account-backed
reference regression passed with 50 related mounted tests (51 total). Native
reference/content/access/shell/render tests pass across final runs, including
exact legacy-content equality, both language menus and unchanged drafts. Debug
assembly and lint pass (zero errors, 22 warnings). Native render inspection caught
and corrected cramped German header/close controls; final 320dp dark menu and
393dp adjective table renders were inspected. Local 390px browser checks pass
modal containment, table scrolling, Escape/focus return and retained selection.

The production-configured learnerPreview APK is built for owner review. The
phone was absent from ADB during this slice, so no replacement install or physical
reference journey is claimed. Web source is aligned and built but not deployed.
This unrolled-out state remains a release/acceptance gap; do not describe current
production and the installed phone app as already containing this restoration.
No push, production deployment, store upload, schema/content reset or live AI call
occurred. Exact next action: install the preview when the phone reconnects and
review the reference; obtain the applicable rollout decision for web. Android
store publication and outstanding account-lifecycle gates remain held.

## Grammar preview installed — 25 October 2026

Owner reconnected the Pixel and requested the pending installation/status check.
Replacement installation of the production-configured grammar-reference preview
built from bd73a70 succeeded without uninstalling or clearing data. Explicit
launch succeeded; device hierarchy confirmed the preview and its new Grammar
entry. The phone auto-locked during the subsequent menu interaction, so no
completed physical reference-browsing journey is claimed. Native/browser tests
and render evidence remain as recorded above. Web source is aligned and tested,
but production deployment is still outstanding; no web rollout or store release
occurred. Next: owner review of the installed reference and the applicable web
rollout decision. Android publication hold remains.


## Google and Microsoft sign-in work in progress — 25 October 2026

Owner requests Google and Outlook/Microsoft signup/login alongside existing email,
and authorizes reuse of existing provider apps. This supersedes the earlier OAuth
feature deferral for this bounded slice. Added both choices to web and native
sign-in/signup, retaining email/password and explicit guest attachment. Native
social auth uses a separate PKCE client, encrypted expiring verifier outside backup,
strict per-application code callbacks, and existing verified learner binding.
Email confirmation/reset retain their existing flow. Debug/preview callbacks are
routed to the matching host; no signing or application identity change.

Live read-only evidence: legacy Supabase has Google enabled, Azure disabled;
clean replacement has both disabled and email enabled. Existing Google Cloud
project GermanVerbMaster Auth contains a Supabase Google OAuth web client, with
its legacy callback. It needs the clean project's callback added while retaining
existing entries. Microsoft Entra and Supabase dashboard require owner sign-in.
No provider configuration, secret transfer, deployment, push or store release
was performed. Do not expose these buttons in production until setup/acceptance.

Validation so far: root generated/web/backend type checks passed before the last
OAuth-error refinement. Latest native debug/learnerPreview assembly passed;
PKCE callback validation (1 test) and native access/social UI (8 tests) passed.
The additional older NativeEntry suite failed five guest assertions; investigate
without claiming regression origin. Lint found a missing explicit exported flag
in the debug overlay; corrected but not rerun. Web provider suite passed 16/17;
it exposed OAuth cancellation being mistaken for password recovery. Recovery
intent discrimination was corrected but needs rerun, including recovery tests.
Full backend/root tests stalled and were stopped; no fresh full-suite pass.
No final visual/browser/device or live social-login acceptance is claimed.

Owner requests PC shutdown whenever user input or allowance is required. Saved
this incomplete slice before shutdown because provider-dashboard sign-in is
needed. Next: rerun focused web/recovery/native checks and lint, inspect remaining
native failures, verify responsive UI, then reuse Google app and inspect Microsoft
registration after owner sign-in. Provider changes and live account acceptance
remain unfinished. M2 and Android publication hold remain unchanged.

## Login icons and Home exits - 25 October 2026

Added recognizable Google/Microsoft vector icons on web and native Android.
Authentication/signup, confirmation resend, reset, recovery states and email-change
pages expose Home; native reauthentication exits restore the account host. Existing
safe practice close/restore and explicit guest attachment remain intact. Standing
navigation expectations are recorded in AGENTS.md.

Validation: 39 focused web tests, root type/generated checks and production build
pass. Native final focused run passed 12 tests; debug assembly and lint pass
(0 errors, 23 warnings). Two native light/dark/narrow renders were inspected; local
browser desktop/mobile sign-in icons and Home/reset navigation were checked using
mock Auth. Full backend run stalled; broader web run exposed a db-push test failure
before being stopped. No fresh full-suite pass or device/live-provider claim.
No provider activation, push, deployment or store release performed in this slice.
Prior social-provider setup and acceptance remain unfinished. Owner objected to
excessive verification/allowance consumption; stop further checks at this handoff.
Next: provider setup only when resumed; do not publish unfinished social login.

## Updated login preview installed - 25 October 2026

Owner requested installation of the latest Google/Microsoft login UI changes.
Built learnerPreview from 0d3119a with existing clean production public Auth/API
configuration; configuration guard passed. ADB replacement installation on the
connected Pixel 10 Pro succeeded without uninstalling or clearing app data.
Explicit preview launch succeeded and its process was confirmed running.
This is installation/launch evidence only. Provider activation and real social
login remain unfinished; no store app replacement, store publication or web
rollout occurred. Next: review installed UI; complete provider setup when resumed.


## Backlog reassessment - 25 October 2026

Reviewed one monorepo issue/no open PRs, legacy web's 21 issues/seven PRs/five
phase milestones, and legacy Android's empty open issue/PR inventory. All items
and GM-001 through GM-024 have proposed dispositions in
[the reassessment](docs/operations/backlog-reassessment-2026-10-25.md).
Nine overlapping epic pairs and old verb-first/commercial trajectories should be
retired or consolidated. README's obsolete 503/cutover work order was corrected.
No GitHub items, milestones, providers, permissions or deployments were changed;
no tests/builds run. Board-only drafts are unassessed because read:project was
unavailable and the connector has no Project tool. M2 remains active. Next: review
the proposed closures and issue #20 rewrite; preserve outstanding privacy/offline
acceptance rather than reopening completed bootstrap or creating 24 new issues.


## Legacy backlog retired and browser navigation repaired - 25 October 2026

Owner approved cleanup and reaffirmed a single practice product, without a
separate guest/welcome/Try mode. Optional sign-in and existing local practice
storage are preserved. Closed legacy web issues 3,4,5,6,7,8,9,11,13,14,16,18,19,20,
21,22,24,26,27,67,77 as not planned; closed PRs 64,202-207 without merging and phase
milestones 1-5. Verified no open legacy issues/PRs remain. Browser access resolved
the CLI Project-scope limitation: reviewed the old nine-backlog/13-Done-card
Product Roadmap project and closed it; settings now offer Re-open this project.
No original repository source/history or branches were deleted. Monorepo issue
20 was rewritten to remaining release-readiness work and stays open. Imported
legacy roadmap/sync documents now warn against recreating retired tasks.

Web main pages, practice and authentication now share one hash/history route
source. Navigation pushes actual browser entries; Back/Forward restores screens,
and reloading practice restores its saved answer/feedback. Question progress is
not browser history. One real Home entry is established without trapping Back at
the site boundary. OAuth/recovery parameters are left for Auth; explicit Home
cleans recovery state. Account isolation and captured email-change binding remain.
Native already had screen-aware main-page Back; auth Back now follows previous
account pages, while Home exits directly. No guest selector was introduced.

Evidence: 85 focused web journey/history tests passed; final account-binding
provider rerun passed 24. Root generated/type checks and production build passed.
Local mocked-provider browser checks confirmed practice -> Settings -> Back with
selected answer, Forward to Settings, and signup -> Back to sign-in. These are
local behavior checks, not live social login. Final native access/history run passed 10 tests; debug assembly and lint passed. No production deployment,
push, phone replacement install or store release is part of this slice.
Next: roll out the verified navigation change under applicable authorization;
finish provider configuration and remaining issue-20 acceptance. M2 and Android
publication hold are unchanged.


## Web logo Home link — 25 October 2026

Web signed-out/signed-in rail logos and the sign-in wordmark now link Home via
the existing navigation handlers, preserving practice state. Links retain the
existing appearance and provide keyboard focus. This is a web navigation
convention; native Home/close behavior is unchanged.
Validation: one focused existing draft-preservation test passed; diff whitespace
check passed. Full suites deferred to CI at owner request. No deployment or push.
Next: roll out with the pending web changes under applicable authorization.


## Simplified practice work in progress — 25 October 2026

Owner approved the simplification plan, then requested minimal implementation and
an immediate wrap-up near 15% remaining five-hour allowance. This is an incomplete
local implementation checkpoint, NOT release-ready or deployed. M2 remains active.

Implemented source: temporary signed-out browser/session and native/process
storage; explicit leave/save/discard choices; durable opt-in authentication
handoff; B1/B2 and general/work preferences; five-question new rounds; topic
selection from a shared bundle. Account preference/session contracts accept an
optional learningContext (absent means general). Backend persists that preference
in existing revisioned profile-request JSON and filters the selected catalog;
no database migration or live database operation was performed. Existing account
rounds/downloads retain their saved requests.

Added 60 original workplace exercises (30 per level), five contexts, hash-bound
AI editorial review and deterministic rubric validation; not independent human
review or proficiency certification. Shared bundle uses existing production
revisions for general practice and the new candidate identities for work.
Unpublished additive SQL/catalog is prepared; production release configuration
is unchanged. Candidate workplace attempts cannot attach to production until
separately authorized content activation. No live AI service calls.

Evidence: both TypeScript projects checked successfully; two new focused web
exit/consent tests passed after correcting the Close destination; final native
compileDebugKotlin passed. Content preparation/validation passed in isolated
PGlite. No full suite, native UI/unit suite, assembly, lint, browser/device journey,
real signup/provider acceptance, deployment, push or store release is claimed.

Release blockers / exact next work:
- Finish preserving and resuming an UNFINISHED round inside the account after
  signup. Existing attachment saves answered attempts only; temporary ungraded
  draft/position is retained separately, not converted into a resumable account
  round. Do not claim the full save/resume plan complete.
- Reconcile web/native attachment success/retry/partial-result UX and subject
  binding; native rejects unavailable revisions but lacks the polished recovery
  screen. Legacy native state lacks earlier per-question attempt records; do not
  invent those when offering its one-time save/discard choice.
- Verify browser Back/Forward/boundary handling, legacy migration, authentication
  cancellation/confirmation/recovery, process recreation and close warnings.
  Review modal focus and repeated legacy prompts; no parity acceptance yet.
- Update focused tests that deliberately assume the former fixed starter,
  persistent signed-out work and 15-question preferences; add native regressions.
- Validate selection/profile persistence and activation/replay against local
  fixtures. Review workplace ambiguity (including passive distractors), editorial
  hashes and final shared bundle before any content rollout. Simplify remaining
  fixed-B1/foundations copy and Progress presentation.

Next: complete these bounded correctness gaps, run affected checks only, prepare
activation/rollout instructions, and obtain applicable production/content rollout
authorization. Android publication hold and unfinished provider activation remain.


## Backlog narrowed to learner needs - 25 October 2026

Reassessed the old backlog against the approved simplification. Issue #20 now
keeps concrete learner-facing saving/resume, simple learning choices, content,
auth, offline/privacy and UX acceptance. Other work is explicitly Done/maintenance,
Superseded, Not planned or Deferred; minimal telemetry is deferred. Existing
reliability/privacy gates remain bounded supporting obligations. Legacy issue/PR/
board closures remain intact. No implementation, tests, deployment or publication
in this documentation/triage slice. Next implementation action remains completing
the unfinished account-round adoption/save flow recorded above.
