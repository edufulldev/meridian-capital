CREATE TABLE order_status_history (
                                      id VARCHAR2(36 CHAR) NOT NULL,
                                      order_id VARCHAR2(36 CHAR) NOT NULL,
                                      previous_status VARCHAR2(20 CHAR),
                                      new_status VARCHAR2(20 CHAR) NOT NULL,
                                      reason VARCHAR2(500 CHAR),
                                      created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

                                      CONSTRAINT pk_order_status_history PRIMARY KEY (id),
                                      CONSTRAINT fk_order_history_order FOREIGN KEY (order_id) REFERENCES orders (id),
                                      CONSTRAINT ck_history_previous_status CHECK (previous_status IN ('PENDING', 'VALIDATED', 'PROCESSING', 'EXECUTED', 'CANCELLED', 'REJECTED', 'FAILED')),
                                      CONSTRAINT ck_history_new_status CHECK (new_status IN ('PENDING', 'VALIDATED', 'PROCESSING', 'EXECUTED', 'CANCELLED', 'REJECTED', 'FAILED'))
);

CREATE INDEX idx_order_history_order ON order_status_history (order_id, created_at);
CREATE INDEX idx_order_history_status ON order_status_history (new_status);