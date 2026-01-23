CREATE TABLE admin (
                       id BIGSERIAL PRIMARY KEY,
                       created_at TIMESTAMP(6) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       modified_at TIMESTAMP(6) DEFAULT NULL,
                       password VARCHAR(255) NOT NULL,
                       username VARCHAR(255) NOT NULL,
                       CONSTRAINT UK_c0r9atamxvbhjjvy5j8da1kam UNIQUE (email),
                       CONSTRAINT UK_gfn44sntic2k93auag97juyij UNIQUE (username)
);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       company_name VARCHAR(255) DEFAULT NULL,
                       created_at TIMESTAMP(6) DEFAULT NULL,
                       email VARCHAR(255) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       username VARCHAR(255) NOT NULL,
                       modified_at TIMESTAMP(6) DEFAULT NULL,
                       CONSTRAINT UK_6dotkott2kjsp8vw4d0m25fb7 UNIQUE (email),
                       CONSTRAINT UK_r43af9ap4edm43mmtq01oddj6 UNIQUE (username)
);