
CREATE TABLE assets (
                        id VARCHAR2(36 CHAR) NOT NULL,
                        ticker VARCHAR2(20 CHAR) NOT NULL,
                        name VARCHAR2(150 CHAR) NOT NULL,
                        asset_type VARCHAR2(30 CHAR) NOT NULL,
                        exchange VARCHAR2(30 CHAR) NOT NULL,
                        currency VARCHAR2(3 CHAR) DEFAULT 'BRL' NOT NULL,
                        active NUMBER(1) DEFAULT 1 NOT NULL,
                        created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
                        updated_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

                        CONSTRAINT pk_assets PRIMARY KEY (id),
                        CONSTRAINT uk_assets_ticker UNIQUE (ticker),

                        CONSTRAINT ck_assets_type CHECK (
                            asset_type IN (
                                           'STOCK',
                                           'ETF',
                                           'REAL_ESTATE_FUND',
                                           'FIXED_INCOME',
                                           'CRYPTOCURRENCY'
                                )
                            ),

                        CONSTRAINT ck_assets_active CHECK (
                            active IN (0, 1)
                            )
);

CREATE INDEX idx_assets_type ON assets (asset_type);
CREATE INDEX idx_assets_active ON assets (active);
