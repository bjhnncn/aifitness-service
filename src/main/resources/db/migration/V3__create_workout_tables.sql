CREATE TABLE IF NOT EXISTS workout (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  workout_date DATE NOT NULL,
  title VARCHAR(80) NULL,
  duration_minutes SMALLINT UNSIGNED NULL,
  rpe TINYINT UNSIGNED NULL,
  notes VARCHAR(500) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_workout_user_date (user_id, workout_date),
  CONSTRAINT fk_workout_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS workout_entry (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  workout_id BIGINT NOT NULL,
  position SMALLINT UNSIGNED NOT NULL,
  exercise_name VARCHAR(80) NOT NULL,
  exercise_id VARCHAR(40) NULL,
  muscle_group ENUM('CHEST','BACK','SHOULDERS','ARMS','LEGS','CORE','CARDIO','FULL_BODY') NOT NULL,
  kind ENUM('STRENGTH','CARDIO','TIMED') NOT NULL,
  INDEX idx_entry_workout (workout_id),
  CONSTRAINT fk_workout_entry_workout FOREIGN KEY (workout_id) REFERENCES workout(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS workout_set (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  entry_id BIGINT NOT NULL,
  position SMALLINT UNSIGNED NOT NULL,
  reps SMALLINT UNSIGNED NULL,
  weight_kg DECIMAL(6,2) NULL,
  duration_seconds INT UNSIGNED NULL,
  distance_meters DECIMAL(9,1) NULL,
  INDEX idx_set_entry (entry_id),
  CONSTRAINT fk_workout_set_entry FOREIGN KEY (entry_id) REFERENCES workout_entry(id) ON DELETE CASCADE
);

