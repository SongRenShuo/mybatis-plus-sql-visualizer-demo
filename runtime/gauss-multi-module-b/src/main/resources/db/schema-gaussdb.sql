-- gm_item_b（模块 B）
-- GaussDB（PG 族）口径：SERIAL 代替 AUTO_INCREMENT，TIMESTAMP 代替 DATETIME，
-- SMALLINT 代替 TINYINT；未加引号的标识符会转小写。
DROP TABLE IF EXISTS gm_item_b;
CREATE TABLE gm_item_b (
    id          SERIAL PRIMARY KEY,
    item_name   VARCHAR(64) NOT NULL,
    status      SMALLINT NOT NULL DEFAULT 1,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE gm_item_b IS 'Gauss 双模块并行复验 - 模块 B';

INSERT INTO gm_item_b (item_name, status) VALUES ('beta-1', 1), ('beta-2', 1), ('beta-3', 1);
