CREATE TABLE orders (
                        id VARCHAR2(36 CHAR) NOT NULL,
                        investor_id VARCHAR2(36 CHAR) NOT NULL,
                        portfolio_id VARCHAR2(36 CHAR) NOT NULL,
                        asset_id VARCHAR2(36 CHAR) NOT NULL,
                        ticker VARCHAR2(20 CHAR) NOT NULL,
                        order_type VARCHAR2(10 CHAR) NOT NULL,
                        status VARCHAR2(20 CHAR) DEFAULT 'PENDING' NOT NULL,
                        quantity NUMBER(19,8) NOT NULL,
                        unit_price NUMBER(19,8) NOT NULL,
                        total_amount NUMBER(19,2) NOT NULL,
                        failure_reason VARCHAR2(500 CHAR),
                        version NUMBER(19) DEFAULT 0 NOT NULL,
                        created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
                        updated_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
                        executed_at TIMESTAMP WITH TIME ZONE,

                        CONSTRAINT pk_orders PRIMARY KEY (id),
                        CONSTRAINT ck_orders_type CHECK (order_type IN ('BUY', 'SELL')),
                        CONSTRAINT ck_orders_status CHECK (status IN ('PENDING', 'VALIDATED', 'PROCESSING', 'EXECUTED', 'CANCELLED', 'REJECTED', 'FAILED')),
                        CONSTRAINT ck_orders_quantity CHECK (quantity > 0),
                        CONSTRAINT ck_orders_unit_price CHECK (unit_price > 0),
                        CONSTRAINT ck_orders_total_amount CHECK (total_amount > 0)
);

CREATE INDEX idx_orders_investor ON orders (investor_id);
CREATE INDEX idx_orders_portfolio ON orders (portfolio_id);
CREATE INDEX idx_orders_asset ON orders (asset_id);
CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_ticker ON orders (ticker);
CREATE INDEX idx_orders_created_at ON orders (created_at);