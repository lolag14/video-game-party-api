-- Back to the starting state: 4 games. Run it with: mysql -u root -p < reset.sql
USE gamepartydb;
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
-- ids 1 to 4
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Overcooked 2', 'co-op', 1, 4, 2018);
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Portal 2', 'co-op', 2, 2, 2011);
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Among Us', 'party', 4, 10, 2018);
INSERT INTO game (name, genre, min_players, max_players, release_year) VALUES ('Rocket League', 'sports', 2, 4, 2015);