ALTER TABLE fitness_profile
  ADD COLUMN diet_preference ENUM('VEG','EGG','NONVEG') NOT NULL DEFAULT 'VEG';

