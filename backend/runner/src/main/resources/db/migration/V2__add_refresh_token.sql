CREATE TABLE refresh_tokens
(
    session_id  VARCHAR(255)                NOT NULL,
    user_id     BIGINT                      NOT NULL,
    ip_address  VARCHAR(255),
    user_agent  VARCHAR(255),
    created_at  TIMESTAMP WITHOUT TIME ZONE,
    expiry_date TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    revoked     BOOLEAN                     NOT NULL,
    CONSTRAINT pk_refresh_tokens PRIMARY KEY (session_id)
);

ALTER TABLE refresh_tokens
    ADD CONSTRAINT FK_REFRESH_TOKENS_ON_USER FOREIGN KEY (user_id) REFERENCES users (id);