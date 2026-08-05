"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/hooks/useAuth";

export default function SplashPage() {
  const { user, loading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!loading) {
      if (user) {
        router.replace("/home");
      } else {
        router.replace("/welcome");
      }
    }
  }, [user, loading, router]);

  return (
    <main className="flex min-h-screen flex-col items-center justify-center bg-[#0B0F0C] text-white px-4">
      {/* Glow Effect */}
      <div className="absolute h-64 w-64 rounded-full bg-[#22C55E]/10 blur-3xl pointer-events-none" />

      <div className="relative z-10 flex flex-col items-center text-center max-w-sm">
        {/* Animated Emblem / Logo */}
        <div className="mb-6 flex h-20 w-20 items-center justify-center rounded-2xl bg-[#121714] border border-[#222824] shadow-xl shadow-[#22C55E]/10 transition-transform transform duration-700 hover:scale-105">
          <svg
            className="h-10 w-10 text-[#22C55E]"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
            xmlns="http://www.w3.org/2000/svg"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M3 6l9-4 9 4v6c0 5.55-3.84 10.74-9 12-5.16-1.26-9-6.45-9-12V6z"
            />
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M9 12l2 2 4-4"
            />
          </svg>
        </div>

        {/* Branding */}
        <h1 className="text-3xl font-bold tracking-tight text-white sm:text-4xl mb-2">
          RightsQuest
        </h1>

        {/* Bilingual Taglines with 4px gap per PRD Section 3.2 */}
        <div className="flex flex-col gap-[4px] mb-8">
          <p className="text-sm font-medium text-[#9CA3AF]">
            Know Your Rights
          </p>
          <p className="text-xs font-normal text-[#9CA3AF]">
            உங்கள் உரிமைகளை அறிந்துகொள்ளுங்கள்
          </p>
        </div>

        {/* 3 Animated Loading Dots */}
        <div className="flex items-center justify-center gap-2">
          <span className="h-2.5 w-2.5 rounded-full bg-[#22C55E] animate-bounce [animation-delay:-0.3s]" />
          <span className="h-2.5 w-2.5 rounded-full bg-[#22C55E] animate-bounce [animation-delay:-0.15s]" />
          <span className="h-2.5 w-2.5 rounded-full bg-[#22C55E] animate-bounce" />
        </div>
      </div>
    </main>
  );
}