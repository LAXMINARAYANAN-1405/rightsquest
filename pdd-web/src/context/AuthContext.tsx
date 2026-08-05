"use client";

import React, { createContext, useState, useEffect, ReactNode } from "react";
import { User as FirebaseUser, UserCredential } from "firebase/auth";
import { authService } from "@/services/authService";
import { AuthContextType, UserProfile } from "@/types/auth";
import { syncManager } from "@/lib/sync/SyncManager";

import { userRepository } from "@/lib/repositories/UserRepository";

export const AuthContext = createContext<AuthContextType | undefined>(undefined);

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [user, setUser] = useState<FirebaseUser | null>(null);
  const [userProfile, setUserProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    // 1. Application Startup SyncManager Initialization
    syncManager.init();

    const unsubscribe = authService.onAuthStateChange(async (firebaseUser) => {
      setUser(firebaseUser);
      if (firebaseUser) {
        try {
          const profile = await authService.fetchOrCreateUserProfile(firebaseUser);
          setUserProfile(profile);

          // 2. User Login Initial Sync Trigger
          syncManager.syncNow(firebaseUser.uid).catch((e) => {
            console.error("Failed to execute login synchronization", e);
          });
        } catch (error) {
          console.error("Failed to load user profile:", error);
          setUserProfile(null);
        }
      } else {
        setUserProfile(null);
        syncManager.clearQueue();
      }
      setLoading(false);
    });

    return () => unsubscribe();
  }, []);

  const login = async (email: string, password: string): Promise<UserCredential> => {
    setLoading(true);
    try {
      const result = await authService.loginWithEmail(email, password);
      return result;
    } finally {
      setLoading(false);
    }
  };

  const register = async (
    name: string,
    email: string,
    password: string
  ): Promise<UserCredential> => {
    setLoading(true);
    try {
      const result = await authService.registerWithEmail(name, email, password);
      return result;
    } finally {
      setLoading(false);
    }
  };

  const loginWithGoogle = async (): Promise<UserCredential> => {
    setLoading(true);
    try {
      const result = await authService.loginWithGoogle();
      return result;
    } finally {
      setLoading(false);
    }
  };

  const logout = async (): Promise<void> => {
    setLoading(true);
    try {
      // 3. User Logout Cleanup
      syncManager.clearQueue();
      await authService.logoutUser();
      setUser(null);
      setUserProfile(null);
    } finally {
      setLoading(false);
    }
  };

  const sendPasswordReset = async (email: string): Promise<void> => {
    await authService.sendPasswordReset(email);
  };

  const refreshUserProfile = async (): Promise<UserProfile | null> => {
    if (!user?.uid) return null;
    const profile = await authService.getUserProfile(user.uid);
    if (profile) {
      setUserProfile(profile);
    }
    return profile;
  };

  const updateLanguage = async (newLang: string): Promise<void> => {
    if (userProfile) {
      setUserProfile({ ...userProfile, preferredLanguage: newLang });
    } else {
      setUserProfile({
        userId: user?.uid || "guest",
        name: user?.displayName || "Guest",
        email: user?.email || "",
        preferredLanguage: newLang,
        joinedDate: Date.now(),
        totalXP: 0,
        currentStreak: 1,
        lastActiveDate: Date.now(),
      });
    }

    if (user?.uid) {
      try {
        await userRepository.updateUserProfile(user.uid, { preferredLanguage: newLang });
      } catch (e) {
        console.error("Failed to persist language update via UserRepository", e);
      }
    } else {
      userRepository.updateUserProfileLocal("guest", { preferredLanguage: newLang });
    }
  };

  const value: AuthContextType = {
    user,
    userProfile,
    loading,
    login,
    register,
    loginWithGoogle,
    logout,
    sendPasswordReset,
    refreshUserProfile,
    updateLanguage,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
