-- Fix tasks status column to ensure it can store enum values like IN_PROGRESS
ALTER TABLE tasks MODIFY COLUMN status VARCHAR(50);

