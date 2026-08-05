"use client";

import React from "react";
import { usePathname } from "next/navigation";
import { NAVIGATION_ITEMS } from "@/data/navigation";
import NavigationItem from "./NavigationItem";

export const BottomNavigation: React.FC = () => {
  const pathname = usePathname();

  return (
    <nav className="fixed bottom-0 left-0 right-0 z-30 flex h-16 w-full items-center justify-around border-t border-[#E0E0E0] dark:border-[#222824] bg-white dark:bg-[#0B0F0C] px-2 md:hidden select-none">
      {NAVIGATION_ITEMS.map((item) => {
        const isActive =
          pathname === item.href ||
          (item.href !== "/home" && pathname.startsWith(item.href));

        return (
          <NavigationItem
            key={item.id}
            item={item}
            isActive={isActive}
            variant="bottomNav"
          />
        );
      })}
    </nav>
  );
};

export default BottomNavigation;
