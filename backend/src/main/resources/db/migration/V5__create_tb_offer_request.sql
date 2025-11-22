CREATE TABLE tb_offer_request (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(255) NOT NULL,
    requester_id UUID NOT NULL,
    offer_id UUID NOT NULL,

    CONSTRAINT fk_request_to_user
    FOREIGN KEY(requester_id)
    REFERENCES tb_user(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_request_to_offer
    FOREIGN KEY(offer_id)
    REFERENCES tb_offer(id)
        ON DELETE CASCADE
);


CREATE INDEX idx_request_requester_id ON tb_offer_request(requester_id);
CREATE INDEX idx_request_offer_id ON tb_offer_request(offer_id);
CREATE UNIQUE INDEX idx_request_offer_user_unique ON tb_offer_request(offer_id, requester_id);