/**
 * @file Domain models, view DTOs, and session augmentation types for Apex Quiz.
 */

/**
 * Supported role-based access control (RBAC) roles across the platform.
 */
export type Role = 'ADMIN' | 'CREATOR' | 'PARTICIPANT';

/**
 * Moderation lifecycle status for authored quizzes.
 */
export type QuizStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

/**
 * Valid multiple-choice option keys for quiz questions.
 */
export type AnswerOption = 'A' | 'B' | 'C' | 'D';

/**
 * Represents a registered user account in the system.
 */
export interface User {
  id: number;
  name: string;
  email: string;
  passwordHash: string;
  role: Role;
  createdAt: Date;
}

/**
 * Represents a single multiple-choice question belonging to a quiz.
 */
export interface Question {
  id: number;
  quizId: number;
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctOption: AnswerOption;
}

/**
 * Represents an assessment entity authored by a Creator and moderated by an Admin.
 */
export interface Quiz {
  id: number;
  title: string;
  /** Time limit for completing the quiz, in minutes. */
  duration: number;
  status: QuizStatus;
  creatorId: number;
  createdAt: Date;
}

/**
 * Represents a graded participant submission for a published quiz.
 */
export interface Result {
  id: number;
  participantId: number;
  quizId: number;
  score: number;
  totalQuestions: number;
  takenAt: Date;
}

/**
 * Quiz projection enriched with its authoring user for catalog and admin views.
 */
export interface QuizWithCreator extends Quiz {
  creator: User | null;
}

/**
 * Quiz projection enriched with its ordered list of questions for the exam room.
 */
export interface QuizWithQuestions extends Quiz {
  questions: Question[];
}

/**
 * Result projection enriched with quiz metadata and a human-readable timestamp.
 */
export interface ResultView extends Result {
  quiz: Quiz | null;
  formattedDate: string;
}

/**
 * One-time flash messages stored in the user's cookie session across redirects.
 */
export interface FlashMessages {
  success?: string;
  error?: string;
}

/**
 * Typed shape of the cookie-session object attached to incoming Express requests.
 */
export interface AppSession {
  userId?: number;
  flash?: FlashMessages;
}

/**
 * Express Request augmented with typed session data.
 */
declare global {
  namespace Express {
    interface Request {
      session?: AppSession | null;
    }
  }
}
