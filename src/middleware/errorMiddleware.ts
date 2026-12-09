/**
 * @file Express 404 Not Found and 500 Internal Server Error middleware handlers.
 */

import { NextFunction, Request, Response } from 'express';

/**
 * Catch-all handler for unmatched routes; renders the standard error view with HTTP 404.
 */
export function notFoundHandler(_req: Request, res: Response): void {
  res.status(404).render('error', { active: 'home' });
}

/**
 * Centralized Express error-handling middleware; logs unexpected errors server-side
 * and renders a safe, non-leaking error page with HTTP 500.
 */
export function globalErrorHandler(
  err: Error,
  _req: Request,
  res: Response,
  _next: NextFunction
): void {
  console.error('[Server Error]', err);
  res.status(500).render('error', { active: 'home' });
}
