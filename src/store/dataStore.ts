/**
 * @file In-memory data store and deterministic seed initializer for Apex Quiz.
 *
 * Mirrors the relational entities (users, quizzes, questions, results) defined
 * in the Spring Boot JPA domain layer so the Node.js preview runtime behaves identically.
 */

import bcrypt from 'bcryptjs';
import { APP_CONFIG } from '../config/env.js';
import { Question, Quiz, Result, User } from '../types/models.js';

/**
 * Encapsulates entity collections and auto-incrementing primary key sequences.
 */
class InMemoryDataStore {
  private userIdSeq = 1;
  private quizIdSeq = 1;
  private questionIdSeq = 1;
  private resultIdSeq = 1;
  private seeded = false;

  public readonly users = new Map<number, User>();
  public readonly quizzes = new Map<number, Quiz>();
  public readonly questions = new Map<number, Question>();
  public readonly results = new Map<number, Result>();

  /** Generates the next unique user ID. */
  public nextUserId(): number {
    return this.userIdSeq++;
  }

  /** Generates the next unique quiz ID. */
  public nextQuizId(): number {
    return this.quizIdSeq++;
  }

  /** Generates the next unique question ID. */
  public nextQuestionId(): number {
    return this.questionIdSeq++;
  }

  /** Generates the next unique result ID. */
  public nextResultId(): number {
    return this.resultIdSeq++;
  }

  /**
   * Populates default Admin, Creator, and Participant accounts along with a
   * published sample assessment so the platform is immediately testable on boot.
   * Safe to call multiple times; subsequent calls are no-ops.
   */
  public seedInitialData(): void {
    if (this.seeded) {
      return;
    }
    this.seeded = true;

    const { bcryptSaltRounds } = APP_CONFIG.security;
    const { name, email, password } = APP_CONFIG.seedAdmin;

    const admin: User = {
      id: this.nextUserId(),
      name,
      email,
      passwordHash: bcrypt.hashSync(password, bcryptSaltRounds),
      role: 'ADMIN',
      createdAt: new Date(),
    };
    this.users.set(admin.id, admin);

    const creator: User = {
      id: this.nextUserId(),
      name: 'Ava Creator',
      email: 'creator@quizplatform.local',
      passwordHash: bcrypt.hashSync('Creator@123', bcryptSaltRounds),
      role: 'CREATOR',
      createdAt: new Date(),
    };
    this.users.set(creator.id, creator);

    const participant: User = {
      id: this.nextUserId(),
      name: 'Noah Participant',
      email: 'participant@quizplatform.local',
      passwordHash: bcrypt.hashSync('Participant@123', bcryptSaltRounds),
      role: 'PARTICIPANT',
      createdAt: new Date(),
    };
    this.users.set(participant.id, participant);

    const seedQuiz: Quiz = {
      id: this.nextQuizId(),
      title: 'Spring Boot Fundamentals',
      duration: 10,
      status: 'APPROVED',
      creatorId: creator.id,
      createdAt: new Date(),
    };
    this.quizzes.set(seedQuiz.id, seedQuiz);

    const seedQuestions: Array<Omit<Question, 'id' | 'quizId'>> = [
      {
        questionText: 'Which annotation starts a Spring Boot application?',
        optionA: '@SpringBootApplication',
        optionB: '@EnableAutoConfig',
        optionC: '@RestController',
        optionD: '@Entity',
        correctOption: 'A',
      },
      {
        questionText: 'Which starter provides Spring Security?',
        optionA: 'spring-boot-starter-web',
        optionB: 'spring-boot-starter-security',
        optionC: 'spring-boot-starter-data-jpa',
        optionD: 'spring-boot-starter-thymeleaf',
        correctOption: 'B',
      },
      {
        questionText: 'What does JPA stand for?',
        optionA: 'Java Persistence API',
        optionB: 'Java Platform Adapter',
        optionC: 'JSON Processing API',
        optionD: 'Jakarta Page Assembly',
        correctOption: 'A',
      },
    ];

    for (const q of seedQuestions) {
      const id = this.nextQuestionId();
      this.questions.set(id, {
        id,
        quizId: seedQuiz.id,
        ...q,
      });
    }
  }
}

/** Singleton data store instance shared across services. */
export const dataStore = new InMemoryDataStore();
