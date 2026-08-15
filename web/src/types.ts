export interface User {
  id: string;
  email: string;
  displayName: string;
  timezone: string;
  avatarUrl: string | null;
  createdAt?: string;
}

export interface AuthResult {
  user: User;
  accessToken: string;
  expiresAt: string;
}

export interface Activity {
  id: string;
  name: string;
  category: string | null;
  color: string;
  icon: string;
  targetMinutes: number | null;
  targetPeriod: "day" | "week" | "month" | null;
  goalDays: number[] | null;
  sortOrder: number;
  archivedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface TimerEntry {
  id: string;
  activityId: string;
  activity?: { name: string; color: string | null; icon: string | null };
  status: "running" | "paused" | "completed";
  startedAt: string;
  endedAt: string | null;
  durationSeconds: number;
  runningSince: string | null;
  note: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface Session extends TimerEntry {}

export interface Comparison {
  currentSeconds: number;
  previousSeconds: number;
  changeSeconds: number;
  changePercent: number | null;
}

export interface ActivitySummary {
  id: string;
  name: string;
  category: string | null;
  color: string;
  icon: string;
  todaySeconds: number;
  yesterdaySeconds: number;
  weekSeconds: number;
  previousWeekSeconds: number;
  monthSeconds: number;
  previousMonthSeconds: number;
  lifetimeSeconds: number;
  lifetimeSessions: number;
  goal: {
    period: "day" | "week" | "month";
    targetMinutes: number;
    currentSeconds: number;
    percent: number;
  } | null;
}

export interface Dashboard {
  generatedAt: string;
  timezone: string;
  timer: TimerEntry | null;
  totals: {
    today: Comparison;
    week: Comparison;
    month: Comparison;
    lifetime: { seconds: number; sessions: number };
  };
  activities: ActivitySummary[];
  last30Days: Array<{ date: string; seconds: number }>;
  note: string;
}

export interface SessionsResult {
  sessions: Session[];
}

export interface ApiErrorBody {
  error?: { code?: string; message?: string; requestId?: string };
}
