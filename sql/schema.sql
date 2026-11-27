CREATE DATABASE IF NOT EXISTS quizdb;
USE quizdb;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(40) NOT NULL UNIQUE,
  password VARCHAR(64) NOT NULL,          -- SHA-256 hash
  full_name VARCHAR(80) NOT NULL,
  role ENUM('ADMIN','STUDENT') NOT NULL DEFAULT 'STUDENT'
);

CREATE TABLE IF NOT EXISTS questions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  category VARCHAR(40) NOT NULL,
  q_text VARCHAR(500) NOT NULL,
  opt_a VARCHAR(200) NOT NULL, opt_b VARCHAR(200) NOT NULL,
  opt_c VARCHAR(200) NOT NULL, opt_d VARCHAR(200) NOT NULL,
  correct CHAR(1) NOT NULL,
  marks INT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS results (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  score INT NOT NULL,
  total INT NOT NULL,
  taken_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
)

    INSERT INTO questions (category,q_text,opt_a,opt_b,opt_c,opt_d,correct,marks) VALUES
('Java','Which keyword prevents a class from being inherited?','static','final','abstract','private','B',1),
('Java','Which collection does NOT allow duplicates?','ArrayList','LinkedList','HashSet','Vector','C',1),
('Java','Default value of an int array element?','null','0','1','undefined','B',1),
('Java','Which class is immutable?','StringBuilder','StringBuffer','String','ArrayList','C',1),
('Java','Which method starts a new thread?','run()','start()','begin()','execute()','B',1);
