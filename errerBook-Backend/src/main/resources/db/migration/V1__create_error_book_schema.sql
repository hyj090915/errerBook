CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(60) NOT NULL,
    nickname VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    UNIQUE KEY uq_users_email (email),
    UNIQUE KEY uq_users_nickname (nickname)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(20) NOT NULL,
    color_hex CHAR(7) NOT NULL,
    tint_hex CHAR(7) NOT NULL,
    sort_order INT NOT NULL,
    UNIQUE KEY uq_categories_code (code),
    UNIQUE KEY uq_categories_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE books (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(5) NOT NULL,
    name VARCHAR(30) NOT NULL,
    logo_url VARCHAR(255),
    created_at DATETIME NOT NULL,
    UNIQUE KEY uq_books_code (code),
    UNIQUE KEY uq_books_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE error_entries (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    number INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    category_id BIGINT NOT NULL,
    fixed_value VARCHAR(150),
    difficulty ENUM('BEGINNER', 'EASY', 'MEDIUM', 'HARD') NOT NULL,
    snapshot VARCHAR(300) NOT NULL,
    snapshot_type ENUM('RAW', 'SYMPTOM') NOT NULL,
    ai_confidence DECIMAL(3,2),
    ai_edited BOOLEAN NOT NULL DEFAULT FALSE,
    first_finder_id BIGINT NOT NULL,
    representative_card_id BIGINT,
    representative_score DOUBLE,
    created_at DATETIME NOT NULL,
    deleted_at DATETIME,
    UNIQUE KEY uq_entries_book_number (book_id, number),
    KEY idx_entries_book_score (book_id, representative_score),
    KEY idx_entries_book_created (book_id, created_at),
    KEY idx_entries_book_category_difficulty (book_id, category_id, difficulty),
    KEY idx_entries_fixed_value (fixed_value),
    FULLTEXT KEY ft_entries_name_fixed_value (name, fixed_value) WITH PARSER ngram,
    CONSTRAINT fk_entries_book FOREIGN KEY (book_id) REFERENCES books (id) ON DELETE RESTRICT,
    CONSTRAINT fk_entries_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT,
    CONSTRAINT fk_entries_first_finder FOREIGN KEY (first_finder_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cards (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    error_entry_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    raw_type ENUM('RAW', 'SYMPTOM') NOT NULL DEFAULT 'RAW',
    raw_text TEXT NOT NULL,
    stack_trace MEDIUMTEXT,
    code_lang VARCHAR(20),
    code_file VARCHAR(100),
    code TEXT,
    run_command VARCHAR(255),
    http_method ENUM('GET', 'POST', 'PUT', 'PATCH', 'DELETE'),
    http_path VARCHAR(255),
    http_status SMALLINT,
    http_request_body TEXT,
    http_response_body TEXT,
    config_file VARCHAR(50),
    config_content TEXT,
    expected_result TEXT,
    actual_result TEXT,
    cause TEXT,
    solution TEXT,
    like_count INT NOT NULL DEFAULT 0,
    dislike_count INT NOT NULL DEFAULT 0,
    view_count INT NOT NULL DEFAULT 0,
    score DOUBLE NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted_at DATETIME,
    UNIQUE KEY uq_cards_entry_id (error_entry_id, id),
    KEY idx_cards_entry_deleted_score (error_entry_id, deleted_at, score),
    KEY idx_cards_user (user_id),
    FULLTEXT KEY ft_cards_title_raw_text (title, raw_text) WITH PARSER ngram,
    CONSTRAINT fk_cards_entry FOREIGN KEY (error_entry_id) REFERENCES error_entries (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cards_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE card_envs (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    kind ENUM('LANGUAGE', 'FRAMEWORK', 'OS', 'BUILD_TOOL', 'DB', 'BROWSER', 'RUNTIME') NOT NULL,
    name VARCHAR(50) NOT NULL,
    version VARCHAR(30),
    sort_order INT NOT NULL,
    UNIQUE KEY uq_card_envs_order (card_id, sort_order),
    CONSTRAINT fk_card_envs_card FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE card_steps (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    sort_order INT NOT NULL,
    content VARCHAR(255) NOT NULL,
    UNIQUE KEY uq_card_steps_order (card_id, sort_order),
    CONSTRAINT fk_card_steps_card FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE card_links (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    sort_order INT NOT NULL,
    url VARCHAR(500) NOT NULL,
    UNIQUE KEY uq_card_links_order (card_id, sort_order),
    CONSTRAINT fk_card_links_card FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE card_images (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    s3_key VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL,
    UNIQUE KEY uq_card_images_s3_key (s3_key),
    UNIQUE KEY uq_card_images_order (card_id, sort_order),
    CONSTRAINT fk_card_images_card FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE votes (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    type ENUM('LIKE', 'DISLIKE') NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uq_votes_card_user (card_id, user_id),
    CONSTRAINT fk_votes_card FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE,
    CONSTRAINT fk_votes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE comments (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content VARCHAR(1000) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted_at DATETIME,
    KEY idx_comments_card_created (card_id, created_at),
    CONSTRAINT fk_comments_card FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE RESTRICT,
    CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE card_views (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    user_id BIGINT,
    guest_key CHAR(36),
    view_date DATE NOT NULL,
    UNIQUE KEY uq_card_views_user_day (card_id, user_id, view_date),
    UNIQUE KEY uq_card_views_guest_day (card_id, guest_key, view_date),
    CONSTRAINT ck_card_views_one_viewer CHECK ((user_id IS NULL) <> (guest_key IS NULL)),
    CONSTRAINT fk_card_views_card FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE,
    CONSTRAINT fk_card_views_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE error_entries
    ADD CONSTRAINT fk_entries_representative_card FOREIGN KEY (id, representative_card_id)
        REFERENCES cards (error_entry_id, id) ON DELETE RESTRICT;
