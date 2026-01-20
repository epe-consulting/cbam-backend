--liquibase formatted sql

--changeset cbam:001-create-user
CREATE TABLE app_user (
                          id BIGINT AUTO_INCREMENT NOT NULL,
                          email VARCHAR(255) NOT NULL,
                          CONSTRAINT pk_app_user PRIMARY KEY (id),
                          CONSTRAINT uq_app_user_email UNIQUE (email)
);

--changeset cbam:002-add-index
CREATE INDEX idx_app_user_email ON app_user(email);