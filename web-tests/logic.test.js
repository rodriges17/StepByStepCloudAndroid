import { test } from 'node:test';
import assert from 'node:assert/strict';
import { cleanTags, timeLabel, filterFigures, ABLoop, validateDraft } from '../app/src/main/assets/logic.js';

test('search combines filters and sorts learning progression', () => {
  const figures = [
    { title: 'Ocho', description: 'Drehung', status: 'Am Üben', tags: ['Anfänger'], createdAt: 2 },
    { title: 'Caracol', description: '', status: 'Sitzt', tags: ['Drehung'], createdAt: 3 },
    { title: 'Sombrero', description: '', status: 'Neu', tags: [], createdAt: 1 }
  ];
  assert.deepEqual(filterFigures(figures, { query: 'CH', status: 'Am Üben', tag: 'Anfänger' }).map(f => f.title), ['Ocho']);
  assert.deepEqual(filterFigures(figures, { sort: 'status' }).map(f => f.title), ['Sombrero', 'Ocho', 'Caracol']);
  assert.deepEqual(filterFigures(figures, { sort: 'name' }).map(f => f.title), ['Caracol', 'Ocho', 'Sombrero']);
});
test('figure search matches only titles and combines with tag and learning status filters', () => {
  const figures = [
    { title: 'Triplettes', description: '', tags: ['Salsa', 'Pasito'], status: 'Am Üben', createdAt: 4 },
    { title: 'Styling Schultern + Hüften', description: 'Mit Schulterbewegung', tags: ['Salsa', 'Pasito'], status: 'Am Üben', createdAt: 3 },
    { title: 'Italiana', description: '', tags: ['Salsa', 'Figur'], status: 'Am Üben', createdAt: 2 },
    { title: 'Sombrero mit Mambo', description: '', tags: ['Salsa', 'Figur'], status: 'Am Üben', createdAt: 1 },
    { title: 'Mit Drehung', description: '', tags: ['Salsa'], status: 'Neu', createdAt: 0 },
  ];
  assert.deepEqual(filterFigures(figures, { query: ' IT ', tag: 'Salsa', status: 'Am Üben' }).map(figure => figure.title),
    ['Italiana', 'Sombrero mit Mambo']);
  assert.deepEqual(filterFigures(figures, { tag: 'Pasito', status: 'Am Üben' }).map(figure => figure.title),
    ['Triplettes', 'Styling Schultern + Hüften']);
});
test('tag parsing and duration labels handle empty, duplicate and invalid values', () => {
  assert.deepEqual(cleanTags(' neu, Drehung, neu, , '), ['neu', 'Drehung']);
  assert.equal(timeLabel(65.9), '1:05'); assert.equal(timeLabel(Infinity), '0:00'); assert.equal(timeLabel(-10), '0:00');
});
test('AB marks enforce order, reset B after A and repeat at exact end', () => {
  const loop = new ABLoop(); loop.setA(2); loop.setB(1); assert.equal(loop.b, null);
  loop.setB(5); assert.equal(loop.target(4.99), null); assert.equal(loop.target(5), 2); assert.equal(loop.target(4, true), 2);
  loop.setA(3); assert.equal(loop.b, null); loop.clear(); assert.equal(loop.target(10, true), null);
});
test('saving requires a title, nonempty confirmed media and unique draft IDs', () => {
  const draft = { id: 'a', blob: new Blob(['video']), duration: 1, confirmed: true };
  assert.doesNotThrow(() => validateDraft('Ocho', [draft]));
  assert.throws(() => validateDraft('', [draft])); assert.throws(() => validateDraft('Ocho', []));
  assert.throws(() => validateDraft('Ocho', [{ ...draft, confirmed: false }]));
  assert.throws(() => validateDraft('Ocho', [draft, draft]));
  assert.throws(() => validateDraft('Ocho', [{ ...draft, duration: Infinity }]));
});
