"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useAuth } from "@/hooks/useAuth";

export default function ForgotPasswordPage() {
  const { sendPasswordReset } = useAuth();

  const [email, setEmail] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(false);

    if (!email.trim()) {
      setError("Please enter your registered email address.");
      return;
    }

    setIsSubmitting(true);
    try {
      await sendPasswordReset(email.trim());
      setSuccess(true);
    } catch (err: unknown) {
      const errorMessage =
        err instanceof Error
          ? err.message.replace("Firebase: ", "")
          : "Failed to send password reset email. Please try again.";
      setError(errorMessage);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <main className="flex min-h-screen flex-col items-center justify-center bg-[#0B0F0C] text-white p-4 sm:p-6">
      {/* Glow effect */}
      <div className="absolute h-72 w-72 rounded-full bg-[#22C55E]/10 blur-3xl pointer-events-none" />

      <div className="relative z-10 w-full max-w-md rounded-[16px] bg-[#121714] border border-[#222824] p-6 sm:p-8 shadow-xl">
        {/* Header */}
        <div className="mb-6 text-center">
          <Link href="/welcome" className="inline-block mb-3">
            <span className="text-xs font-semibold uppercase tracking-wider text-[#22C55E]">
              RightsQuest
            </span>
          </Link>
          <h1 className="text-2xl font-bold text-white">Reset Password</h1>
          <p className="text-xs text-[#9CA3AF] mt-1">
            Enter your email to receive a password reset link
          </p>
        </div>

        {/* Success Banner */}
        {success && (
          <div className="mb-5 rounded-lg bg-[#22C55E]/10 border border-[#22C55E]/30 p-4 text-xs font-medium text-[#22C55E] flex items-start gap-2.5">
            <svg
              className="h-5 w-5 shrink-0 text-[#22C55E]"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
              />
            </svg>
            <div>
              <p className="font-semibold text-white mb-0.5">Check your email!</p>
              <p className="text-[#9CA3AF]">
                We have sent a password reset link to <strong className="text-white">{email}</strong>.
              </p>
            </div>
          </div>
        )}

        {/* Error Banner */}
        {error && (
          <div className="mb-5 rounded-lg bg-[#E74C3C]/10 border border-[#E74C3C]/30 p-3 text-xs font-medium text-[#E74C3C]">
            {error}
          </div>
        )}

        {/* Reset Form */}
        {!success && (
          <form onSubmit={handleSubmit} className="flex flex-col gap-4">
            <div>
              <label className="block text-xs font-medium text-[#9CA3AF] mb-1.5">
                Email Address
              </label>
              <input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="name@example.com"
                className="w-full h-11 rounded-xl bg-[#0B0F0C] border border-[#222824] px-3.5 text-sm text-white placeholder-[#9CA3AF]/50 focus:border-[#22C55E] focus:outline-none transition-colors"
              />
            </div>

            {/* Primary Button */}
            <button
              type="submit"
              disabled={isSubmitting}
              className="mt-2 flex h-[48px] w-full items-center justify-center rounded-[12px] bg-[#22C55E] text-base font-semibold text-white shadow-md transition-colors hover:bg-[#16A34A] disabled:opacity-60 focus:outline-none"
            >
              {isSubmitting ? (
                <span className="flex items-center gap-2">
                  <span className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
                  Sending...
                </span>
              ) : (
                "Send Reset Link"
              )}
            </button>
          </form>
        )}

        {/* Back to Login Link */}
        <div className="mt-6 text-center text-xs text-[#9CA3AF]">
          Remember your password?{" "}
          <Link href="/login" className="font-semibold text-[#22C55E] hover:underline">
            Back to Login
          </Link>
        </div>
      </div>
    </main>
  );
}
