CREATE TABLE portfolios (
                            id VARCHAR2(36 CHAR) NOT NULL,
                            investor_id VARCHAR2(36 CHAR) NOT NULL,
                            available_balance NUMBER(19, 2) DEFAULT 0 NOT NULL,
                            reserved_balance NUMBER(19, 2) DEFAULT 0 NOT NULL,
                            currency VARCHAR2(3 CHAR) DEFAULT 'BRL' NOT NULL,
                            version NUMBER(19) DEFAULT 0 NOT NULL,
                            created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
                            updated_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

                            CONSTRAINT pk_portfolios PRIMARY KEY (id),

                            CONSTRAINT uk_portfolios_investor
                                UNIQUE (investor_id),

                            CONSTRAINT ck_portfolios_available
                                CHECK (available_balance >= 0),

                            CONSTRAINT ck_portfolios_reserved
                                CHECK (reserved_balance >= 0),

                            CONSTRAINT ck_portfolios_currency
                                CHECK (currency = 'BRL')
);