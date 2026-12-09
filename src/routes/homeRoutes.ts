/**
 * @file Public landing page routes.
 */

import { Request, Response, Router } from 'express';

export const homeRoutes = Router();

/**
 * GET /
 * Renders the main landing page with role-contextual navigation.
 */
homeRoutes.get('/', (_req: Request, res: Response) => {
  res.render('index', { active: 'home' });
});
