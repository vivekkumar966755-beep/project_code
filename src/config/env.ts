/**
 * @file Centralized application configuration and environment defaults.
 */

import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

/**
 * Resolves the project root directory reliably whether executed directly
 * from `src/` (via tsx) or compiled output in `dist/src/`.
 */
function resolveRootDir(): string {
  const candidates = [
    process.cwd(),
    path.resolve(__dirname, '..', '..'),
    path.resolve(__dirname, '..', '..', '..'),
  ];

  for (const dir of candidates) {
    if (fs.existsSync(path.join(dir, 'views'))) {
      return dir;
    }
  }

  return process.cwd();
}

/** Root directory of the Express preview project. */
export const ROOT_DIR = resolveRootDir();

/**
 * Runtime server, security, and bootstrap configuration constants.
 * Server port is fixed to 3000 to align with the reverse proxy routing rules.
 */
export const APP_CONFIG = {
  port: 3000,
  host: '0.0.0.0',
  viewsDir: path.join(ROOT_DIR, 'views'),
  publicDir: path.join(ROOT_DIR, 'public'),
  session: {
    cookieName: 'apex_quiz_session',
    secret: process.env.SESSION_SECRET || 'apex-quiz-secret-key-development',
    maxAgeMs: 24 * 60 * 60 * 1000,
  },
  security: {
    bcryptSaltRounds: 10,
    minPasswordLength: 6,
  },
  seedAdmin: {
    name: process.env.APP_ADMIN_NAME || 'Platform Admin',
    email: process.env.APP_ADMIN_EMAIL || 'admin@quizplatform.local',
    password: process.env.APP_ADMIN_PASSWORD || 'Admin@123',
  },
} as const;
