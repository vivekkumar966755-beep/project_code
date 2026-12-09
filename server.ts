/**
 * @file Application entry point for the Apex Quiz Express preview server.
 *
 * Configures EJS view rendering, static asset serving, cookie-session storage,
 * role-based route modules, centralized error handlers, and initial seed data.
 */

import express from 'express';
import cookieSession from 'cookie-session';
import { APP_CONFIG } from './src/config/env.js';
import { dataStore } from './src/store/dataStore.js';
import { attachSessionContext } from './src/middleware/authMiddleware.js';
import { globalErrorHandler, notFoundHandler } from './src/middleware/errorMiddleware.js';
import { homeRoutes } from './src/routes/homeRoutes.js';
import { authRoutes } from './src/routes/authRoutes.js';
import { adminRoutes } from './src/routes/adminRoutes.js';
import { creatorRoutes } from './src/routes/creatorRoutes.js';
import { participantRoutes } from './src/routes/participantRoutes.js';

const app = express();

// 1. View Engine & Static Assets
app.set('view engine', 'ejs');
app.set('views', APP_CONFIG.viewsDir);
app.use(express.static(APP_CONFIG.publicDir));

// 2. Request Body Parsing
app.use(express.urlencoded({ extended: true }));
app.use(express.json());

// 3. Session Management
app.use(
  cookieSession({
    name: APP_CONFIG.session.cookieName,
    keys: [APP_CONFIG.session.secret],
    maxAge: APP_CONFIG.session.maxAgeMs,
  }) as unknown as express.RequestHandler
);

// 4. Hydrate Template Locals (currentUser & one-time flash notices)
app.use(attachSessionContext);

// 5. Seed Default Accounts & Sample Assessment
dataStore.seedInitialData();

// 6. Mount Feature Routers
app.use('/', homeRoutes);
app.use('/', authRoutes);
app.use('/admin', adminRoutes);
app.use('/creator', creatorRoutes);
app.use('/', participantRoutes);

// 7. Error Handling Fallbacks
app.use(notFoundHandler);
app.use(globalErrorHandler);

// 8. Start HTTP Listener
app.listen(APP_CONFIG.port, APP_CONFIG.host, () => {
  console.log(`Apex Quiz server running at http://${APP_CONFIG.host}:${APP_CONFIG.port}`);
});
