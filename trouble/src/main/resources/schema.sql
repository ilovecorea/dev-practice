CREATE TABLE IF NOT EXISTS account (
    account_no VARCHAR(20) PRIMARY KEY,
    balance    BIGINT NOT NULL
);
CREATE TABLE IF NOT EXISTS interbank_transfer (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_no     VARCHAR(20) NOT NULL,
    amount      BIGINT NOT NULL,
    status      VARCHAR(10) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
MERGE INTO account KEY (account_no) SELECT '110-' || X, 1000000 FROM SYSTEM_RANGE(1, 100);
