ALTER TABLE `ai_providers` ADD COLUMN `subscriptionAccessToken` TEXT NOT NULL DEFAULT '';
ALTER TABLE `ai_providers` ADD COLUMN `subscriptionRefreshToken` TEXT NOT NULL DEFAULT '';
ALTER TABLE `ai_providers` ADD COLUMN `subscriptionExpiresAt` INTEGER NOT NULL DEFAULT 0;
ALTER TABLE `ai_providers` ADD COLUMN `subscriptionAccountId` TEXT NOT NULL DEFAULT '';
ALTER TABLE `ai_providers` ADD COLUMN `subscriptionEmail` TEXT NOT NULL DEFAULT '';
ALTER TABLE `ai_providers` ADD COLUMN `subscriptionPlan` TEXT NOT NULL DEFAULT '';
