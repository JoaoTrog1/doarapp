CREATE TABLE tb_verification_code(
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(6) NOT NULL,
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at TIMESTAMP WITH TIME ZONE,
    payload VARCHAR(255),
    type VARCHAR(255) NOT NULL,
    user_id UUID NOT NULL,

    CONSTRAINT fk_tb_verification_code_tb_user
        FOREIGN KEY(user_id)
        REFERENCES tb_user(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_verification_code_user_id_code ON tb_verification_code(user_id, code);
