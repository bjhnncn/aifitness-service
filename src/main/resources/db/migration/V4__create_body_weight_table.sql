CREATE TABLE IF NOT EXISTS body_weight (
  user_id BIGINT NOT NULL,
  entry_date DATE NOT NULL,
  weight_kg DECIMAL(5,1) NOT NULL,
  PRIMARY KEY (user_id, entry_date),
  CONSTRAINT fk_body_weight_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

