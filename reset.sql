-- Back to the starting state: 4 games, 3 accounts, 6 parties. Run it with: mysql -u root -p < reset.sql
-- Every party start time is relative to today, so rules A and B still work on demo day.
USE gamepartydb;
DROP TABLE IF EXISTS party;
DROP TABLE IF EXISTS app_user;
DROP TABLE IF EXISTS game;
CREATE TABLE game (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      name VARCHAR(100) NOT NULL,
                      genre VARCHAR(50) NOT NULL,
                      min_players INT NOT NULL,
                      max_players INT NOT NULL,
                      release_year INT NOT NULL,
                      CONSTRAINT chk_game_players CHECK (min_players >= 1 AND max_players >= min_players)
);
-- accounts. password_hash holds a BCrypt hash (60 characters), never the password.
CREATE TABLE app_user (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          username VARCHAR(20) NOT NULL,
                          password_hash VARCHAR(100) NOT NULL,
                          role VARCHAR(20) NOT NULL,
                          CONSTRAINT uq_app_user_username UNIQUE (username)
);
-- owner_id is the account that created the party; created_at is set by the server.
CREATE TABLE party (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       game_id BIGINT NOT NULL,
                       owner_id BIGINT NOT NULL,
                       created_at DATETIME NOT NULL,
                       name VARCHAR(100) NOT NULL,
                       start_time DATETIME NOT NULL,
                       party_size INT NOT NULL,
                       CONSTRAINT chk_party_size CHECK (party_size >= 1),
                       CONSTRAINT fk_party_game FOREIGN KEY (game_id) REFERENCES game (id),
                       CONSTRAINT fk_party_owner FOREIGN KEY (owner_id) REFERENCES app_user (id)
);
-- ids 1 to 4
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Overcooked 2', 'co-op', 1, 4, 2018);
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Portal 2', 'co-op', 2, 2, 2011);
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Among Us', 'party', 4, 10, 2018);
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Rocket League', 'sports', 2, 4, 2015);
-- Three accounts (ids 1, 2, 3). Passwords (for class only): mina1234, omar1234, admin1234
INSERT INTO app_user (username, password_hash, role) VALUES ('mina',
    '$2a$10$ix/.xals1cT5fBy84xYGd./rBgU.YjsOFZ0hS649iIxeUqTiiOLzK', 'USER');
INSERT INTO app_user (username, password_hash, role) VALUES ('omar',
    '$2a$10$50tuC8ry/VwJ7KOPT6EDb.1ncKve70rMAeSz9td9eL0Ow6UGeVUX6', 'USER');
INSERT INTO app_user (username, password_hash, role) VALUES ('admin',
    '$2a$10$8GIuHc2cp55HDtQXKnmAIeCe96sDjVCRtFkrfR2LbwFzvt5k507ze', 'ADMIN');
-- Owners: mina 1, 2 and 3; omar 4, 5 and 6. Games: 1 Overcooked 2, 2 Portal 2, 3 Among Us, 4 Rocket League.
INSERT INTO party (game_id, owner_id, created_at, name, start_time, party_size)
VALUES (4, 1, NOW(), 'Ranked grind', CURDATE() + INTERVAL 3 DAY + INTERVAL 20 HOUR, 3);
INSERT INTO party (game_id, owner_id, created_at, name, start_time, party_size)
VALUES (1, 1, NOW(), 'Kitchen chaos', CURDATE() + INTERVAL 5 DAY + INTERVAL 19 HOUR, 4);
INSERT INTO party (game_id, owner_id, created_at, name, start_time, party_size)
VALUES (3, 1, NOW(), 'Sus night', CURDATE() + INTERVAL 7 DAY + INTERVAL 21 HOUR, 8);
INSERT INTO party (game_id, owner_id, created_at, name, start_time, party_size)
VALUES (2, 2, NOW(), 'Co-op puzzles', CURDATE() + INTERVAL 2 DAY + INTERVAL 18 HOUR, 2);
INSERT INTO party (game_id, owner_id, created_at, name, start_time, party_size)
VALUES (3, 2, NOW(), 'Impostor hunt', CURDATE() + INTERVAL 4 DAY + INTERVAL 20 HOUR, 6);
INSERT INTO party (game_id, owner_id, created_at, name, start_time, party_size)
VALUES (4, 2, NOW(), 'Casual match', CURDATE() + INTERVAL 6 DAY + INTERVAL 17 HOUR, 4);