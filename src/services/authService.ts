/**
 * @file Authentication and user registration business logic.
 */

import bcrypt from 'bcryptjs';
import { APP_CONFIG } from '../config/env.js';
import { dataStore } from '../store/dataStore.js';
import { Role, User } from '../types/models.js';

/** Result returned when attempting to register a new user account. */
export type RegisterResult =
  | { ok: true; user: User }
  | { ok: false; error: string };

/**
 * Looks up a user account by case-insensitive email address.
 *
 * @param email - Raw email string to search for.
 * @returns The matching User or undefined if not found.
 */
export function findUserByEmail(email: string): User | undefined {
  const normalized = email.trim().toLowerCase();
  return Array.from(dataStore.users.values()).find(
    (user) => user.email.toLowerCase() === normalized
  );
}

/**
 * Verifies user credentials against stored BCrypt password hashes.
 *
 * @param rawEmail - Submitted email address.
 * @param rawPassword - Submitted plaintext password.
 * @returns The authenticated User if valid, otherwise null.
 */
export function authenticateUser(rawEmail: string, rawPassword: string): User | null {
  const user = findUserByEmail(rawEmail);
  if (!user) {
    return null;
  }

  const isPasswordValid = bcrypt.compareSync(rawPassword, user.passwordHash);
  return isPasswordValid ? user : null;
}

/**
 * Validates input and registers a new Creator or Participant account.
 * Self-registration as ADMIN is disallowed for security.
 *
 * @param input - Registration form payload.
 * @returns Discriminated result containing the created user or validation error message.
 */
export function registerUser(input: {
  name: string;
  email: string;
  password: string;
  role: string;
}): RegisterResult {
  const name = input.name.trim();
  const email = input.email.trim().toLowerCase();
  const password = input.password;

  if (!name || !email || !password) {
    return { ok: false, error: 'All fields are required.' };
  }

  if (password.length < APP_CONFIG.security.minPasswordLength) {
    return {
      ok: false,
      error: `Password must be at least ${APP_CONFIG.security.minPasswordLength} characters.`,
    };
  }

  if (findUserByEmail(email)) {
    return { ok: false, error: 'An account with that email address already exists.' };
  }

  // Restrict self-registration exclusively to CREATOR or PARTICIPANT roles.
  const assignedRole: Role = input.role === 'CREATOR' ? 'CREATOR' : 'PARTICIPANT';

  const newUser: User = {
    id: dataStore.nextUserId(),
    name,
    email,
    passwordHash: bcrypt.hashSync(password, APP_CONFIG.security.bcryptSaltRounds),
    role: assignedRole,
    createdAt: new Date(),
  };

  dataStore.users.set(newUser.id, newUser);
  return { ok: true, user: newUser };
}
