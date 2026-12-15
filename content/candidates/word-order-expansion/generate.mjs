import assert from "node:assert/strict";
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { patterns } from "./patterns.mjs";

const read = (path) => JSON.parse(readFileSync(new URL(path, import.meta.url), "utf8"));
const pilotIndex = read("../word-order-pilot/family-index.json");
const pilot = {
  B1: read("../word-order-pilot/packs/b1-word-order-pilot.json"),
  B2: read("../word-order-pilot/packs/b2-word-order-pilot.json"),
};
const levels = ["B1", "B2"];
const packSize = 90;
const check = process.argv.includes("--check");
const destination = new URL("./packs/", import.meta.url);
const normalized = (text) => text.replace(/\s+/gu, " ").trim().normalize("NFC");
const answerText = (exercise, answer) => normalized(answer.tokenIds
  .map((id) => exercise.tokens.find((token) => token.id === id).text).join(" "));
const seen = new Set();
const index = [];

for (const pack of [...Object.values(pilot), read("../b2-word-order/b2-word-order.json")]) {
  for (const { exercise } of pack.session.questions) {
    const rubric = pack.rubrics.find((item) => item.exerciseId === exercise.id);
    seen.add(answerText(exercise, rubric.acceptedAnswers[0]));
  }
}

function write(path, data) {
  const file = new URL(path, import.meta.url);
  const output = JSON.stringify(data, null, 2)
    .replace(/\{\n\s+"id": "(t\d+)",\n\s+"text": ("(?:[^"\\]|\\.)*")\n\s+\}/gu, '{ "id": "$1", "text": $2 }')
    .replace(/"tokenIds": \[\s*("t\d+"(?:,\s*"t\d+")*)\s*\]/gu, (_, ids) => `"tokenIds": [${ids.replace(/\s+/gu, " ")}]`) + "\n";
  if (check) assert.equal(readFileSync(file, "utf8").replace(/\r\n/gu, "\n"), output, `Stale output: ${path}`);
  else writeFileSync(file, output);
}

function variants(pattern) {
  const [sentence, bankA, bankB, alternative] = pattern.split("::");
  const numberOfChips = sentence.split("|").length;
  const standard = Array.from({ length: numberOfChips }, (_, index) => index + 1);
  const orders = [standard];
  if (alternative) {
    const order = alternative.split(" ").map(Number);
    assert.deepEqual(order.slice().sort((a, b) => a - b), standard, pattern);
    assert.equal(order[0], 1, "The alternative must retain the required opening chip");
    orders.push(order);
  }
  return bankA.split("~").flatMap((a) => bankB.split("~").map((b) => ({
    chunks: sentence.replaceAll("{a}", a).replaceAll("{b}", b).split("|"),
    orders,
  })));
}

function shuffle(items, seed) {
  const result = items.slice();
  for (let i = result.length - 1; i > 0; i--) {
    seed = (Math.imul(seed, 1664525) + 1013904223) >>> 0;
    const j = seed % (i + 1);
    [result[i], result[j]] = [result[j], result[i]];
  }
  return result;
}

if (!check) mkdirSync(destination, { recursive: true });

for (const level of levels) {
  const entries = [];
  const id = (kind, ordinal) => `${level.toLowerCase()}800000-0000-4000-8000-${String(kind * 1000 + ordinal).padStart(12, "0")}`;
  assert.equal(patterns[level].length, 12);
  for (const [family, first, second] of patterns[level]) {
    const existing = pilotIndex.filter((entry) => entry.level === level && entry.family === family);
    assert.ok(existing.length >= 2 && existing.length <= 3, `Unknown pilot family: ${family}`);
    const example = pilot[level].session.questions.find(({ exercise }) => exercise.id === existing[0].exerciseId).exercise;
    const model = pilot[level].rubrics.find((rubric) => rubric.exerciseId === example.id);
    const firstPattern = variants(first);
    const secondPattern = variants(second);
    const expanded = firstPattern.flatMap((candidate, i) => [candidate, secondPattern[i]]);
    for (const { chunks, orders } of expanded.slice(0, 25 - existing.length)) {
      assert.equal(new Set(chunks).size, chunks.length, "Duplicated chip labels");
      assert.match(chunks[0], /^[A-ZÄÖÜ]/u);
      assert.match(chunks.at(-1), /[.!?]$/u);
      const sentence = normalized(chunks.join(" "));
      assert.ok(!seen.has(sentence), `Duplicate sentence: ${sentence}`);
      seen.add(sentence);
      const ordinal = entries.length + 1;
      const exerciseId = id(1, ordinal);
      const acceptedAnswers = orders.map((order) => ({
        type: "word_order",
        tokenIds: order.map((position) => `t${position}`),
      }));
      const tokens = chunks.map((text, i) => ({ id: `t${i + 1}`, text }));
      const shuffled = shuffle(tokens, ordinal * (level === "B1" ? 4153 : 7919));
      if (acceptedAnswers.some((answer) => answer.tokenIds.join() === shuffled.map((token) => token.id).join())) {
        shuffled.push(shuffled.shift());
      }
      const opening = chunks[0].replace(/[,.!?]$/u, "");
      const exercise = {
        type: "word_order", schemaVersion: 1, id: exerciseId, revision: 2,
        targetId: id(3, ordinal),
        prompt: `Beginne mit „${opening}“.`,
        instruction: { de: `Beginne mit „${opening}“.`, en: `Begin with “${opening}”.` },
        hint: example.hint,
        tokens: shuffled,
      };
      for (const answer of acceptedAnswers) {
        assert.match(answerText(exercise, answer), /[.!?]$/u, "Keep sentence-ending punctuation at the end");
      }
      entries.push({
        question: { id: id(2, ordinal), exercise },
        rubric: { exerciseId, exerciseRevision: exercise.revision, explanation: model.explanation, acceptedAnswers, normalizationVersion: model.normalizationVersion },
      });
      index.push({ exerciseId, level, family });
    }
  }
  assert.equal(entries.length, 270);
  for (let start = 0; start < entries.length; start += packSize) {
    const ordinal = start / packSize + 1;
    const batch = entries.slice(start, start + packSize);
    write(`./packs/${level.toLowerCase()}-word-order-expansion-${ordinal}.json`, {
      level, learningContext: "general", topicId: id(4, 1),
      title: pilot[level].title,
      session: {
        apiVersion: "v2", id: id(5, ordinal), contentReleaseId: id(7, ordinal),
        questions: batch.map(({ question }) => question),
      },
      rubrics: batch.map(({ rubric }) => rubric),
      suggestions: {},
    });
  }
}

write("./family-index.json", index);
console.log(`${check ? "Verified" : "Generated"} 540 questions, 25 per family including the pilot.`);
