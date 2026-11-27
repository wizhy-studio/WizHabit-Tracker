# WizHabit — Streak Engine & Gamification Specification

*(To be implemented and unit-tested in Phase 5; defined here as architectural contract.)*

## 1. Daily Momentum Streak
- **Default Daily Goal:** Complete at least 1 scheduled habit on an eligible day.
- **Configurable Goals:** At least 1 habit, 50%, 75%, or 100% of scheduled habits.
- **Rest Days:** Days with 0 scheduled habits are neutral rest days (do not break or increment streak).
- **Idempotency:** A qualifying day increments the daily streak at most once per `LocalDate`.

## 2. Individual Habit Streaks
- Count consecutive eligible scheduled occurrences (not arbitrary calendar days for custom/interval schedules).
- Weekly (`X times/week`) and monthly (`X times/month`) targets evaluate against calendar week/month boundaries.

## 3. Centralized XP Configuration
- Binary habit completion: `10 XP`
- Measurable target reached: `10 XP`
- Daily goal bonus: `20 XP`
- All scheduled habits bonus: `+10 XP`
- Streak milestones (3, 7, 14, 30, 60, 100, 365 days): Milestone-specific bonus XP, awarded once per milestone.
- Weekly consistency rewards (3, 5, 7 qualifying days/week): Awarded once per week per tier.

## 4. Streak Shield
- Maximum inventory: `1` shield initially; earned through defined milestones/achievements (no paid shields).
- Automatically or explicitly protects a single missed eligible day (never consumed on rest days; max 1 shield per missed day).
