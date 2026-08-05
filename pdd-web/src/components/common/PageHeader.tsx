"use client";

import React from "react";

interface PageHeaderProps {
  title: string;
  description?: string;
  action?: React.ReactNode;
  className?: string;
}

/**
 * Reusable header component for consistent page titles throughout the application.
 */
export const PageHeader: React.FC<PageHeaderProps> = ({
  title,
  description,
  action,
  className = "",
}) => {
  return (
    <div
      className={`flex flex-col gap-1 sm:flex-row sm:items-center sm:justify-between mb-6 pb-4 border-b border-[#E0E0E0] dark:border-[#222824] ${className}`}
    >
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-[#111111] dark:text-white sm:text-3xl">
          {title}
        </h1>
        {description && (
          <p className="mt-1 text-sm text-[#6B7280] dark:text-[#9CA3AF]">
            {description}
          </p>
        )}
      </div>
      {action && <div className="mt-3 sm:mt-0 flex items-center">{action}</div>}
    </div>
  );
};

export default PageHeader;
