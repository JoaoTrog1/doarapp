CREATE TABLE tb_image (
     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     file_name VARCHAR(255) NOT NULL,
     offer_id UUID NOT NULL,

     CONSTRAINT fk_image_to_offer
         FOREIGN KEY(offer_id)
             REFERENCES tb_offer(id)
             ON DELETE CASCADE
);