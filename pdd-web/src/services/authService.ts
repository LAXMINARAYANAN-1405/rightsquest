import {
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  updateProfile,
  sendPasswordResetEmail,
  signOut,
  onAuthStateChanged,
  GoogleAuthProvider,
  signInWithPopup,
  User as FirebaseUser,
  UserCredential,
} from "firebase/auth";
import { auth } from "@/lib/firebase";
import { UserProfile } from "@/types/auth";
import { userRepository, UserRepository } from "@/lib/repositories/UserRepository";

/**
 * Reusable authentication service wrapping Firebase Auth & delegating profile storage to UserRepository.
 */
export class AuthService {
  private repository: UserRepository;

  constructor(repository: UserRepository = userRepository) {
    this.repository = repository;
  }

  /**
   * Log in user using email and password.
   */
  async loginWithEmail(email: string, password: string): Promise<UserCredential> {
    const userCredential = await signInWithEmailAndPassword(auth, email, password);
    if (userCredential.user) {
      await this.fetchOrCreateUserProfile(userCredential.user);
    }
    return userCredential;
  }

  /**
   * Register a new user using email, password, and display name.
   * Creates a user profile document matching the Android app schema via UserRepository.
   */
  async registerWithEmail(
    name: string,
    email: string,
    password: string
  ): Promise<UserCredential> {
    const userCredential = await createUserWithEmailAndPassword(auth, email, password);
    const firebaseUser = userCredential.user;

    // Update Firebase Auth profile displayName
    await updateProfile(firebaseUser, { displayName: name });

    // Create user profile document via UserRepository
    const now = Date.now();
    const userProfile: UserProfile = {
      userId: firebaseUser.uid,
      name: name,
      email: email,
      preferredLanguage: "en",
      joinedDate: now,
      totalXP: 0,
      currentStreak: 0,
      lastActiveDate: now,
    };

    await this.repository.saveUserProfile(userProfile);
    return userCredential;
  }

  /**
   * Log in or register using Google Authentication popup.
   * Checks and creates users/{uid} profile via UserRepository if it doesn't already exist.
   */
  async loginWithGoogle(): Promise<UserCredential> {
    const provider = new GoogleAuthProvider();
    const userCredential = await signInWithPopup(auth, provider);
    if (userCredential.user) {
      await this.fetchOrCreateUserProfile(userCredential.user);
    }
    return userCredential;
  }

  /**
   * Send password reset email.
   */
  async sendPasswordReset(email: string): Promise<void> {
    await sendPasswordResetEmail(auth, email);
  }

  /**
   * Log out current user.
   */
  async logoutUser(): Promise<void> {
    await signOut(auth);
  }

  /**
   * Subscribe to Firebase Auth state changes.
   */
  onAuthStateChange(callback: (user: FirebaseUser | null) => void) {
    return onAuthStateChanged(auth, callback);
  }

  /**
   * Fetch user profile via UserRepository.
   */
  async getUserProfile(uid: string): Promise<UserProfile | null> {
    return this.repository.getUserProfile(uid);
  }

  /**
   * Fetch or create user profile via UserRepository (handles lastActiveDate update or fallback creation).
   */
  async fetchOrCreateUserProfile(firebaseUser: FirebaseUser): Promise<UserProfile> {
    const uid = firebaseUser.uid;
    const now = Date.now();

    try {
      const existingProfile = await this.repository.getUserProfile(uid);
      if (existingProfile) {
        const profile: UserProfile = {
          userId: existingProfile.userId || uid,
          name: existingProfile.name || firebaseUser.displayName || firebaseUser.email?.split("@")[0] || "User",
          email: existingProfile.email || firebaseUser.email || "",
          preferredLanguage: existingProfile.preferredLanguage || "en",
          joinedDate: existingProfile.joinedDate || now,
          totalXP: existingProfile.totalXP || 0,
          currentStreak: existingProfile.currentStreak || 0,
          lastActiveDate: now,
        };
        // Asynchronously update lastActiveDate via repository
        this.repository.updateUserProfile(uid, { lastActiveDate: now }).catch(() => {});
        return profile;
      } else {
        const newProfile: UserProfile = {
          userId: uid,
          name: firebaseUser.displayName || firebaseUser.email?.split("@")[0] || "User",
          email: firebaseUser.email || "",
          preferredLanguage: "en",
          joinedDate: now,
          totalXP: 0,
          currentStreak: 0,
          lastActiveDate: now,
        };
        await this.repository.saveUserProfile(newProfile);
        return newProfile;
      }
    } catch (error) {
      console.error("Error in fetchOrCreateUserProfile:", error);
      return {
        userId: uid,
        name: firebaseUser.displayName || firebaseUser.email?.split("@")[0] || "User",
        email: firebaseUser.email || "",
        preferredLanguage: "en",
        joinedDate: now,
        totalXP: 0,
        currentStreak: 0,
        lastActiveDate: now,
      };
    }
  }
}

export const authService = new AuthService();

