export function getNextUnansweredIndex(questions, answersByQuestionId) {
  return questions.findIndex(({ questionId }) => !Object.hasOwn(answersByQuestionId, questionId));
}
