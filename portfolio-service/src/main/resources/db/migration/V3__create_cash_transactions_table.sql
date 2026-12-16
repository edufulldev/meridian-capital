CREATE TABLE cash_transactions (
                                   id VARCHAR2(36 CHAR) NOT NULL,
                                   portfolio_id VARCHAR2(36 CHAR) NOT NULL,
                                   transaction_type VARCHAR2(30 CHAR) NOT NULL,
                                   amount NUMBER(19, 2) NOT NULL,
                                   balance_before NUMBER(19, 2) NOT NULL,
                                   balance_after NUMBER(19, 2) NOT NULL,
                                   reserved_before NUMBER(19, 2) NOT NULL,
                                   reserved_after NUMBER(19, 2) NOT NULL,
                                   reference_id VARCHAR2(36 CHAR),
                                   description VARCHAR2(255 CHAR),
                                   created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

                                   CONSTRAINT pk_cash_transactions PRIMARY KEY (id),

                                   CONSTRAINT fk_cash_transactions_portfolio
                                       FOREIGN KEY (portfolio_id)
                                           REFERENCES portfolios (id),

                                   CONSTRAINT ck_cash_transactions_amount
                                       CHECK (amount > 0),

                                   CONSTRAINT ck_cash_transactions_type
                                       CHECK (transaction_type IN (
                                                                   'DEPOSIT',
                                                                   'WITHDRAWAL',
                                                                   'RESERVATION',
                                                                   'RELEASE',
                                                                   'BUY_SETTLEMENT',
                                                                   'SELL_SETTLEMENT'
                                           )),

                                   CONSTRAINT ck_cash_transactions_balances
                                       CHECK (
                                           balance_before >= 0
                                               AND balance_after >= 0
                                               AND reserved_before >= 0
                                               AND reserved_after >= 0
                                           )
);

CREATE INDEX idx_cash_transactions_portfolio
    ON cash_transactions (portfolio_id, created_at);

CREATE INDEX idx_cash_transactions_type
    ON cash_transactions (transaction_type);

CREATE INDEX idx_cash_transactions_reference
    ON cash_transactions (reference_id);