/**
 * @file Participant routes for browsing published assessments, sitting timed exams, and viewing transcripts.
 */

import { Request, Response, Router } from 'express';
import { requireAuth } from '../middleware/authMiddleware.js';
import {
  getApprovedQuizForAttempt,
  getParticipantHistory,
  gradeAndRecordAttempt,
  listApprovedQuizzes,
} from '../services/participantService.js';
import { dataStore } from '../store/dataStore.js';
import { User } from '../types/models.js';

export const participantRoutes = Router();

// All participant routes require an authenticated session.
participantRoutes.use(requireAuth);

/**
 * GET /quizzes
 * Lists all published (APPROVED) assessments available in the Exam Hall.
 */
participantRoutes.get('/quizzes', (_req: Request, res: Response) => {
  res.render('participant/quiz-list', {
    active: 'quizzes',
    quizzes: listApprovedQuizzes(),
  });
});

/**
 * GET /quizzes/:id/take
 * Opens the timed exam room for an approved quiz that contains at least one question.
 */
participantRoutes.get('/quizzes/:id/take', (req: Request, res: Response) => {
  const quizId = Number(req.params.id);
  const quiz = getApprovedQuizForAttempt(quizId);

  if (!quiz) {
    res.redirect('/quizzes');
    return;
  }

  res.render('participant/take-quiz', {
    active: 'quizzes',
    quiz,
  });
});

/**
 * POST /quizzes/:id/submit
 * Grades the participant's submitted answers, stores the attempt, and displays the scorecard.
 */
participantRoutes.post('/quizzes/:id/submit', (req: Request, res: Response) => {
  const quizId = Number(req.params.id);
  const quiz = dataStore.quizzes.get(quizId);
  const user = res.locals.currentUser as User;

  if (!quiz || quiz.status !== 'APPROVED') {
    res.redirect('/quizzes');
    return;
  }

  const result = gradeAndRecordAttempt(
    quiz,
    user.id,
    req.body as Record<string, unknown>
  );

  res.render('participant/quiz-result', {
    active: 'quizzes',
    quiz,
    score: result.score,
    totalQuestions: result.totalQuestions,
  });
});

/**
 * GET /participant/history
 * Renders the authenticated participant's historical exam score transcript.
 */
participantRoutes.get('/participant/history', (_req: Request, res: Response) => {
  const user = res.locals.currentUser as User;
  res.render('participant/history', {
    active: 'history',
    results: getParticipantHistory(user.id),
  });
});
