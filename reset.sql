-- Back to the starting state: 4 games, 3 accounts. Run it with: mysql -u root -p < reset.sql
USE gamepartydb;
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