/**
 * @file Creator studio service operations for authoring quizzes and managing question banks.
 */

import { dataStore } from '../store/dataStore.js';
import { AnswerOption, Question, Quiz, User } from '../types/models.js';

/** Summary counts shown on the Creator Studio dashboard. */
export interface CreatorDashboardStats {
  quizCount: number;
  pendingCount: number;
  approvedCount: number;
}

/** Payload required to append a new multiple-choice question to a quiz. */
export interface AddQuestionInput {
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctOption: string;
}

const VALID_OPTIONS = new Set<AnswerOption>(['A', 'B', 'C', 'D']);

/**
 * Computes quiz counts authored by a specific creator.
 *
 * @param creatorId - ID of the authenticated creator.
 * @returns Total, pending, and published quiz counts.
 */
export function getCreatorDashboardStats(creatorId: number): CreatorDashboardStats {
  const authored = getQuizzesByCreator(creatorId);

  return {
    quizCount: authored.length,
    pendingCount: authored.filter((q) => q.status === 'PENDING').length,
    approvedCount: authored.filter((q) => q.status === 'APPROVED').length,
  };
}

/**
 * Lists all quizzes authored by the specified creator.
 *
 * @param creatorId - ID of the authoring user.
 * @returns Array of Quiz records.
 */
export function getQuizzesByCreator(creatorId: number): Quiz[] {
  return Array.from(dataStore.quizzes.values()).filter(
    (quiz) => quiz.creatorId === creatorId
  );
}

/**
 * Creates a new assessment in `PENDING` moderation status.
 *
 * @param title - Assessment title.
 * @param rawDuration - Requested duration in minutes (minimum 1 minute).
 * @param creatorId - Authoring user ID.
 * @returns Newly created Quiz record.
 */
export function createQuiz(title: string, rawDuration: number, creatorId: number): Quiz {
  const sanitizedTitle = title.trim() || 'Untitled Quiz';
  const duration = Math.max(1, Number.isFinite(rawDuration) ? Math.floor(rawDuration) : 15);

  const newQuiz: Quiz = {
    id: dataStore.nextQuizId(),
    title: sanitizedTitle,
    duration,
    status: 'PENDING',
    creatorId,
    createdAt: new Date(),
  };

  dataStore.quizzes.set(newQuiz.id, newQuiz);
  return newQuiz;
}

/**
 * Retrieves a quiz and verifies that the requesting user is either its owner or an Admin.
 *
 * @param quizId - Target quiz ID.
 * @param actor - Authenticated user requesting access.
 * @returns The Quiz record if found and authorized, otherwise null.
 */
export function getAuthorizedQuizForCreator(quizId: number, actor: User): Quiz | null {
  const quiz = dataStore.quizzes.get(quizId);
  if (!quiz) {
    return null;
  }

  if (actor.role !== 'ADMIN' && quiz.creatorId !== actor.id) {
    return null;
  }

  return quiz;
}

/**
 * Lists all questions associated with a specific quiz.
 *
 * @param quizId - Parent quiz ID.
 * @returns Ordered array of Question records.
 */
export function getQuestionsByQuizId(quizId: number): Question[] {
  return Array.from(dataStore.questions.values()).filter(
    (question) => question.quizId === quizId
  );
}

/**
 * Validates and appends a multiple-choice question to an existing quiz.
 *
 * @param quizId - Target quiz ID.
 * @param input - Question prompt, four options, and correct option key.
 * @returns Newly persisted Question record.
 */
export function addQuestionToQuiz(quizId: number, input: AddQuestionInput): Question {
  const normalizedCorrect = input.correctOption.trim().toUpperCase() as AnswerOption;
  const correctOption: AnswerOption = VALID_OPTIONS.has(normalizedCorrect)
    ? normalizedCorrect
    : 'A';

  const newQuestion: Question = {
    id: dataStore.nextQuestionId(),
    quizId,
    questionText: input.questionText.trim(),
    optionA: input.optionA.trim(),
    optionB: input.optionB.trim(),
    optionC: input.optionC.trim(),
    optionD: input.optionD.trim(),
    correctOption,
  };

  dataStore.questions.set(newQuestion.id, newQuestion);
  return newQuestion;
}
