CREATE TABLE admin (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       created_at DATETIME(6) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       modified_at DATETIME(6) DEFAULT NULL,
                       password VARCHAR(255) NOT NULL,
                       username VARCHAR(255) NOT NULL,
                       PRIMARY KEY (id),
                       UNIQUE KEY UK_c0r9atamxvbhjjvy5j8da1kam (email),
                       UNIQUE KEY UK_gfn44sntic2k93auag97juyij (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       company_name VARCHAR(255) DEFAULT NULL,
                       created_at DATETIME(6) DEFAULT NULL,
                       email VARCHAR(255) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       username VARCHAR(255) NOT NULL,
                       modified_at DATETIME(6) DEFAULT NULL,
                       PRIMARY KEY (id),
                       UNIQUE KEY UK_6dotkott2kjsp8vw4d0m25fb7 (email),
                       UNIQUE KEY UK_r43af9ap4edm43mmtq01oddj6 (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;