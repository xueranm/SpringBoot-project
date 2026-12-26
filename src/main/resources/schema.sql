CREATE TABLE movie (id INT PRIMARY KEY, title VARCHAR(120), released INT);
CREATE TABLE entry (movie_id INT PRIMARY KEY REFERENCES movie(id));
INSERT INTO movie VALUES (1,'Moon Harbor',2000),(2,'Moon Road',2010),(3,'River Song',2020);
