"use client";

import React from "react";
import ProtectedRoute from "@/components/common/ProtectedRoute";
import Sidebar from "@/components/layout/Sidebar";
import TopBar from "@/components/layout/TopBar";
import BottomNavigation from "@/components/layout/BottomNavigation";

export default function MainLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <ProtectedRoute redirectTo="/welcome">
      <div className="flex min-h-screen bg-[#FFFFFF] dark:bg-[#0B0F0C] text-[#111111] dark:text-white">
        {/* Desktop Left Sidebar */}
        <Sidebar />

        {/* Main Content Area & Mobile Top/Bottom Navigation */}
        <div className="flex flex-1 flex-col min-w-0 pb-20 md:pb-0">
          {/* Mobile Top Bar */}
          <TopBar />

          {/* Page Shell Container */}
          <main className="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto">
            {children}
          </main>

          {/* Mobile Bottom Navigation */}
          <BottomNavigation />
        </div>
      </div>
    </ProtectedRoute>
  );
}
