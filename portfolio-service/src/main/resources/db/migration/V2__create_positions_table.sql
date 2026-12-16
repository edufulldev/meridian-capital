CREATE TABLE positions (
                           id VARCHAR2(36 CHAR) NOT NULL,
                           portfolio_id VARCHAR2(36 CHAR) NOT NULL,
                           asset_id VARCHAR2(36 CHAR) NOT NULL,
                           ticker VARCHAR2(20 CHAR) NOT NULL,
                           quantity NUMBER(19, 8) DEFAULT 0 NOT NULL,
                           average_price NUMBER(19, 8) DEFAULT 0 NOT NULL,
                           version NUMBER(19) DEFAULT 0 NOT NULL,
                           created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
                           updated_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

                           CONSTRAINT pk_positions PRIMARY KEY (id),

                           CONSTRAINT fk_positions_portfolio
                               FOREIGN KEY (portfolio_id)
                                   REFERENCES portfolios (id),

                           CONSTRAINT uk_positions_portfolio_asset
                               UNIQUE (portfolio_id, asset_id),

                           CONSTRAINT ck_positions_quantity
                               CHECK (quantity >= 0),

                           CONSTRAINT ck_positions_average_price
                               CHECK (average_price >= 0)
);

CREATE INDEX idx_positions_asset
    ON positions (asset_id);

CREATE INDEX idx_positions_ticker
    ON positions (ticker);