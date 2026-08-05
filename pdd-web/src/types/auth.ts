import { User as FirebaseUser, UserCredential } from "firebase/auth";

/**
 * UserProfile schema matching RightsQuest Android application
 */
export interface UserProfile {
  userId: string;
  name: string;
  email: string;
  preferredLanguage: string;
  joinedDate: number;
  totalXP: number;
  currentStreak: number;
  lastActiveDate: number;
}

/**
 * Authentication Context contract
 */
export interface AuthContextType {
  user: FirebaseUser | null;
  userProfile: UserProfile | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<UserCredential>;
  register: (name: string, email: string, password: string) => Promise<UserCredential>;
  loginWithGoogle: () => Promise<UserCredential>;
  logout: () => Promise<void>;
  sendPasswordReset: (email: string) => Promise<void>;
  refreshUserProfile: () => Promise<UserProfile | null>;
  updateLanguage: (newLang: string) => Promise<void>;
}

