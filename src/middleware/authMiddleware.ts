/**
 * @file Authentication, flash-message hydration, and role-based access control middleware.
 */

import { NextFunction, Request, Response } from 'express';
import { dataStore } from '../store/dataStore.js';
import { Role, User } from '../types/models.js';

/**
 * Populates `res.locals.currentUser` and one-time flash messages (`success`, `error`)
 * from the cookie session for every incoming request so EJS templates can render contextually.
 */
export function attachSessionContext(
  req: Request,
  res: Response,
  next: NextFunction
): void {
  const session = req.session;
  let currentUser: User | null = null;

  if (session?.userId) {
    currentUser = dataStore.users.get(session.userId) ?? null;
  }
  res.locals.currentUser = currentUser;

  if (session?.flash) {
    res.locals.success = session.flash.success ?? null;
    res.locals.error = session.flash.error ?? null;
    delete session.flash;
  } else {
    res.locals.success = null;
    res.locals.error = null;
  }

  next();
}

/**
 * Stores a one-time flash notification in the current session to survive a redirect.
 *
 * @param req - Express request containing the active session.
 * @param type - Notice category (`success` or `error`).
 * @param message - Human-readable notification text.
 */
export function setFlash(
  req: Request,
  type: 'success' | 'error',
  message: string
): void {
  if (req.session) {
    req.session.flash = {
      ...(req.session.flash ?? {}),
      [type]: message,
    };
  }
}

/**
 * Guard middleware ensuring a request comes from an authenticated user.
 * Unauthenticated requests are redirected to `/login`.
 */
export function requireAuth(
  _req: Request,
  res: Response,
  next: NextFunction
): void {
  if (!res.locals.currentUser) {
    res.redirect('/login');
    return;
  }
  next();
}

/**
 * Factory creating a role-based authorization middleware guard.
 * Redirects unauthenticated visitors to `/login` and responds with HTTP 403
 * when the authenticated user lacks one of the permitted roles.
 *
 * @param allowedRoles - One or more roles permitted to access the route.
 */
export function requireRole(...allowedRoles: Role[]) {
  return (_req: Request, res: Response, next: NextFunction): void => {
    const currentUser = res.locals.currentUser as User | null;
    if (!currentUser) {
      res.redirect('/login');
      return;
    }

    if (!allowedRoles.includes(currentUser.role)) {
      res.status(403).render('error', { active: 'home' });
      return;
    }

    next();
  };
}
