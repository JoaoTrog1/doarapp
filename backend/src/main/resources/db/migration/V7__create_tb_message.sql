CREATE TABLE tb_message (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    message VARCHAR(500) NOT NULL,
    sent_at TIMESTAMP WITH TIME ZONE NOT NULL,
    offer_request_id UUID NOT NULL,
    sender_id UUID NOT NULL,

    CONSTRAINT fk_tb_message_tb_offer_request
        FOREIGN KEY(offer_request_id)
        REFERENCES tb_offer_request(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_tb_message_tb_user
        FOREIGN KEY(sender_id)
        REFERENCES tb_user(id)
            ON DELETE CASCADE
);