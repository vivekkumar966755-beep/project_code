/**
 * @file Administrator routes for dashboard telemetry, user directory management, and quiz moderation.
 */

import { Request, Response, Router } from 'express';
import { requireRole, setFlash } from '../middleware/authMiddleware.js';
import {
  deleteUserById,
  getAdminDashboardStats,
  listAllQuizzesWithCreator,
  listAllUsers,
  updateQuizStatus,
} from '../services/adminService.js';

export const adminRoutes = Router();

// Enforce ADMIN role across all routes mounted under /admin.
adminRoutes.use(requireRole('ADMIN'));

/**
 * GET /admin | GET /admin/dashboard
 * Renders the Administrator Control Room with aggregate metrics.
 */
adminRoutes.get(['/', '/dashboard'], (_req: Request, res: Response) => {
  const stats = getAdminDashboardStats();
  res.render('admin/dashboard', {
    active: 'admin',
    ...stats,
  });
});

/**
 * GET /admin/users
 * Displays the full directory of platform users.
 */
adminRoutes.get('/users', (_req: Request, res: Response) => {
  res.render('admin/users', {
    active: 'admin',
    users: listAllUsers(),
  });
});

/**
 * POST /admin/users/delete/:id
 * Deletes a user account unless it is the last remaining administrator.
 */
adminRoutes.post('/users/delete/:id', (req: Request, res: Response) => {
  const userId = Number(req.params.id);
  const outcome = deleteUserById(userId);

  if (outcome.deleted) {
    setFlash(req, 'success', 'User removed.');
  } else if (outcome.reason !== 'User not found.') {
    setFlash(req, 'error', outcome.reason);
  }

  res.redirect('/admin/users');
});

/**
 * GET /admin/quizzes
 * Lists all submitted quizzes across all creators for moderation review.
 */
adminRoutes.get('/quizzes', (_req: Request, res: Response) => {
  res.render('admin/quizzes', {
    active: 'admin',
    quizzes: listAllQuizzesWithCreator(),
  });
});

/**
 * POST /admin/quizzes/approve/:id
 * Marks a quiz as APPROVED so it appears in the participant Exam Hall.
 */
adminRoutes.post('/quizzes/approve/:id', (req: Request, res: Response) => {
  const quizId = Number(req.params.id);
  if (updateQuizStatus(quizId, 'APPROVED')) {
    setFlash(req, 'success', 'Quiz approved and published.');
  }
  res.redirect('/admin/quizzes');
});

/**
 * POST /admin/quizzes/reject/:id
 * Marks a quiz as REJECTED to keep it out of the public Exam Hall.
 */
adminRoutes.post('/quizzes/reject/:id', (req: Request, res: Response) => {
  const quizId = Number(req.params.id);
  if (updateQuizStatus(quizId, 'REJECTED')) {
    setFlash(req, 'success', 'Quiz rejected.');
  }
  res.redirect('/admin/quizzes');
});
