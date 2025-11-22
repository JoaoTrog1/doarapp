CREATE TABLE tb_user_device(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id UUID NOT NULL,
    push_token VARCHAR(512) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_login_at TIMESTAMP NOT NULL,
    operating_system VARCHAR(60) NOT NULL,

    user_id UUID NOT NULL,

    CONSTRAINT fk_tb_user_device_tb_user
        FOREIGN KEY(user_id)
        REFERENCES tb_user(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_user_device_user_id ON tb_user_device(user_id);
