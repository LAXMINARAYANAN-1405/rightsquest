import { db, collections } from "../firebase";
import { doc, getDoc, setDoc, updateDoc } from "firebase/firestore";
import { UserProfile } from "@/types/auth";

const LOCAL_STORAGE_USER_PROFILE_KEY = "rq_user_profile";

/**
 * UserRepository
 * Handles persistence for user profile documents across local cache (localStorage)
 * and Cloud Firestore (users/{uid}).
 * 
 * Compliant with Repository Coding Standard Version 1.0.
 */
export class UserRepository {
  private static instance: UserRepository;

  private constructor() { }

  public static getInstance(): UserRepository {
    if (!UserRepository.instance) {
      UserRepository.instance = new UserRepository();
    }
    return UserRepository.instance;
  }

  /**
   * Reads user profile from local storage cache
   */
  getProfileFromLocalCache(): UserProfile | null {
    if (typeof window === "undefined") return null;
    try {
      const stored = localStorage.getItem(LOCAL_STORAGE_USER_PROFILE_KEY);
      if (stored) {
        return JSON.parse(stored);
      }
    } catch (e) {
      console.error("[UserRepository] Failed to read user profile from localStorage", e);
    }
    return null;
  }

  /**
   * Save user profile to local storage cache
   */
  saveToLocalCache(profile: UserProfile): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.setItem(LOCAL_STORAGE_USER_PROFILE_KEY, JSON.stringify(profile));
    } catch (e) {
      console.error("[UserRepository] Failed to save user profile to localStorage", e);
    }
  }

  /**
   * Fetch user profile from Firestore (or fallback to local cache)
   */
  async getUserProfile(uid: string): Promise<UserProfile | null> {
    if (!db || !uid) return this.getProfileFromLocalCache();

    try {
      const docRef = doc(db, collections.user(uid));
      const snapshot = await getDoc(docRef);

      if (snapshot.exists()) {
        const data = snapshot.data() as UserProfile;
        this.saveToLocalCache(data);
        return data;
      }
      return this.getProfileFromLocalCache();
    } catch (e) {
      console.error("[UserRepository] Failed to fetch user profile from Firestore", e);
      return this.getProfileFromLocalCache();
    }
  }

  /**
   * Save complete user profile to local cache
   */
  saveUserProfileLocal(profile: UserProfile): void {
    this.saveToLocalCache(profile);
  }

  /**
   * Update partial user profile fields in local storage cache
   */
  updateUserProfileLocal(uid: string, updates: Record<string, any>): void {
    const cached = this.getProfileFromLocalCache();
    if (cached && cached.userId === uid) {
      const updatedProfile = { ...cached, ...updates };
      this.saveToLocalCache(updatedProfile as UserProfile);
    }
  }

  /**
   * Update partial user profile fields in Firestore (Pure Remote Helper for SyncManager)
   */
  async updateUserProfileRemote(uid: string, updates: Record<string, any>): Promise<void> {
    if (!db || !uid) return;
    try {
      const docRef = doc(db, collections.user(uid));
      await setDoc(docRef, updates, { merge: true });
    } catch (e) {
      console.error("[UserRepository] Failed to update user profile in Firestore", e);
    }
  }

  /**
   * Save complete user profile to Firestore (Pure Remote Helper for SyncManager)
   */
  async saveUserProfileToRemote(profile: UserProfile): Promise<void> {
    if (!db || !profile.userId) return;
    try {
      const docRef = doc(db, collections.user(profile.userId));
      await setDoc(docRef, profile, { merge: true });
    } catch (e) {
      console.error("[UserRepository] Failed to save user profile to Firestore", e);
    }
  }

  /**
   * Backward-compatible helper: saves locally and calls remote if connected
   */
  async saveUserProfile(profile: UserProfile): Promise<void> {
    this.saveUserProfileLocal(profile);
    await this.saveUserProfileToRemote(profile);
  }

  /**
   * Backward-compatible helper: updates locally and calls remote if connected
   */
  async updateUserProfile(uid: string, updates: Record<string, any>): Promise<void> {
    this.updateUserProfileLocal(uid, updates);
    await this.updateUserProfileRemote(uid, updates);
  }
}

export const userRepository = UserRepository.getInstance();



