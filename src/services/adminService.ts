/**
 * @file Administrative service operations for platform metrics, user management, and quiz moderation.
 */

import { dataStore } from '../store/dataStore.js';
import { QuizStatus, QuizWithCreator, User } from '../types/models.js';

/** Aggregated summary metrics displayed on the Admin Control Room dashboard. */
export interface AdminDashboardStats {
  userCount: number;
  pendingCount: number;
  approvedCount: number;
  resultCount: number;
}

/** Outcome of attempting to delete a user account. */
export type DeleteUserOutcome =
  | { deleted: true }
  | { deleted: false; reason: string };

/**
 * Computes live platform statistics for the administrator dashboard.
 *
 * @returns Counts of total users, pending quizzes, approved quizzes, and exam attempts.
 */
export function getAdminDashboardStats(): AdminDashboardStats {
  const allQuizzes = Array.from(dataStore.quizzes.values());

  return {
    userCount: dataStore.users.size,
    pendingCount: allQuizzes.filter((q) => q.status === 'PENDING').length,
    approvedCount: allQuizzes.filter((q) => q.status === 'APPROVED').length,
    resultCount: dataStore.results.size,
  };
}

/**
 * Retrieves all registered users sorted by creation order.
 *
 * @returns Array of User records.
 */
export function listAllUsers(): User[] {
  return Array.from(dataStore.users.values());
}

/**
 * Removes a user by ID while enforcing the invariant that the last remaining
 * administrator account cannot be deleted.
 *
 * @param userId - Target user identifier.
 * @returns Result indicating whether deletion succeeded or was blocked.
 */
export function deleteUserById(userId: number): DeleteUserOutcome {
  const targetUser = dataStore.users.get(userId);
  if (!targetUser) {
    return { deleted: false, reason: 'User not found.' };
  }

  if (targetUser.role === 'ADMIN') {
    const adminCount = Array.from(dataStore.users.values()).filter(
      (u) => u.role === 'ADMIN'
    ).length;

    if (adminCount <= 1) {
      return { deleted: false, reason: 'The last admin account cannot be deleted.' };
    }
  }

  dataStore.users.delete(userId);
  return { deleted: true };
}

/**
 * Retrieves all submitted quizzes enriched with their author details for moderation.
 *
 * @returns Array of quizzes paired with their Creator user object.
 */
export function listAllQuizzesWithCreator(): QuizWithCreator[] {
  return Array.from(dataStore.quizzes.values()).map((quiz) => ({
    ...quiz,
    creator: dataStore.users.get(quiz.creatorId) ?? null,
  }));
}

/**
 * Updates the moderation status (`APPROVED` or `REJECTED`) of a quiz.
 *
 * @param quizId - Target quiz identifier.
 * @param status - New moderation status.
 * @returns True if the quiz existed and was updated, false otherwise.
 */
export function updateQuizStatus(quizId: number, status: QuizStatus): boolean {
  const quiz = dataStore.quizzes.get(quizId);
  if (!quiz) {
    return false;
  }
  quiz.status = status;
  return true;
}
