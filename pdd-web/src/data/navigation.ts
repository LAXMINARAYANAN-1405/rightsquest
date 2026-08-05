import { Home, BookOpen, Library, TrendingUp, Settings, LucideIcon } from "lucide-react";

export interface NavigationItemConfig {
  id: string;
  label: string;
  href: string;
  icon: LucideIcon;
}

export const NAVIGATION_ITEMS: NavigationItemConfig[] = [
  {
    id: "home",
    label: "Home",
    href: "/home",
    icon: Home,
  },
  {
    id: "learn",
    label: "Learn",
    href: "/learn",
    icon: BookOpen,
  },
  {
    id: "library",
    label: "Library",
    href: "/library",
    icon: Library,
  },
  {
    id: "progress",
    label: "Progress",
    href: "/progress",
    icon: TrendingUp,
  },
  {
    id: "settings",
    label: "Settings",
    href: "/settings",
    icon: Settings,
  },
];

/**
 * Get current active navigation item based on current pathname.
 */
export function getActiveNavigationItem(pathname: string): NavigationItemConfig {
  const matched = NAVIGATION_ITEMS.find(
    (item) => pathname === item.href || (item.href !== "/home" && pathname.startsWith(item.href))
  );
  return matched || NAVIGATION_ITEMS[0];
}
