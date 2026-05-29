CREATE TABLE IF NOT EXISTS cms_folder (
  id BIGSERIAL PRIMARY KEY,
  parent_id BIGINT NULL,
  name VARCHAR(120) NOT NULL,
  slug VARCHAR(120) NOT NULL UNIQUE,
  sort_order INT NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT fk_folder_parent FOREIGN KEY (parent_id) REFERENCES cms_folder(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS cms_article (
  id BIGSERIAL PRIMARY KEY,
  folder_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  slug VARCHAR(150) NOT NULL UNIQUE,
  markdown_content TEXT NOT NULL,
  status VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT','PUBLISHED','OFFLINE')),
  published_at TIMESTAMPTZ NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT fk_article_folder FOREIGN KEY (folder_id) REFERENCES cms_folder(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_folder_parent ON cms_folder(parent_id);
CREATE INDEX IF NOT EXISTS idx_article_folder ON cms_article(folder_id);
CREATE INDEX IF NOT EXISTS idx_article_status ON cms_article(status);

INSERT INTO cms_folder (id, parent_id, name, slug, sort_order)
VALUES (1, NULL, '공지', 'notice', 0), (2, NULL, '가이드', 'guide', 1)
ON CONFLICT (id) DO NOTHING;

SELECT setval('cms_folder_id_seq', GREATEST((SELECT COALESCE(MAX(id), 1) FROM cms_folder), 1));

INSERT INTO cms_article (folder_id, title, slug, markdown_content, status, published_at)
VALUES (
  1,
  'CMS MVP 시작하기',
  'getting-started',
  '# CMS MVP\n\n- 포털/관리자 분리\n- Markdown 지원\n- 상태 기반 공개',
  'PUBLISHED',
  NOW()
)
ON CONFLICT (slug) DO NOTHING;
