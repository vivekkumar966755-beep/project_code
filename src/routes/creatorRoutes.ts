/**
 * @file Creator studio routes for authoring assessments and building question banks.
 */

import { Request, Response, Router } from 'express';
import { requireRole, setFlash } from '../middleware/authMiddleware.js';
import {
  addQuestionToQuiz,
  createQuiz,
  getAuthorizedQuizForCreator,
  getCreatorDashboardStats,
  getQuestionsByQuizId,
  getQuizzesByCreator,
} from '../services/creatorService.js';
import { User } from '../types/models.js';

export const creatorRoutes = Router();

// Both CREATOR and ADMIN roles can access the Creator Studio.
creatorRoutes.use(requireRole('CREATOR', 'ADMIN'));

/**
 * GET /creator/dashboard
 * Renders the Creator Studio overview with authored quiz metrics.
 */
creatorRoutes.get('/dashboard', (_req: Request, res: Response) => {
  const creator = res.locals.currentUser as User;
  const stats = getCreatorDashboardStats(creator.id);

  res.render('creator/dashboard', {
    active: 'creator',
    ...stats,
  });
});

/**
 * GET /creator/quizzes | GET /creator/my-quizzes
 * Lists all quizzes authored by the current creator.
 */
creatorRoutes.get(['/quizzes', '/my-quizzes'], (_req: Request, res: Response) => {
  const creator = res.locals.currentUser as User;
  res.render('creator/my-quizzes', {
    active: 'creator',
    quizzes: getQuizzesByCreator(creator.id),
  });
});

/**
 * GET /creator/quizzes/create
 * Renders the new assessment authoring form.
 */
creatorRoutes.get('/quizzes/create', (_req: Request, res: Response) => {
  res.render('creator/create-quiz', { active: 'creator' });
});

/**
 * POST /creator/quizzes/create
 * Persists a new quiz in PENDING status and redirects to its question builder.
 */
creatorRoutes.post('/quizzes/create', (req: Request, res: Response) => {
  const creator = res.locals.currentUser as User;
  const { title = '', duration = '15' } = req.body as {
    title?: string;
    duration?: string;
  };

  const newQuiz = createQuiz(title, Number(duration), creator.id);
  res.redirect(`/creator/quizzes/${newQuiz.id}/add-questions`);
});

/**
 * GET /creator/quizzes/:quizId/add-questions
 * Displays the question builder form and existing questions for an authored quiz.
 */
creatorRoutes.get('/quizzes/:quizId/add-questions', (req: Request, res: Response) => {
  const creator = res.locals.currentUser as User;
  const quizId = Number(req.params.quizId);
  const quiz = getAuthorizedQuizForCreator(quizId, creator);

  if (!quiz) {
    res.redirect('/creator/quizzes');
    return;
  }

  res.render('creator/add-question', {
    active: 'creator',
    quiz,
    questions: getQuestionsByQuizId(quizId),
  });
});

/**
 * POST /creator/quizzes/:quizId/add-questions
 * Appends a new multiple-choice question to an authored quiz.
 */
creatorRoutes.post('/quizzes/:quizId/add-questions', (req: Request, res: Response) => {
  const creator = res.locals.currentUser as User;
  const quizId = Number(req.params.quizId);
  const quiz = getAuthorizedQuizForCreator(quizId, creator);

  if (!quiz) {
    res.redirect('/creator/quizzes');
    return;
  }

  const {
    questionText = '',
    optionA = '',
    optionB = '',
    optionC = '',
    optionD = '',
    correctoption = 'A',
  } = req.body as Record<string, string>;

  if (!questionText.trim() || !optionA.trim() || !optionB.trim() || !optionC.trim() || !optionD.trim()) {
    setFlash(req, 'error', 'All question and option fields are required.');
    res.redirect(`/creator/quizzes/${quizId}/add-questions`);
    return;
  }

  addQuestionToQuiz(quizId, {
    questionText,
    optionA,
    optionB,
    optionC,
    optionD,
    correctOption: correctoption,
  });

  setFlash(req, 'success', 'Question added.');
  res.redirect(`/creator/quizzes/${quizId}/add-questions`);
});
