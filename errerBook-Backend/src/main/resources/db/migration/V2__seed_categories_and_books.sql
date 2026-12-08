INSERT INTO categories (code, name, color_hex, tint_hex, sort_order) VALUES
    ('SYNTAX', '문법', '#C9423F', '#FBECEB', 1),
    ('TYPE', '타입', '#7254C9', '#F0ECFA', 2),
    ('RUNTIME', '런타임', '#D8701A', '#FCF0E5', 3),
    ('CONFIG', '설정과 환경', '#16857A', '#E6F4F2', 4),
    ('DEPENDENCY', '의존성과 버전', '#8A5A33', '#F5EEE8', 5),
    ('NETWORK', '네트워크와 HTTP', '#2B64C6', '#E9F0FB', 6),
    ('DB', 'DB', '#2F8A3E', '#E9F5EB', 7),
    ('LOGIC', '로직', '#B33A7F', '#F9EBF3', 8),
    ('STYLE', '스타일과 린트', '#56657A', '#EEF0F3', 9),
    ('UNCLASSIFIED', '미분류', '#80868D', '#F1F2F3', 10);

INSERT INTO books (code, name, logo_url, created_at) VALUES
    ('SPR', 'Spring', NULL, NOW()),
    ('RCT', 'React', NULL, NOW()),
    ('DB', 'DB', NULL, NOW()),
    ('JAVA', 'Java', NULL, NOW()),
    ('GIT', 'Git', NULL, NOW()),
    ('PY', 'Python', NULL, NOW()),
    ('INF', 'Infra', NULL, NOW()),
    ('NODE', 'Node.js', NULL, NOW()),
    ('DKR', 'Docker', NULL, NOW()),
    ('LNX', 'Linux', NULL, NOW()),
    ('C', 'C', NULL, NOW()),
    ('TS', 'TypeScript', NULL, NOW()),
    ('ETC', '기타', NULL, NOW());
