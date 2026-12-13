CREATE TABLE investors (
                           id VARCHAR2(36 CHAR) NOT NULL,
                           full_name VARCHAR2(150 CHAR) NOT NULL,
                           email VARCHAR2(150 CHAR) NOT NULL,
                           document VARCHAR2(14 CHAR) NOT NULL,
                           birth_date DATE NOT NULL,
                           risk_profile VARCHAR2(20 CHAR) NOT NULL,
                           status VARCHAR2(20 CHAR) DEFAULT 'ACTIVE' NOT NULL,
                           created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
                           updated_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

                           CONSTRAINT pk_investors PRIMARY KEY (id),
                           CONSTRAINT uk_investors_email UNIQUE (email),
                           CONSTRAINT uk_investors_document UNIQUE (document),

                           CONSTRAINT ck_investors_risk CHECK (
                               risk_profile IN (
                                                'CONSERVATIVE',
                                                'MODERATE',
                                                'AGGRESSIVE'
                                   )
                               ),

                           CONSTRAINT ck_investors_status CHECK (
                               status IN (
                                          'ACTIVE',
                                          'INACTIVE',
                                          'BLOCKED'
                                   )
                               )
);

CREATE INDEX idx_investors_status
    ON investors (status);

CREATE INDEX idx_investors_risk_profile
    ON investors (risk_profile);