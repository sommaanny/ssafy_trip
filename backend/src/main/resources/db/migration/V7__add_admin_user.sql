ALTER TABLE users ADD COLUMN role VARCHAR(50) NOT NULL DEFAULT 'USER';

INSERT INTO users (email, password_hash, nickname, role)
VALUES ('admin', '$2b$10$gceASJTPfmZ93k2JtcnkWOgDuz1as3E8ab7VtS3unze.WrtDYvI7.', '관리자', 'ADMIN')
ON DUPLICATE KEY UPDATE
    password_hash = VALUES(password_hash),
    nickname = VALUES(nickname),
    role = 'ADMIN';
