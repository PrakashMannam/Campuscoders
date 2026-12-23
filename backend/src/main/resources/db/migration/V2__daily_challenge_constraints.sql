-- Add missing foreign key and lookup indexes for daily_challenges.
-- Uses CREATE INDEX + standalone ALTER TABLE ADD CONSTRAINT so it runs cleanly on
-- MySQL 8 (RDS), TiDB, and H2 MySQL mode (tests).
-- Single-active-per-date uniqueness is enforced in DailyChallengeService; on MySQL 8-only
-- deployments you can additionally add a unique index on a generated column.

CREATE INDEX `idx_daily_challenges_coding_problem_id`
  ON `daily_challenges` (`coding_problem_id`);

CREATE INDEX `idx_daily_challenges_date_active`
  ON `daily_challenges` (`challenge_date`, `active`);

ALTER TABLE `daily_challenges`
  ADD CONSTRAINT `fk_daily_challenges_coding_problem`
  FOREIGN KEY (`coding_problem_id`) REFERENCES `coding_problems` (`id`);
