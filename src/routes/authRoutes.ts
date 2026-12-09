/**
 * @file Authentication routes for login, self-registration, and logout.
 */

import { Request, Response, Router } from 'express';
import { setFlash } from '../middleware/authMiddleware.js';
import { authenticateUser, registerUser } from '../services/authService.js';

export const authRoutes = Router();

/**
 * GET /login
 * Renders the sign-in form, or redirects already-authenticated users to the Exam Hall.
 */
authRoutes.get('/login', (req: Request, res: Response) => {
  if (res.locals.currentUser) {
    res.redirect('/quizzes');
    return;
  }

  const error = req.query.error ? 'Invalid email or password.' : null;
  const logout = Boolean(req.query.logout);
  res.render('auth/login', { error, logout });
});

/**
 * POST /login
 * Authenticates credentials and redirects users to their role-specific workspace.
 */
authRoutes.post('/login', (req: Request, res: Response) => {
  const { username, password } = req.body as {
    username?: string;
    password?: string;
  };

  const user = authenticateUser(username ?? '', password ?? '');
  if (!user) {
    res.redirect('/login?error=true');
    return;
  }

  if (req.session) {
    req.session.userId = user.id;
  }

  if (user.role === 'ADMIN') {
    res.redirect('/admin/dashboard');
  } else if (user.role === 'CREATOR') {
    res.redirect('/creator/dashboard');
  } else {
    res.redirect('/quizzes');
  }
});

/**
 * GET /register
 * Renders the account registration page for new Participants or Creators.
 */
authRoutes.get('/register', (_req: Request, res: Response) => {
  if (res.locals.currentUser) {
    res.redirect('/quizzes');
    return;
  }
  res.render('auth/register', { user: null });
});

/**
 * POST /register
 * Validates and creates a new user account, then redirects to login with a confirmation notice.
 */
authRoutes.post('/register', (req: Request, res: Response) => {
  const { name = '', email = '', password = '', role = 'PARTICIPANT' } = req.body as {
    name?: string;
    email?: string;
    password?: string;
    role?: string;
  };

  const result = registerUser({ name, email, password, role });
  if (!result.ok) {
    res.render('auth/register', {
      error: result.error,
      user: { name: name.trim(), email: email.trim().toLowerCase(), role },
    });
    return;
  }

  setFlash(req, 'success', 'Account created. Sign in to continue.');
  res.redirect('/login');
});

/**
 * POST /logout
 * Clears the active cookie session and returns the user to the login screen.
 */
authRoutes.post('/logout', (req: Request, res: Response) => {
  req.session = null;
  res.redirect('/login?logout=true');
});
