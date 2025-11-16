CREATE TABLE leads (
    id           BIGSERIAL PRIMARY KEY,
    first_name   VARCHAR(100) NOT NULL,
    last_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    phone        VARCHAR(50),
    company      VARCHAR(255),
    status       VARCHAR(50) NOT NULL,
    source       VARCHAR(50),
    created_at   TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE customers (
   id         BIGSERIAL PRIMARY KEY,
   name       VARCHAR(255) NOT NULL,
   email      VARCHAR(255) NOT NULL,
   phone      VARCHAR(50),
   company    VARCHAR(255),
   created_at TIMESTAMP NOT NULL DEFAULT NOW(),
   lead_id    BIGINT,
   CONSTRAINT fk_customer_lead
       FOREIGN KEY (lead_id) REFERENCES leads(id)
);

CREATE TABLE activities (
    id            BIGSERIAL PRIMARY KEY,
    type          VARCHAR(50) NOT NULL,
    note          TEXT,
    activity_time TIMESTAMP NOT NULL,
    lead_id       BIGINT,
    customer_id   BIGINT,
    CONSTRAINT fk_activity_lead
        FOREIGN KEY (lead_id) REFERENCES leads(id),
    CONSTRAINT fk_activity_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id)
);
