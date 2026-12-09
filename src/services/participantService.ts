/**
 * @file Participant exam hall service operations: browsing, sitting exams, grading, and history.
 */

import { dataStore } from '../store/dataStore.js';
import {
  Quiz,
  QuizWithCreator,
  QuizWithQuestions,
  Result,
  ResultView,
} from '../types/models.js';
import { formatDate } from '../utils/dateFormatter.js';

/**
 * Retrieves all `APPROVED` quizzes enriched with creator details for the Exam Hall.
 *
 * @returns Array of published quizzes ready to be taken.
 */
export function listApprovedQuizzes(): QuizWithCreator[] {
  return Array.from(dataStore.quizzes.values())
    .filter((quiz) => quiz.status === 'APPROVED')
    .map((quiz) => ({
      ...quiz,
      creator: dataStore.users.get(quiz.creatorId) ?? null,
    }));
}

/**
 * Retrieves an approved quiz along with its questions.
 * Returns null if the quiz does not exist, is not approved, or has no questions.
 *
 * @param quizId - Target quiz ID.
 * @returns Quiz with embedded questions, or null if unavailable for sitting.
 */
export function getApprovedQuizForAttempt(quizId: number): QuizWithQuestions | null {
  const quiz = dataStore.quizzes.get(quizId);
  if (!quiz || quiz.status !== 'APPROVED') {
    return null;
  }

  const quizQuestions = Array.from(dataStore.questions.values()).filter(
    (question) => question.quizId === quizId
  );

  if (quizQuestions.length === 0) {
    return null;
  }

  return {
    ...quiz,
    questions: quizQuestions,
  };
}

/**
 * Grades a participant's submitted answers against the stored answer key and
 * persists the scored attempt in the result store.
 *
 * @param quiz - Target quiz metadata.
 * @param participantId - ID of the participant taking the quiz.
 * @param formPayload - Raw form key-value map (`question_<id>` -> option letter).
 * @returns Graded Result record, or null if quiz is missing.
 */
export function gradeAndRecordAttempt(
  quiz: Quiz,
  participantId: number,
  formPayload: Record<string, unknown>
): Result {
  const quizQuestions = Array.from(dataStore.questions.values()).filter(
    (question) => question.quizId === quiz.id
  );

  let score = 0;
  for (const question of quizQuestions) {
    const rawSelection = formPayload[`question_${question.id}`];
    if (
      typeof rawSelection === 'string' &&
      rawSelection.trim().toUpperCase() === question.correctOption
    ) {
      score += 1;
    }
  }

  const result: Result = {
    id: dataStore.nextResultId(),
    participantId,
    quizId: quiz.id,
    score,
    totalQuestions: quizQuestions.length,
    takenAt: new Date(),
  };

  dataStore.results.set(result.id, result);
  return result;
}

/**
 * Retrieves a participant's historical exam attempts ordered most-recent first.
 *
 * @param participantId - ID of the participant.
 * @returns Array of formatted ResultView records.
 */
export function getParticipantHistory(participantId: number): ResultView[] {
  return Array.from(dataStore.results.values())
    .filter((result) => result.participantId === participantId)
    .sort((a, b) => b.takenAt.getTime() - a.takenAt.getTime())
    .map((result) => ({
      ...result,
      quiz: dataStore.quizzes.get(result.quizId) ?? null,
      formattedDate: formatDate(result.takenAt),
    }));
}
