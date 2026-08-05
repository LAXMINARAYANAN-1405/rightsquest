/**
 * Centralized Firestore Collection Path Helpers
 * Ensures consistent database collection paths across all domain services and components.
 */
export const collections = {
  user: (uid: string) => `users/${uid}`,
  completedScenarios: (uid: string) => `users/${uid}/completed_scenarios`,
  savedSummaries: (uid: string) => `users/${uid}/saved_summaries`,
};
