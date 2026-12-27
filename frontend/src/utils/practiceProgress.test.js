import test from "node:test";
import assert from "node:assert/strict";
import { getNextUnansweredIndex } from "./practiceProgress.js";

const questions = [{ questionId: 10 }, { questionId: 20 }, { questionId: 30 }];

test("a new session starts with its first assigned question", () => {
  assert.equal(getNextUnansweredIndex(questions, {}), 0);
});

test("a resumed session finds the unanswered gap and skips later saved answers", () => {
  assert.equal(getNextUnansweredIndex(questions, { 10: { score: 0 }, 30: { score: 80 } }), 1);
});

test("a fully answered session does not submit an answer again", () => {
  const saved = { 10: { score: 0 }, 20: { score: null }, 30: { score: 80 } };
  assert.equal(getNextUnansweredIndex(questions, saved), -1);
});
