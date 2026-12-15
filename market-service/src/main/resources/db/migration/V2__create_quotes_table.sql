
CREATE TABLE quotes (
                        id VARCHAR2(36 CHAR) NOT NULL,
                        asset_id VARCHAR2(36 CHAR) NOT NULL,
                        price NUMBER(19, 8) NOT NULL,
                        quoted_at TIMESTAMP(6) NOT NULL,
                        created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

                        CONSTRAINT pk_quotes PRIMARY KEY (id),

                        CONSTRAINT fk_quotes_asset FOREIGN KEY (asset_id)
                            REFERENCES assets (id),

                        CONSTRAINT ck_quotes_price CHECK (price > 0),

                        CONSTRAINT uk_quotes_asset_date UNIQUE (
                                                                asset_id,
                                                                quoted_at
                            )
);

CREATE INDEX idx_quotes_asset_date
    ON quotes (asset_id, quoted_at DESC);
